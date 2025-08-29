package com.example.url2pdf;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class PdfGenerator {
    private static final Logger logger = LoggerFactory.getLogger(PdfGenerator.class);
    
    // Ruta al ejecutable wkhtmltopdf (se detecta automáticamente)
    private final String wkhtmltopdfPath;
    
    public PdfGenerator() {
        this.wkhtmltopdfPath = findWkhtmltopdf();
        logger.info("Using wkhtmltopdf at: {}", wkhtmltopdfPath);
    }
    
    public byte[] generatePdfFromUrl(String urlString) throws Exception {
        logger.info("Generating PDF from URL: {}", urlString);
        
        // Verificar que wkhtmltopdf esté disponible
        if (wkhtmltopdfPath == null) {
            throw new IllegalStateException("wkhtmltopdf not found. Please install it.");
        }
        
        Path tempPdf = Files.createTempFile("url2pdf_", ".pdf");
        
        try {
            // Comando para generar PDF
            List<String> command = new ArrayList<>();
            command.add(wkhtmltopdfPath);
            
            // Opciones de wkhtmltopdf (ajustables según necesidades)
            command.add("--quiet");           // Modo silencioso
            command.add("--print-media-type"); // Usar estilos de medios print
            command.add("--no-background");    // Fondo blanco
            command.add("--enable-local-file-access"); // Permitir acceso a archivos locales
            command.add("--load-error-handling"); // Manejo de errores
            command.add("ignore");             // Ignorar errores de carga
            command.add("--javascript-delay"); // Esperar a que JS se ejecute
            command.add("3000");               // 3 segundos para JS
            
            // URL de entrada y archivo de salida
            command.add(urlString);
            command.add(tempPdf.toString());
            
            // Ejecutar el comando
            ProcessBuilder pb = new ProcessBuilder(command);
            pb.redirectErrorStream(true);
            
            Process process = pb.start();
            int exitCode = process.waitFor();
            
            if (exitCode != 0) {
                // Leer la salida de error para diagnóstico
                try (InputStream errorStream = process.getInputStream()) {
                    String errorOutput = new String(errorStream.readAllBytes());
                    throw new RuntimeException("wkhtmltopdf failed with exit code: " + 
                            exitCode + ". Output: " + errorOutput);
                }
            }
            
            // Leer el PDF generado
            byte[] pdfBytes = Files.readAllBytes(tempPdf);
            logger.info("Successfully generated PDF, size: {} bytes", pdfBytes.length);
            
            return pdfBytes;
            
        } finally {
            // Limpiar archivo temporal
            Files.deleteIfExists(tempPdf);
        }
    }
    
    /**
     * Detecta la ubicación de wkhtmltopdf en el sistema
     */
    private String findWkhtmltopdf() {
        // Posibles rutas donde puede estar instalado
        String[] possiblePaths = {
            "wkhtmltopdf", // En PATH
            "/usr/bin/wkhtmltopdf",
            "/usr/local/bin/wkhtmltopdf", 
            "C:\\Program Files\\wkhtmltopdf\\bin\\wkhtmltopdf.exe",
            "C:\\wkhtmltopdf\\bin\\wkhtmltopdf.exe"
        };
        
        for (String path : possiblePaths) {
            if (isExecutableAvailable(path)) {
                return path;
            }
        }
        
        logger.warn("wkhtmltopdf not found in common locations. Please install it.");
        return null;
    }
    
    /**
     * Verifica si el ejecutable está disponible
     */
    private boolean isExecutableAvailable(String command) {
        try {
            ProcessBuilder pb = new ProcessBuilder(command, "--version");
            pb.redirectErrorStream(true);
            Process process = pb.start();
            int exitCode = process.waitFor();
            return exitCode == 0;
        } catch (IOException | InterruptedException e) {
            return false;
        }
    }
    
    /**
     * Método alternativo para generar PDF desde HTML content directo
     */
    public byte[] generatePdfFromHtml(String htmlContent, String baseUrl) throws Exception {
        Path tempHtml = Files.createTempFile("temp_", ".html");
        
        try {
            // Escribir HTML a archivo temporal
            Files.write(tempHtml, htmlContent.getBytes());
            
            // Generar PDF desde archivo HTML
            return generatePdfFromUrl(tempHtml.toUri().toString());
            
        } finally {
            Files.deleteIfExists(tempHtml);
        }
    }
}