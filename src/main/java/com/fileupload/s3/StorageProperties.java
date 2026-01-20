package com.fileupload.s3;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "storage")
public record StorageProperties(String region, String accessKey, String secretKey, String endpoint,
                                String bucket) {

}
