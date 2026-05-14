package com.bigtech.contentplatform.storage.service;

import com.bigtech.contentplatform.storage.dto.FileUploadResponse;
import org.springframework.web.multipart.MultipartFile;

public interface StorageService {
    FileUploadResponse upload(MultipartFile file);
}

