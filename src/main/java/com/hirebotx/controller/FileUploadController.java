package com.hirebotx.controller;

import com.hirebotx.dto.response.ApiResponse;
import com.hirebotx.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileUploadController {

    private final FileStorageService fileStorageService;

    @PostMapping("/upload-resume/{candidateId}")
    public ResponseEntity<?> uploadResume(
            @PathVariable Long candidateId,
            @RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(new ApiResponse(false, "File is empty"));
            }

            // Validate file type
            String fileName = file.getOriginalFilename();
            if (fileName != null && !isValidResumeFile(fileName)) {
                return ResponseEntity.badRequest()
                        .body(new ApiResponse(false, "Invalid file type. Only PDF, DOC, DOCX files are allowed"));
            }

            String filePath = fileStorageService.storeResume(file, candidateId);
            String downloadUrl = fileStorageService.getFileDownloadUrl(filePath);

            // Extract text from resume for AI processing
            String resumeText = fileStorageService.extractTextFromResume(filePath);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Resume uploaded successfully",
                    "data", Map.of(
                            "filePath", filePath,
                            "downloadUrl", downloadUrl,
                            "fileName", fileName,
                            "resumeText", resumeText
                    )
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to upload resume: " + e.getMessage()));
        }
    }

    @PostMapping("/upload-profile-picture/{candidateId}")
    public ResponseEntity<?> uploadProfilePicture(
            @PathVariable Long candidateId,
            @RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(new ApiResponse(false, "File is empty"));
            }

            // Validate file type
            String fileName = file.getOriginalFilename();
            if (fileName != null && !isValidImageFile(fileName)) {
                return ResponseEntity.badRequest()
                        .body(new ApiResponse(false, "Invalid file type. Only JPG, PNG, GIF files are allowed"));
            }

            String filePath = fileStorageService.storeProfilePicture(file, candidateId);
            String downloadUrl = fileStorageService.getFileDownloadUrl(filePath);

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Profile picture uploaded successfully",
                    "data", Map.of(
                            "filePath", filePath,
                            "downloadUrl", downloadUrl,
                            "fileName", fileName
                    )
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to upload profile picture: " + e.getMessage()));
        }
    }

    @DeleteMapping("/delete")
    public ResponseEntity<?> deleteFile(@RequestParam String filePath) {
        try {
            boolean deleted = fileStorageService.deleteFile(filePath);
            if (deleted) {
                return ResponseEntity.ok(new ApiResponse(true, "File deleted successfully"));
            } else {
                return ResponseEntity.badRequest()
                        .body(new ApiResponse(false, "Failed to delete file"));
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to delete file: " + e.getMessage()));
        }
    }

    @GetMapping("/download/{fileName}")
    public ResponseEntity<?> downloadFile(@PathVariable String fileName) {
        try {
            // This would typically return the file content
            // For now, return the download URL
            String downloadUrl = fileStorageService.getFileDownloadUrl(fileName);
            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "File download URL generated",
                    "data", Map.of("downloadUrl", downloadUrl)
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ApiResponse(false, "Failed to generate download URL: " + e.getMessage()));
        }
    }

    // Helper methods for file validation
    private boolean isValidResumeFile(String fileName) {
        String extension = getFileExtension(fileName).toLowerCase();
        return extension.equals(".pdf") || extension.equals(".doc") ||
                extension.equals(".docx") || extension.equals(".txt");
    }

    private boolean isValidImageFile(String fileName) {
        String extension = getFileExtension(fileName).toLowerCase();
        return extension.equals(".jpg") || extension.equals(".jpeg") ||
                extension.equals(".png") || extension.equals(".gif");
    }

    private String getFileExtension(String fileName) {
        if (fileName == null || !fileName.contains(".")) {
            return "";
        }
        return fileName.substring(fileName.lastIndexOf("."));
    }
}