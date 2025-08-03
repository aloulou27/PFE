package com.ali.equipe.Service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;

@Service
public class ImageStorageService {

    @Value("${file.upload-dir}")
    private String uploadDir;

    public String saveImage(MultipartFile file) throws IOException {
        String extension = getFileExtension(file.getOriginalFilename());
        String filename = UUID.randomUUID() + "." + extension;

        // Créer le chemin complet : uploads/equipes/filename
        Path destination = Paths.get(uploadDir).resolve(filename);

        // S'assurer que le dossier existe
        Files.createDirectories(destination.getParent());

        // Copier le fichier
        Files.copy(file.getInputStream(), destination, StandardCopyOption.REPLACE_EXISTING);

        // IMPORTANT : Retourner le chemin qui correspond au mapping dans WebConfig
        return "/uploads/equipes/" + filename;
    }

    private String getFileExtension(String filename) {
        if (filename == null || !filename.contains(".")) {
            return "png"; // Extension par défaut
        }
        return filename.substring(filename.lastIndexOf('.') + 1);
    }
}