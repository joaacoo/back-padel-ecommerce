package com.uade.e_commerce.service;

import com.uade.e_commerce.exception.ArgumentInvalidException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class ImagenService {

    private static final long MAX_TAMANO_BYTES = 5L * 1024 * 1024; // 5 MB
    private static final Path DIRECTORIO_UPLOADS = Path.of("uploads").toAbsolutePath().normalize();

    public String guardarImagen(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            throw new ArgumentInvalidException("Debés seleccionar una imagen para subir.");
        }

        if (archivo.getSize() > MAX_TAMANO_BYTES) {
            throw new ArgumentInvalidException("La imagen no puede superar los 5 MB.");
        }

        String extension = detectarExtensionReal(archivo);
        if (extension == null) {
            throw new ArgumentInvalidException("Formato no válido. Solo se permiten imágenes JPEG, PNG o WebP.");
        }

        try {
            Files.createDirectories(DIRECTORIO_UPLOADS);
            String nombreUnico = UUID.randomUUID() + extension;
            Path destino = DIRECTORIO_UPLOADS.resolve(nombreUnico).normalize();

            if (!destino.startsWith(DIRECTORIO_UPLOADS)) {
                throw new ArgumentInvalidException("Ruta de archivo no válida.");
            }

            try (InputStream entrada = archivo.getInputStream()) {
                Files.copy(entrada, destino, StandardCopyOption.REPLACE_EXISTING);
            }

            return "/uploads/" + nombreUnico;
        } catch (IOException e) {
            throw new RuntimeException("No se pudo guardar la imagen en el servidor.", e);
        }
    }

    private String detectarExtensionReal(MultipartFile archivo) {
        byte[] cabecera = new byte[12];
        try (InputStream is = archivo.getInputStream()) {
            int leidos = is.read(cabecera);
            if (leidos < 3) return null;

            // JPEG: FF D8 FF
            if ((cabecera[0] & 0xFF) == 0xFF
                    && (cabecera[1] & 0xFF) == 0xD8
                    && (cabecera[2] & 0xFF) == 0xFF) {
                return ".jpg";
            }

            // PNG: 89 50 4E 47 0D 0A 1A 0A
            if (leidos >= 8
                    && (cabecera[0] & 0xFF) == 0x89
                    && cabecera[1] == 0x50
                    && cabecera[2] == 0x4E
                    && cabecera[3] == 0x47
                    && (cabecera[4] & 0xFF) == 0x0D
                    && (cabecera[5] & 0xFF) == 0x0A
                    && (cabecera[6] & 0xFF) == 0x1A
                    && (cabecera[7] & 0xFF) == 0x0A) {
                return ".png";
            }

            // WebP: RIFF....WEBP
            if (leidos >= 12
                    && cabecera[0] == 'R' && cabecera[1] == 'I' && cabecera[2] == 'F' && cabecera[3] == 'F'
                    && cabecera[8] == 'W' && cabecera[9] == 'E' && cabecera[10] == 'B' && cabecera[11] == 'P') {
                return ".webp";
            }

            return null;
        } catch (IOException e) {
            return null;
        }
    }
}
