package com.fileupload.s3.service;

import com.fileupload.s3.StorageProperties;
import com.fileupload.s3.dto.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PresignedUploadPartRequest;
import software.amazon.awssdk.services.s3.presigner.model.UploadPartPresignRequest;

import java.time.Duration;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MultipartUploadService {

    private final S3Client s3;
    @Qualifier("presigner")
    private final S3Presigner presigner;
    private final StorageProperties props;

    public InitUploadResponse initUpload(InitUploadRequest req) {

        String key =  req.fileName();

        CreateMultipartUploadResponse res =
                s3.createMultipartUpload(
                        CreateMultipartUploadRequest.builder()
                                .bucket(props.bucket())
                                .key(key)
                                .contentType(req.contentType())
                                .build()
                );

        return new InitUploadResponse(res.uploadId(), props.bucket()+"/"+key);
    }

    public PresignResponse presign(PresignRequest req) {

            UploadPartRequest uploadPartRequest =
                    UploadPartRequest.builder()
                            .bucket(props.bucket())
                            .key(req.key())
                            .uploadId(req.uploadId())
                            .partNumber(req.partNumber())
                            .contentLength(req.partSize()) // optional but recommended
                            .checksumAlgorithm(ChecksumAlgorithm.SHA256) // ✅ Enable SHA-256 checksum
                            .checksumSHA256(req.checksumSHA256())
                            .build();

            UploadPartPresignRequest presignRequest =
                    UploadPartPresignRequest.builder()
                            .signatureDuration(Duration.ofMinutes(10))
                            .uploadPartRequest(uploadPartRequest)

                            .build();

            PresignedUploadPartRequest presignedRequest =
                    presigner.presignUploadPart(presignRequest);

        String url = presignedRequest.url().toExternalForm();
//        url = url.replace("fileup.localhost", "localhost");
        System.out.println(url);
        return new PresignResponse(url, req.uploadId());

    }

    public void complete(CompleteUploadRequest req) {
        String key = req.key().split("/")[1];
        System.out.println("parts size for final upload : "+req.parts().size());
        List<CompletedPart> parts =
                req.parts().stream()
                        .map(p ->
                                CompletedPart.builder()
                                        .partNumber(p.partNumber())
                                        .eTag(p.etag())
                                        .checksumSHA256(p.checksumSHA256())
                                        .build()
                        )
                        .toList();

        CompleteMultipartUploadResponse response = s3.completeMultipartUpload(
                CompleteMultipartUploadRequest.builder()
                        .bucket(props.bucket())
                        .key(key)
                        .uploadId(req.uploadId())
                        .multipartUpload(
                                CompletedMultipartUpload.builder()
                                        .parts(parts)
                                        .build()
                        )
                        .build()
        );

    }

    public void abort(AbortUploadRequest req) {

        s3.abortMultipartUpload(
                AbortMultipartUploadRequest.builder()
                        .bucket(props.bucket())
                        .key(req.key())
                        .uploadId(req.uploadId())
                        .build()
        );
    }
}
