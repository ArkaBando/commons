package com.paigeon.file.utils;

import com.google.cloud.storage.Blob;
import com.google.cloud.storage.BlobId;
import com.google.cloud.storage.Storage;
import com.google.cloud.storage.StorageOptions;
import lombok.extern.slf4j.Slf4j;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.channels.Channels;
import java.nio.charset.StandardCharsets;

@Slf4j
public class GCSFileReader {

    public static String readObject(String projectId, String bucketName, String objectName) {
        // Initialize the Cloud Storage Client
        log.info("request for reading object : {} , bucket : {} , project : {}",objectName,bucketName,projectId);
        Storage storage = StorageOptions.newBuilder().setProjectId(projectId).build().getService();
        log.debug("fetched storage");
        // Get the blob (file) from the bucket
        Blob blob = storage.get(BlobId.of(bucketName, objectName));
        log.debug("got blob bucket : {}",blob);
        StringBuilder lineAppender = new StringBuilder();
        if (blob != null) {

            // Create a reader from the blob and read the content line by line
            log.debug("reading file : {}",objectName);
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(Channels.newInputStream(blob.reader()), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    log.debug(line);
                    lineAppender.append(line);
                }
            } catch (Exception e) {
                log.error("Error reading from GCS: object: {} bucket : {} , {}" , objectName, bucketName, e.getMessage());
            }
        } else {
            log.error("No such object :{} exists in the bucket : {}",objectName,bucketName);
        }
        return lineAppender.toString();
    }


    public static void downloadObject(String projectId, String bucketName, String objectName, String destinationFilePath) throws IOException {
        // Initialize the Cloud Storage Client
        Storage storage = StorageOptions.newBuilder().setProjectId(projectId).build().getService();

        // Get the blob (file) from the bucket
        Blob blob = storage.get(BlobId.of(bucketName, objectName));

        // Download the file to the specified path
        if (blob != null) {
            blob.downloadTo(java.nio.file.Paths.get(destinationFilePath));
            log.info("File downloaded to :{}" , destinationFilePath);
        } else {
            log.info("No such object exists in the bucket");
        }
    }
}
