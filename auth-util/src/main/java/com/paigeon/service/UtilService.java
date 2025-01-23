package com.paigeon.service;

import com.paigeon.model.UserProfile;

public interface UtilService {

    UserProfile findUserProfile();

    boolean validateUserHandle(String token,String handle,String userId);

     String getUserId();
}
