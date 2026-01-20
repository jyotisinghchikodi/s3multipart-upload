package com.fileupload.s3.dto;


import java.util.List;

public record CompleteUploadRequest(String uploadId, String key, List<CompletedPartDto> parts) {}

