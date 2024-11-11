package com.paigeon.service;

import com.paigeon.model.UserProfile;
import org.springframework.http.HttpHeaders;

public interface UtillService {

    UserProfile findUserProfile();
}
