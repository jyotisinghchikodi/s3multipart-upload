package com.fileupload.s3.config;

import com.fileupload.s3.StorageProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.AwsCredentialsProvider;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.S3ClientBuilder;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.sts.StsClient;
import software.amazon.awssdk.services.sts.auth.StsAssumeRoleCredentialsProvider;
import software.amazon.awssdk.services.sts.model.AssumeRoleRequest;

import java.net.URI;

@Configuration
public class S3ClientConfig {

    @Bean
    S3Client s3Client(StorageProperties props) {

        S3ClientBuilder builder = S3Client.builder()
                .region(Region.of(props.region()))
                .credentialsProvider(
                        StaticCredentialsProvider.create(
                                AwsBasicCredentials.create(
                                        props.accessKey(),
                                        props.secretKey()
                                )
                        )
                );

        if (props.endpoint() != null) {
            builder.endpointOverride(URI.create(props.endpoint()))
                    .forcePathStyle(true); // REQUIRED for MinIO
        }

        return builder.build();
    }
    @Bean(name = "presigner")
    S3Presigner presigner(StorageProperties props) {

        return S3Presigner.builder()
                .endpointOverride(URI.create(props.endpoint()))
                .credentialsProvider(
                        StaticCredentialsProvider.create(
                                AwsBasicCredentials.create(
                                        props.accessKey(), props.secretKey()
                                )
                        )
                )
                .region(Region.of(props.region()))
                .build();
    }


    @Bean
    public StsClient stsClient(StorageProperties props) {
        return StsClient.builder()
                .region(Region.of(props.region()))
                .build();
    }

    @Bean
    public AwsCredentialsProvider presignCredentialsProvider(StsClient stsClient) {

        AssumeRoleRequest assumeRoleRequest =
                AssumeRoleRequest.builder()
                        .roleArn("arn:aws:iam::<ACCOUNT_ID>:role/s3-presign-role")
                        .roleSessionName("s3-presign-session")
                        .durationSeconds(900) // 15 minutes
                        .build();

        return StsAssumeRoleCredentialsProvider.builder()
                .stsClient(stsClient)
                .refreshRequest(assumeRoleRequest)
                .build(); // 🔁 auto refresh happens here
    }

    @Bean
    public S3Presigner s3Presigner(AwsCredentialsProvider presignCredentialsProvider, StorageProperties props) {

        return S3Presigner.builder()
                .region(Region.of(props.region()))
                .credentialsProvider(presignCredentialsProvider)
                .build();
    }
}
