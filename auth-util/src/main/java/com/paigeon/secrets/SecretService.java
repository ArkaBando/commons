package com.paigeon.secrets;

import com.google.cloud.secretmanager.v1.AccessSecretVersionRequest;
import com.google.cloud.secretmanager.v1.SecretManagerServiceClient;
import com.google.cloud.secretmanager.v1.SecretPayload;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class SecretService {

    public String getSecret(String projectId,String secretId) {
        String secretName = String.format("projects/%s/secrets/%s/versions/latest", projectId, secretId);
        try (SecretManagerServiceClient client = SecretManagerServiceClient.create()) {
            AccessSecretVersionRequest request = AccessSecretVersionRequest.newBuilder()
                    .setName(secretName)
                    .build();
            SecretPayload payload = client.accessSecretVersion(request).getPayload();
            return payload.getData().toStringUtf8();
        } catch (Exception e) {
            log.error("error in getting secrets : {}",e.getMessage());
            throw new RuntimeException("Failed to access secret: " + secretId, e);
        }
    }
}