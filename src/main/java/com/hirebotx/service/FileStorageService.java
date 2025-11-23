package com.hirebotx.service;

import org.springframework.web.multipart.MultipartFile;
import java.nio.file.Path;

public interface FileStorageService {

    String storeResume(MultipartFile file, Long candidateId);

    String storeProfilePicture(MultipartFile file, Long candidateId);

    boolean deleteFile(String filePath);

    Path loadFile(String filePath);

    String getFileDownloadUrl(String filePath);

    String extractTextFromResume(String filePath);
}
