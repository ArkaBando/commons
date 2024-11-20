package com.paigeon.interceptor;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import com.paigeon.exception.InvalidHandleException;
import com.paigeon.exception.InvalidTokenException;
import io.micrometer.tracing.Tracer;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.Date;

@Component
public class FirebaseTokenInterceptor implements HandlerInterceptor {

    private final FirebaseApp firebaseApp;

    private static final ThreadLocal<FirebaseToken> decodedTokenHolder = new ThreadLocal<>();

    public FirebaseTokenInterceptor(FirebaseApp firebaseApp) {
        this.firebaseApp = firebaseApp;
        LOG.info("Firebase APP : " + firebaseApp);
    }

    @Autowired
    private Tracer tracer;

    private static final Logger LOG = LoggerFactory.getLogger(FirebaseTokenInterceptor.class);
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        long requestInitiatedAt = System.currentTimeMillis();
        request.setAttribute("startTime", requestInitiatedAt);
        String requestURI = request.getRequestURI();
        LOG.info("Request URI : {}",requestURI);
        String idToken = request.getHeader("X-Request-Token");
        if (idToken == null || idToken.isEmpty()) {
            throw new InvalidTokenException("Missing or empty X-Request-Token Header");
        }
        String handleName = request.getHeader("handle");
        JsonNode requestBody = new ObjectMapper().readTree(request.getInputStream());
        LOG.info("Request Body : {} ",requestBody);
        if (!StringUtils.hasText(handleName)){
            throw  new InvalidHandleException("Missing or empty handle Header");
        }
        try {
            FirebaseToken decodedToken = FirebaseAuth.getInstance(firebaseApp).verifyIdToken(idToken);
            request.setAttribute("firebaseToken", decodedToken);
            decodedTokenHolder.set(decodedToken);
            LOG.info("User Info Id :{} Email:{} Name : {} handleName : {} X-Request-Token : {} ",decodedToken.getUid(),decodedToken.getEmail(),decodedToken.getName(),handleName,idToken);
            return true;
        } catch (FirebaseAuthException e) {
            LOG.info("Detailed error message is : {}", e.getMessage());
            throw new InvalidTokenException("Invalid ID token : " + e.getMessage(), e);
        }
        finally {
            if (tracer.currentSpan() != null) {
            response.addHeader("traceId", tracer.currentSpan().context().traceId());
            response.addHeader("spanId", tracer.currentSpan().context().spanId());
        }
        }
    }

    public static FirebaseToken getDecodedToken(){
        return decodedTokenHolder.get();
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        long startTime = (Long) request.getAttribute("startTime");
        long endTime = System.currentTimeMillis();
        LOG.info("Completed request: {} {} | Time taken: {} ms", request.getMethod(), request.getRequestURI(), (endTime - startTime));
        if (ex != null) {
            LOG.error("Request raised an exception", ex);
        }
    }
}
