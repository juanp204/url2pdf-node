package com.example.url2pdf;

import java.util.UUID;

public class NodeConfig {
    public final String nodeId = UUID.randomUUID().toString();
    public final String serverHost = System.getProperty("server.host", "localhost");
    public final int serverRmiPort = Integer.parseInt(System.getProperty("server.rmi.port", "1099"));
    public final int maxThreads = Integer.parseInt(System.getProperty("node.threads", 
            String.valueOf(Runtime.getRuntime().availableProcessors())));
    public final int taskRequestBatchSize = Integer.parseInt(System.getProperty("node.batch.size", "5"));
    public final int leaseRenewalInterval = Integer.parseInt(System.getProperty("node.lease.interval", "30"));
    public final int retryDelay = Integer.parseInt(System.getProperty("node.retry.delay", "5"));
    
    // Configuración específica de wkhtmltopdf
    public final int wkhtmltopdfTimeout = Integer.parseInt(System.getProperty("wkhtmltopdf.timeout", "60000"));
    public final String wkhtmltopdfOptions = System.getProperty("wkhtmltopdf.options", 
            "--quiet --print-media-type --no-background --enable-local-file-access --load-error-handling ignore --javascript-delay 3000");
    
    @Override
    public String toString() {
        return "NodeConfig{" +
                "nodeId='" + nodeId + '\'' +
                ", serverHost='" + serverHost + '\'' +
                ", serverRmiPort=" + serverRmiPort +
                ", maxThreads=" + maxThreads +
                ", taskRequestBatchSize=" + taskRequestBatchSize +
                ", leaseRenewalInterval=" + leaseRenewalInterval +
                ", retryDelay=" + retryDelay +
                ", wkhtmltopdfTimeout=" + wkhtmltopdfTimeout +
                ", wkhtmltopdfOptions='" + wkhtmltopdfOptions + '\'' +
                '}';
    }
}