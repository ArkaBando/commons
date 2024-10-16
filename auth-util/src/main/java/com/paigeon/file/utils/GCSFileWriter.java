package com.paigeon.file.utils;

import com.google.cloud.storage.BlobId;
import com.google.cloud.storage.BlobInfo;
import com.google.cloud.storage.Storage;
import com.google.cloud.storage.StorageOptions;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.StringUtils;

import java.nio.charset.StandardCharsets;

@Slf4j
public class GCSFileWriter {

    public static String uploadStringAsFile(String content, String bucketName, String fileName , String folder) {
        Storage storage = StorageOptions.getDefaultInstance().getService();
        // Create a BlobId with the bucket and filename
        BlobId blobId = BlobId.of(bucketName, fileName);
        // Create a BlobInfo object using the BlobId
        BlobInfo blobInfo = BlobInfo.newBuilder(blobId).build();

        // Upload the string content as a file to GCS
        storage.create(blobInfo, content.getBytes(StandardCharsets.UTF_8));

        // Return the public URL of the uploaded file (if the bucket allows public access)
        return StringUtils.hasLength(folder)? String.format("https://storage.googleapis.com/%s/%s/%s", bucketName, folder, fileName):
                String.format("https://storage.googleapis.com/%s/%s", bucketName, fileName);
    }
}
