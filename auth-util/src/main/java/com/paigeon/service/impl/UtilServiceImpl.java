package com.paigeon.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import com.paigeon.exception.InvalidHandleException;
import com.paigeon.exception.InvalidTokenException;
import com.paigeon.model.UserHandle;
import com.paigeon.model.UserProfile;
import com.paigeon.service.UtilService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.http.*;

import java.util.Collections;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class UtilServiceImpl implements UtilService {
    @Autowired
    private FirebaseApp firebaseApp;
    @Autowired
    private  RestTemplate restTemplate;
    @Value("${base.url}")
    private String apiUrl;

    @Override
    public UserProfile findUserProfile() {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
        String idTokens = request.getHeader("X-Request-Token");
        String handelName = request.getHeader("handle");
        if ((idTokens!=null&& !idTokens.isBlank())) {
            if ((handelName!=null&&!handelName.isBlank())) {
                UserProfile userProfile = getUserProfile(idTokens);
                //TODO: Implement a function to verify if the provided handle name exists in the database for the specified user, by validating both the handle name and the user ID."
                userProfile.setUserHandle(new UserHandle(handelName));
                return userProfile;
            }
            throw new InvalidHandleException("User Handle Name Is Missing");
        }
        throw new InvalidTokenException("User token Is Experienced");
    }

    @Override
    public boolean validateUserHandle(String token,String handle, String userId) {
        log.info("Validating the User Handle {} ",handle);
        HttpHeaders httpHeaders =  getHeadersForMediaService(token,handle);
        HttpEntity<Void> entity = new HttpEntity<>(httpHeaders);
        String baseUrl =apiUrl+"/userHandles/handleName";
        try {
            ResponseEntity<String> responseEntity = restTemplate.exchange(baseUrl, HttpMethod.GET, entity, String.class);
            ObjectMapper objectMapper = new ObjectMapper();
            if (HttpStatus.OK.equals(responseEntity.getStatusCode())) {
                List<Map<String, Object>> apiResponses = objectMapper.readValue(responseEntity.getBody(), new TypeReference<List<Map<String, Object>>>() {
                });
                log.info("Api Response is : {}", responseEntity.getBody());
                if (userId.equals(apiResponses.get(0).get("userId")))
                    return true;
            }
        } catch (Exception e) {
            log.info("Error Will Calling the Get Handle Api");
            throw new InvalidTokenException("Handle Mismatch");
        }
        return false;
    }

    /**
     * Helper method to set up the necessary headers for the API request
     * @param token The X-Request-Token from the incoming request
     * @param handle The user handle name
     * @return HttpHeaders with the required headers
     */
    private HttpHeaders getHeadersForMediaService(String token, String handle) {
        log.info("Creating a HttpHeader by adding token : {} and the handle : {}",token,handle);
        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
        headers.set("X-Request-Token", token);
        headers.set("handle", handle);
        return headers;
    }


    private UserProfile getUserProfile(String idToken) {
        try {
            FirebaseToken userRecord = FirebaseAuth.getInstance(firebaseApp).verifyIdToken(idToken);
            UserProfile userProfile = new UserProfile();
            userProfile.setId(userRecord.getUid());
            userProfile.setName(userRecord.getName());
            userProfile.setProfileUrl(userRecord.getPicture());
            return  userProfile;
        } catch (FirebaseAuthException e) {
            throw new InvalidTokenException(e.getMessage());
        }
    }
    @Override
    public String getUserId(){
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
        String idTokens = request.getHeader("X-Request-Token");
        return getUserProfile(idTokens).getId();
    }
}
