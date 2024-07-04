package com.paigeon.interceptor;

import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import com.paigeon.config.FirebaseConfig;
import com.paigeon.exception.InvalidTokenException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
public class FirebaseTokenInterceptor implements HandlerInterceptor {

    private final FirebaseApp firebaseApp;

    public FirebaseTokenInterceptor(FirebaseApp firebaseApp) {
        this.firebaseApp = firebaseApp;
    }

    private static final Logger LOG = LoggerFactory.getLogger(FirebaseTokenInterceptor.class);
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        String idToken = request.getHeader("X-Request-Token");
        boolean isValidToken;
        LOG.info("X-Request-Token : " , idToken);
        if (idToken == null || idToken.isEmpty()) {
            isValidToken = false;
            throw new InvalidTokenException("Missing or empty X-Request-Token Header");
        }
        try {
            FirebaseToken decodedToken = FirebaseAuth.getInstance(firebaseApp).verifyIdToken(idToken);
            request.setAttribute("firebaseToken", decodedToken);
            LOG.info("Request object is : " + request);
            isValidToken=true;
        } catch (FirebaseAuthException e) {
            LOG.info("Detailed message is : " + e.getMessage());
            isValidToken=false;
            throw new InvalidTokenException("Invalid ID token", e.getCause());
        }
        return isValidToken;
    }
}
