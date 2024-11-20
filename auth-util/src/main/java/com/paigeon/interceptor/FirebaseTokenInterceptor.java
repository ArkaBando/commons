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

    private static final ThreadLocal<FirebaseToken> decodedTokenHolder = new ThreadLocal<>();

    public FirebaseTokenInterceptor(FirebaseApp firebaseApp) {
        this.firebaseApp = firebaseApp;
        LOG.info("Firebase APP : " + firebaseApp);
    }

    private static final Logger LOG = LoggerFactory.getLogger(FirebaseTokenInterceptor.class);
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        String requestURI = request.getRequestURI();
        LOG.info("Request URI : {}",requestURI);
        String idToken = request.getHeader("X-Request-Token");
        LOG.info("X-Request-Token : {}", idToken);
        if (idToken == null || idToken.isEmpty()) {
            throw new InvalidTokenException("Missing or empty X-Request-Token Header");
        }
        try {
            FirebaseToken decodedToken = FirebaseAuth.getInstance(firebaseApp).verifyIdToken(idToken);
            request.setAttribute("firebaseToken", decodedToken);
            decodedTokenHolder.set(decodedToken);
            LOG.info("Request object is : {}",request);
            LOG.info("User Id :{} Email:{} Name : {} ",decodedToken.getUid(),decodedToken.getEmail(),decodedToken.getName());
            return true;
        } catch (FirebaseAuthException e) {
            LOG.info("Detailed error message is : {}", e.getMessage());
            throw new InvalidTokenException("Invalid ID token : " + e.getMessage(), e);
        }
    }

    public static FirebaseToken getDecodedToken(){
        return decodedTokenHolder.get();
    }
}
