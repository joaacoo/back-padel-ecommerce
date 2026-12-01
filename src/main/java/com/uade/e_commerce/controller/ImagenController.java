package com.uade.e_commerce.controller;

import com.uade.e_commerce.service.ImagenService;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.Map;

@RestController
@RequestMapping("/api/imagenes")
@RequiredArgsConstructor
public class ImagenController {

    private final ImagenService imagenService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Subir imagen de producto", description = "Almacena una imagen JPEG, PNG o WebP (máx. 5 MB) y devuelve su URL.")
    public ResponseEntity<Map<String, String>> subirImagen(@RequestParam("archivo") MultipartFile archivo) {
        String rutaRelativa = imagenService.guardarImagen(archivo);
        String urlCompleta = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path(rutaRelativa)
                .toUriString();
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("imagenUrl", urlCompleta));
    }
}
