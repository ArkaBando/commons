package com.paigeon.interceptor;

import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthException;
import com.google.firebase.auth.FirebaseToken;
import com.paigeon.exception.InvalidDataOfBirthException;
import com.paigeon.exception.InvalidHandleException;
import com.paigeon.exception.InvalidTokenException;
import com.paigeon.service.UtilService;
import io.micrometer.tracing.Tracer;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.servlet.HandlerInterceptor;

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@Component
public class FirebaseTokenInterceptor implements HandlerInterceptor {

    private final FirebaseApp firebaseApp;

    private static final ThreadLocal<FirebaseToken> decodedTokenHolder = new ThreadLocal<>();
    @Autowired
    private UtilService utilService;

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
        List<String> exemptUrl = Arrays.asList("/user/api/v1/users/handles","/user/api/v1/users/add");
        long requestInitiatedAt = System.currentTimeMillis();
        request.setAttribute("startTime", requestInitiatedAt);
        String requestURI = request.getRequestURI();
        LOG.info("Request URI : {}",requestURI);
        String idToken = request.getHeader("X-Request-Token");
        if (idToken == null || idToken.isEmpty()) {
            throw new InvalidTokenException("Missing or empty X-Request-Token Header");
        }
        String handleName = request.getHeader("handle");
        //TODO: need to work on logging the Request Object
        //JsonNode requestBody = new ObjectMapper().readTree(request.getInputStream());
        //LOG.info("Request Body : {} ",requestBody);

        if (!exemptUrl.contains(requestURI)&&!StringUtils.hasText(handleName)){
            throw  new InvalidHandleException("Missing or empty handle Header");
        }
        try {
            FirebaseToken decodedToken = FirebaseAuth.getInstance(firebaseApp).verifyIdToken(idToken);
            Object inputAge = decodedToken.getClaims().get("date_of_birth");
            //TEMP: Verifying the user's role as ADMIN and granting access to the admin API.
            if (requestURI.contains("/admin")&&!"ADMIN".equalsIgnoreCase((String)decodedToken.getClaims().get("role"))){
                throw new InvalidTokenException("The user is not authorized to access the API.");
            }
            if (!exemptUrl.contains(requestURI)&&Objects.isNull(inputAge)){
                LOG.info("The user's date of birth was not collected");
                throw  new InvalidDataOfBirthException("Invalid Date of Birth ");
            }else if (!exemptUrl.contains(requestURI)){
                int age = (Period.between(LocalDate.parse((CharSequence) inputAge, DateTimeFormatter.ofPattern("E MMM dd HH:mm:ss 'UTC' yyyy"
                )),LocalDate.now()).getYears());
                String audience = (age >=18)?"ADULTS":"KIDS";
                request.setAttribute("audience",audience);
                LOG.info("User Age : {} AudienceType: {} ",age,audience);
            }
            if (!exemptUrl.contains(requestURI)&&!utilService.validateUserHandle(idToken,handleName,decodedToken.getUid())){
                throw new InvalidHandleException("User HandleName Mismatch");
            }
            request.setAttribute("firebaseToken", decodedToken);
            decodedTokenHolder.set(decodedToken);
            LOG.info("User Info Id :{} Email:{} Name : {} handleName : {}",decodedToken.getUid(),decodedToken.getEmail(),decodedToken.getName(),handleName);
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
