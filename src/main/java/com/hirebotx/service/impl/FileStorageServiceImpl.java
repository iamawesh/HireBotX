package com.hirebotx.service.impl;

import com.hirebotx.service.FileStorageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Slf4j
@Service
public class FileStorageServiceImpl implements FileStorageService {

    @Value("${file.upload-dir:uploads}")
    private String uploadDir;

    @Value("${app.base-url:http://localhost:8080}")
    private String baseUrl;

    @Override
    public String storeResume(MultipartFile file, Long candidateId) {
        return storeFile(file, candidateId, "resumes");
    }

    @Override
    public String storeProfilePicture(MultipartFile file, Long candidateId) {
        return storeFile(file, candidateId, "profiles");
    }

    @Override
    public boolean deleteFile(String filePath) {
        try {
            Path path = Paths.get(filePath);
            return Files.deleteIfExists(path);
        } catch (IOException e) {
            log.error("Failed to delete file: {}", filePath, e);
            return false;
        }
    }

    @Override
    public Path loadFile(String filePath) {
        return Paths.get(filePath);
    }

    @Override
    public String getFileDownloadUrl(String filePath) {
        String fileName = Paths.get(filePath).getFileName().toString();
        return baseUrl + "/api/files/download/" + fileName;
    }

    @Override
    public String extractTextFromResume(String filePath) {
        // TODO: Implement resume text extraction using Apache PDFBox or other libraries
        // This is a placeholder implementation
        log.info("Extracting text from resume: {}", filePath);

        try {
            Path path = loadFile(filePath);
            String fileName = path.getFileName().toString().toLowerCase();

            if (fileName.endsWith(".pdf")) {
                return extractTextFromPdf(path);
            } else if (fileName.endsWith(".docx")) {
                return extractTextFromDocx(path);
            } else if (fileName.endsWith(".txt")) {
                return new String(Files.readAllBytes(path));
            }

        } catch (Exception e) {
            log.error("Failed to extract text from resume: {}", filePath, e);
        }

        return "";
    }

    private String storeFile(MultipartFile file, Long candidateId, String fileType) {
        try {
            // Validate file
            if (file.isEmpty()) {
                throw new RuntimeException("File is empty");
            }

            // Create upload directory if it doesn't exist
            Path uploadPath = Paths.get(uploadDir, fileType, candidateId.toString());
            Files.createDirectories(uploadPath);

            // Generate unique filename
            String originalFileName = file.getOriginalFilename();
            String fileExtension = getFileExtension(originalFileName);
            String fileName = UUID.randomUUID().toString() + fileExtension;

            Path filePath = uploadPath.resolve(fileName);

            // Copy file to target location
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            String storedFilePath = filePath.toString();
            log.info("File stored successfully: {}", storedFilePath);

            return storedFilePath;

        } catch (IOException e) {
            log.error("Failed to store file for candidate: {}", candidateId, e);
            throw new RuntimeException("Failed to store file", e);
        }
    }

    private String getFileExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf("."));
    }

    private String extractTextFromPdf(Path pdfPath) {
        // TODO: Implement PDF text extraction using Apache PDFBox
        // Placeholder implementation
        log.info("Extracting text from PDF: {}", pdfPath);
        return "PDF text extraction not implemented yet";
    }

    private String extractTextFromDocx(Path docxPath) {
        // TODO: Implement DOCX text extraction using Apache POI
        // Placeholder implementation
        log.info("Extracting text from DOCX: {}", docxPath);
        return "DOCX text extraction not implemented yet";
    }
}
