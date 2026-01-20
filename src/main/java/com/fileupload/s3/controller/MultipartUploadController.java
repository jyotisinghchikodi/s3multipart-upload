package com.fileupload.s3.controller;

import com.fileupload.s3.dto.*;
import com.fileupload.s3.service.MultipartUploadService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/upload")
@RequiredArgsConstructor
public class MultipartUploadController {

    private final MultipartUploadService service;

    @PostMapping("/init")
    public InitUploadResponse init(@RequestBody InitUploadRequest req) {
        return service.initUpload(req);
    }

    @PostMapping("/presign")
    public PresignResponse presign(@RequestBody PresignRequest req) {
        return service.presign(req);
    }

    @PostMapping("/complete")
    public void complete(@RequestBody CompleteUploadRequest req) {
        service.complete(req);
    }

    @PostMapping("/abort")
    public void abort(@RequestBody AbortUploadRequest req) {
        service.abort(req);
    }
}
