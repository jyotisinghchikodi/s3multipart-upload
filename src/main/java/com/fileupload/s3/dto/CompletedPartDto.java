package com.fileupload.s3.dto;

public record CompletedPartDto(int partNumber, String etag, String checksumSHA256) {
}
