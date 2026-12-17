package com.example.mini_deals

import org.springframework.stereotype.Service
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider
import software.amazon.awssdk.regions.Region
import software.amazon.awssdk.services.s3.S3Configuration
import software.amazon.awssdk.services.s3.model.GetObjectRequest
import software.amazon.awssdk.services.s3.presigner.S3Presigner
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest
import java.net.URI
import java.time.Duration

@Service
class S3Service {

    private val presigner: S3Presigner = S3Presigner.builder()
        .region(Region.US_EAST_1)
        .endpointOverride(URI.create("http://localhost:9005")) // Aponta para o MinIO local
        .credentialsProvider(
            StaticCredentialsProvider.create(
                AwsBasicCredentials.create("minioadmin", "minioadmin")
            )
        )
        .serviceConfiguration(
            S3Configuration.builder().pathStyleAccessEnabled(true).build()
        )
        .build()

    fun gerarLinkTemporario(partnerId: String): String {
        val getObjectRequest = GetObjectRequest.builder()
            .bucket("contracts")
            .key("$partnerId.pdf")
            .build()

        val presignRequest = GetObjectPresignRequest.builder()
            .signatureDuration(Duration.ofSeconds(60)) // Link válido por 60 segundos
            .getObjectRequest(getObjectRequest)
            .build()

        return presigner.presignGetObject(presignRequest).url().toString()
    }
}