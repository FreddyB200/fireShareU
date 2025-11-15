package com.fireshareu.service;

import com.fireshareu.config.StorageConfig;
import com.fireshareu.exception.BadRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

/**
 * Storage Service - Maneja el almacenamiento físico de archivos
 *
 * Funcionalidades:
 * 1. storeFile(): Guarda un archivo en el sistema de archivos con nombre único
 * 2. loadFileAsResource(): Carga un archivo del sistema de archivos
 * 3. deleteFile(): Elimina un archivo físico del disco
 */
@Service
@RequiredArgsConstructor
public class StorageService {

    private final StorageConfig storageConfig;

    /**
     * Guarda un archivo en el sistema de archivos
     * Genera un nombre único usando UUID para evitar colisiones
     */
    public String storeFile(MultipartFile file) {
        if (file.isEmpty()) {
            throw new BadRequestException("Cannot upload empty file");
        }

        try {
            String originalFilename = file.getOriginalFilename();
            String extension = "";

            if (originalFilename != null && originalFilename.contains(".")) {
                extension = originalFilename.substring(originalFilename.lastIndexOf("."));
            }

            String storedFilename = UUID.randomUUID().toString() + extension;
            Path destinationPath = storageConfig.getUploadPath().resolve(storedFilename);

            Files.copy(file.getInputStream(), destinationPath, StandardCopyOption.REPLACE_EXISTING);

            return storedFilename;
        } catch (IOException e) {
            throw new BadRequestException("Failed to store file: " + e.getMessage());
        }
    }

    /**
     * Carga un archivo del sistema de archivos como Resource
     */
    public Resource loadFileAsResource(String filename) {
        try {
            Path filePath = storageConfig.getUploadPath().resolve(filename).normalize();
            Resource resource = new UrlResource(filePath.toUri());

            if (resource.exists() && resource.isReadable()) {
                return resource;
            } else {
                throw new BadRequestException("File not found or not readable: " + filename);
            }
        } catch (MalformedURLException e) {
            throw new BadRequestException("File not found: " + filename);
        }
    }

    /**
     * Elimina un archivo del sistema de archivos
     */
    public void deleteFile(String filename) {
        try {
            Path filePath = storageConfig.getUploadPath().resolve(filename).normalize();
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            throw new BadRequestException("Failed to delete file: " + e.getMessage());
        }
    }
}
