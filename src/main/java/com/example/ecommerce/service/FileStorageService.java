package com.example.ecommerce.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Base64;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class FileStorageService {
    private final Path rootLocation = Paths.get("uploads");

    public FileStorageService() {
        try {
            Files.createDirectories(rootLocation);
        } catch (IOException e) {
            throw new RuntimeException("Could not initialize storage location", e);
        }
    }

    /**
     * Phương thức này xử lý file được gửi lên dưới dạng MultipartFile.
     * FileUploadController đang dùng phương thức này.
     */
    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("Failed to store empty file.");
        }
        try {
            String extension = file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf("."));
            String uniqueFileName = UUID.randomUUID().toString() + extension;
            Path destinationFile = this.rootLocation.resolve(uniqueFileName).normalize().toAbsolutePath();

            try (InputStream inputStream = file.getInputStream()) {
                Files.copy(inputStream, destinationFile, StandardCopyOption.REPLACE_EXISTING);
            }

            return ServletUriComponentsBuilder.fromCurrentContextPath()
                    .path("/uploads/")
                    .path(uniqueFileName)
                    .toUriString();
        } catch (IOException e) {
            throw new RuntimeException("Failed to store file.", e);
        }
    }

    /**
     * Phương thức này xử lý file được gửi lên dưới dạng chuỗi Base64 trong JSON.
     * ProductController đang dùng phương thức này.
     */
    public String storeBase64Image(String base64Image) {
        if (base64Image == null || base64Image.isEmpty()) {
            return null;
        }

        Pattern pattern = Pattern.compile("data:image/(.*?);base64,(.*)");
        Matcher matcher = pattern.matcher(base64Image);

        if (!matcher.find()) {
            throw new RuntimeException("Định dạng chuỗi Base64 không hợp lệ");
        }

        String extension = matcher.group(1);
        String base64Data = matcher.group(2);

        byte[] imageBytes = Base64.getDecoder().decode(base64Data);
        String uniqueFileName = UUID.randomUUID().toString() + "." + extension;

        try {
            Path destinationFile = this.rootLocation.resolve(uniqueFileName).normalize().toAbsolutePath();
            Files.write(destinationFile, imageBytes);

            return ServletUriComponentsBuilder.fromCurrentContextPath()
                    .path("/uploads/")
                    .path(uniqueFileName)
                    .toUriString();
        } catch (IOException e) {
            throw new RuntimeException("Lưu file từ chuỗi Base64 thất bại.", e);
        }
    }
}