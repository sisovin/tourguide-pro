package com.tourguidepro.backend.storage

import software.amazon.awssdk.auth.credentials.AwsBasicCredentials
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider
import software.amazon.awssdk.regions.Region
import software.amazon.awssdk.services.s3.S3Client
import software.amazon.awssdk.services.s3.model.PutObjectRequest
import software.amazon.awssdk.services.s3.model.GetObjectRequest
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest
import software.amazon.awssdk.core.sync.RequestBody
import software.amazon.awssdk.core.sync.ResponseTransformer
import java.io.InputStream
import java.net.URL

class S3Service(
    accessKey: String,
    secretKey: String,
    private val region: String,
    private val bucketName: String
) {
    private val s3Client = S3Client.builder()
        .region(Region.of(region))
        .credentialsProvider(StaticCredentialsProvider.create(
            AwsBasicCredentials.create(accessKey, secretKey)
        ))
        .build()

    fun uploadFile(key: String, inputStream: InputStream, contentType: String? = null): String {
        val putRequest = PutObjectRequest.builder()
            .bucket(bucketName)
            .key(key)
            .contentType(contentType ?: "application/octet-stream")
            .build()

        s3Client.putObject(putRequest, RequestBody.fromInputStream(inputStream, -1))

        return "https://${bucketName}.s3.${region}.amazonaws.com/${key}"
    }

    fun downloadFile(key: String): InputStream {
        val getRequest = GetObjectRequest.builder()
            .bucket(bucketName)
            .key(key)
            .build()

        return s3Client.getObject(getRequest, ResponseTransformer.toInputStream())
    }

    fun deleteFile(key: String) {
        val deleteRequest = DeleteObjectRequest.builder()
            .bucket(bucketName)
            .key(key)
            .build()

        s3Client.deleteObject(deleteRequest)
    }

    fun getFileUrl(key: String): String {
        return "https://${bucketName}.s3.${region}.amazonaws.com/${key}"
    }
}
