package com.example.url2pdf;

import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.example.url2pdf.rmi.NodeCoordinator;

public class TaskProcessor implements Runnable {

    private static final Logger logger = LoggerFactory.getLogger(TaskProcessor.class);

    private final NodeConfig config;
    private NodeCoordinator coordinator;
    private final PdfGenerator pdfGenerator;
    private final ExecutorService executorService;
    private volatile boolean running = true;

    public TaskProcessor(NodeConfig config) {
        this.config = config;
        this.pdfGenerator = new PdfGenerator();
        this.executorService = Executors.newFixedThreadPool(config.maxThreads);
    }

    public void connectToCoordinator() throws Exception {
        logger.info("Connecting to coordinator at {}:{}", config.serverHost, config.serverRmiPort);
        Registry registry = LocateRegistry.getRegistry(config.serverHost, config.serverRmiPort);
        coordinator = (NodeCoordinator) registry.lookup("Coordinator");
        logger.info("Successfully connected to coordinator");
    }

    @Override
    public void run() {
        logger.info("Starting task processor with {} threads", config.maxThreads);

        // Lease renewal thread
        Thread leaseRenewalThread = new Thread(this::leaseRenewalTask);
        leaseRenewalThread.setDaemon(true);
        leaseRenewalThread.start();

        // Conexión inicial
        try {
            connectToCoordinator();
        } catch (Exception e) {
            logger.error("Failed initial connection to coordinator: {}", e.getMessage(), e);
            // Puedes decidir si terminar o seguir intentando
        }

        // Main processing loop
        while (running) {
            try {
                // Solo reconectar si el coordinador es null
                if (coordinator == null) {
                    connectToCoordinator();
                }

                // Fetch tasks from coordinator
                List<Dto.Task> tasks = coordinator.fetchTasks(
                        config.nodeId, config.maxThreads, config.taskRequestBatchSize);

                if (tasks.isEmpty()) {
                    logger.debug("No tasks available, sleeping for {} seconds", config.retryDelay);
                    Thread.sleep(config.retryDelay * 1000);
                    continue;
                }

                logger.info("Received {} tasks to process", tasks.size());

                // Process each task
                for (Dto.Task task : tasks) {
                    executorService.submit(() -> processTask(task));
                }

            } catch (RemoteException e) {
                // Error de comunicación RMI - marcar coordinador como null para reconectar
                logger.warn("RMI communication error, will reconnect: {}", e.getMessage());
                coordinator = null;
                try {
                    Thread.sleep(config.retryDelay * 1000);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    break;
                }
            } catch (Exception e) {
                logger.error("Error in task processing loop: {}", e.getMessage(), e);
                coordinator = null; // Force reconnect on next iteration
                try {
                    Thread.sleep(config.retryDelay * 1000);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }

        shutdown();
    }

    private void processTask(Dto.Task task) {
        Dto.Result result = new Dto.Result();
        result.itemId = task.itemId;

        try {
            logger.info("Processing task: {} for URL: {}", task.itemId, task.url);

            // Mark as processing
            coordinator.markProcessing(config.nodeId, task.itemId);

            // Generate PDF
            byte[] pdfContent = pdfGenerator.generatePdfFromUrl(task.url);

            // Prepare success result
            result.success = true;
            result.fileContent = pdfContent;
            result.originalFilename = "document.pdf";
            result.fileSize = pdfContent.length;

            logger.info("Successfully processed task: {}", task.itemId);

        } catch (Exception e) {
            logger.error("Failed to process task {}: {}", task.itemId, e.getMessage(), e);

            // Prepare failure result
            result.success = false;
            result.error = e.getMessage();
        }

        // Submit result
        try {
            List<Dto.Result> results = new ArrayList<>();
            results.add(result);
            coordinator.submitResults(config.nodeId, results);
            logger.info("Submitted result for task: {}", task.itemId);
        } catch (RemoteException e) {
            logger.error("Failed to submit result for task {}: {}", task.itemId, e.getMessage(), e);
        }
    }

    private void leaseRenewalTask() {
        List<UUID> processingItems = new ArrayList<>();

        while (running) {
            try {
                Thread.sleep(config.leaseRenewalInterval * 1000);

                if (coordinator != null && !processingItems.isEmpty()) {
                    coordinator.renewLease(config.nodeId, processingItems);
                    logger.debug("Renewed lease for {} items", processingItems.size());
                }
            } catch (Exception e) {
                logger.error("Error in lease renewal: {}", e.getMessage(), e);
            }
        }
    }

    public void shutdown() {
        running = false;
        executorService.shutdown();
        try {
            if (!executorService.awaitTermination(30, TimeUnit.SECONDS)) {
                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            executorService.shutdownNow();
            Thread.currentThread().interrupt();
        }
        logger.info("Task processor shutdown complete");
    }
}
