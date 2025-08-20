package tn.esprit.tic.event.service;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
@Data
public class ImageStorageService {


    private final Path uploadPath;

    @Autowired
    public ImageStorageService() throws IOException {
        // Use the project's root directory (where the application is running)
        String rootPath = System.getProperty("user.dir");

        // Define the upload directory relative to the root directory
        this.uploadPath = Paths.get(rootPath, "uploads");

        // Log the upload path for debugging
        System.out.println("Upload path: " + uploadPath);

        // Create the upload directory if it doesn't exist
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }
    }

    public String storeImage(MultipartFile file) throws IOException {
        // Generate a unique file name
        String fileName = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
        Path destinationPath = uploadPath.resolve(fileName);

        // Log the destination path for debugging


        try {
            // Copy the file to the destination
            Files.copy(file.getInputStream(), destinationPath, StandardCopyOption.REPLACE_EXISTING);
            System.out.println("File copied successfully!");
        } catch (IOException e) {
            System.err.println("Error copying file: " + e.getMessage());
            throw e;
        }

        return fileName;
    }
}
