package com.example.url2pdf;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Node {
    private static final Logger logger = LoggerFactory.getLogger(Node.class);
    
    public static void main(String[] args) {
        logger.info("Starting URL2PDF Node...");
        
        // Load configuration
        NodeConfig config = new NodeConfig();
        logger.info("Node configuration: {}", config);
        
        // Create and start task processor
        TaskProcessor processor = new TaskProcessor(config);
        
        // Add shutdown hook
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            logger.info("Shutdown signal received, stopping node...");
            processor.shutdown();
        }));
        
        try {
            processor.run();
        } catch (Exception e) {
            logger.error("Fatal error in node: {}", e.getMessage(), e);
            System.exit(1);
        }
    }
}