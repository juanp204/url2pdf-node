package com.example.url2pdf;

import java.io.Serializable;
import java.util.UUID;

public class Dto {

    public static class SubmitResponseDto implements Serializable {

        public UUID requestId;
    }

    public static class ItemStatus implements Serializable {

        public UUID itemId;
        public String url;
        public String state;
        public int attempts;
        public String filename;
        public String path;
        public String lastError;
    }

    public static class RequestStatusResponse implements Serializable {

        public UUID requestId;
        public java.util.List<ItemStatus> items;
    }

    // For RMI
    public static class Task implements Serializable {

        public UUID itemId;
        public UUID requestId;
        public String url;
        public int leaseSeconds;
    }

    // Agregar/actualizar en com.example.url2pdf.model.Dto
// Dentro de la clase Dto (añadir/editar)
    public static class Result implements Serializable {

        public UUID itemId;
        public boolean success;
        public String filename;      // mantiene compatibilidad (nombre almacenado)
        public String error;

        // NUEVO: contenido del archivo enviado por el nodo (si aplica)
        // Se envía como bytes (compatible con JAX-WS / RMI; en producción se podría usar MTOM/streaming)
        public byte[] fileContent;         // el contenido binario del PDF
        public String originalFilename;    // nombre original (opcional)
        public long fileSize;              // tamaño en bytes (opcional)
    }

// NUEVO: info que devuelve listFiles
    public static class FileInfo implements Serializable {

        public UUID fileId;
        public UUID requestId;
        public UUID itemId;
        public UUID userId;
        public String originalFilename;
        public String storedFilename;
        public String storedPath; // ruta absoluta al directorio donde está el archivo
        public long size;
        public java.time.Instant createdAt;
    }

// NUEVO: payload al descargar
    public static class FilePayload implements Serializable {

        public UUID fileId;
        public byte[] content;
        public String filename; // nombre que se sugiere al cliente
        public long size;
    }

}
