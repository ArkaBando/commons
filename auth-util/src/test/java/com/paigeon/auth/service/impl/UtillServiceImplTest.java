package com.paigeon.auth.service.impl;

import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseToken;
import com.paigeon.auth.service.UtillServiceTest;
import com.paigeon.exception.InvalidTokenException;
import com.paigeon.service.impl.UtilServiceImpl;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
@Disabled
public class UtillServiceImplTest implements UtillServiceTest {

    @InjectMocks
    private UtilServiceImpl utillService;

    @Mock
    private FirebaseApp firebaseApp;

    @Mock
    private FirebaseAuth firebaseAuth;

    @Mock
    private FirebaseToken firebaseToken;

    @Mock
    private HttpServletRequest request;

    @BeforeEach
    public void setup() {

        MockitoAnnotations.openMocks(this);
        MockHttpServletRequest mockRequest = new MockHttpServletRequest();
        mockRequest.addHeader("X-Request-Token", "sample-id-token");
        mockRequest.addHeader("handle", "sample-handle");
         firebaseApp = mock(FirebaseApp.class);
       // FirebaseOptions options = mock(FirebaseOptions.class);


        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(mockRequest));

       // when(FirebaseAuth.getInstance(firebaseApp)).thenReturn(firebaseAuth);
    }
/*
    @Test
    public void testFindUserProfile_Success() throws FirebaseAuthException {
        when(firebaseAuth.verifyIdToken(UUID.randomUUID().toString())).thenReturn(firebaseToken);
        when(firebaseToken.getUid()).thenReturn("user123");
        when(firebaseToken.getName()).thenReturn("John Doe");
        when(firebaseToken.getPicture()).thenReturn("http://profile-url.com");

        UserProfile userProfile = utillService.findUserProfile();

        assertNotNull(userProfile);
        assertEquals("user123", userProfile.getId());
        assertEquals("John Doe", userProfile.getName());
        assertEquals("http://profile-url.com", userProfile.getProfileUrl());
        assertEquals("sample-handle", userProfile.getUserHandle().getHandleName());
    }
*/

    @Test
    public void testFindUserProfile_MissingToken() {
        MockHttpServletRequest mockRequest = new MockHttpServletRequest();
        mockRequest.addHeader("handle", "sample-handle");

        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(mockRequest));

        InvalidTokenException exception = assertThrows(InvalidTokenException.class, () -> {
            utillService.findUserProfile();
        });

        assertEquals("User token Is Experienced Or Handle Name Is Missing", exception.getMessage());
    }

    @Test
    public void testFindUserProfile_MissingHandle() {
        MockHttpServletRequest mockRequest = new MockHttpServletRequest();
        mockRequest.addHeader("X-Request-Token", "sample-id-token");

        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(mockRequest));

        InvalidTokenException exception = assertThrows(InvalidTokenException.class, () -> {
            utillService.findUserProfile();
        });

        assertEquals("User token Is Experienced Or Handle Name Is Missing", exception.getMessage());
    }

}

