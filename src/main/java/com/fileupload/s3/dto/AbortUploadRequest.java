package com.fileupload.s3.dto;

public record AbortUploadRequest(String uploadId, String key) {
}
