package com.paigeon.service.impl;

import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import com.paigeon.exception.InvalidTokenException;
import com.paigeon.model.UserHandle;
import com.paigeon.model.UserProfile;
import com.paigeon.service.UtillService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.List;

@Service
public class UtillServiceImpl implements UtillService {
    @Autowired
    private FirebaseApp firebaseApp;
    @Override
    public UserProfile findUserProfile() {
        HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
        String idTokens = request.getHeader("X-Request-Token");
        String handelNames = request.getHeader("handle");
           if ((idTokens!=null&& !idTokens.isBlank()) &&(handelNames!=null&&!handelNames.isBlank())) {
               UserProfile userProfile = getUserProfile(idTokens);
               //TODO: Implement a function to verify if the provided handle name exists in the database for the specified user, by validating both the handle name and the user ID."
               userProfile.setUserHandle(new UserHandle(handelNames));
               return userProfile;
           }
        throw new InvalidTokenException("User token Is Experienced Or Handle Name Is Missing");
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
}
