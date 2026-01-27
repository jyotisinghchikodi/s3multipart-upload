package com.fileupload.s3.dto;

public record PresignRequest(String uploadId, String key, int partNumber, String checksumSHA256, long partSize) {
}
