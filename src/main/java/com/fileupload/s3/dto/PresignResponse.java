package com.fileupload.s3.dto;

public record PresignResponse(String url, String uploadId) {
}
