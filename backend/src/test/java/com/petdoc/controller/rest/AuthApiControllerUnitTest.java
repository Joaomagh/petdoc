package com.petdoc.controller.rest;

import com.petdoc.model.Tutor;
import com.petdoc.repository.TutorRepository;
import com.petdoc.security.DemoRateLimiter;
import com.petdoc.service.DemoService;
import com.petdoc.service.PetService;
import com.petdoc.service.TutorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthApiControllerUnitTest {

    @Mock
    private TutorRepository tutorRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private PetService petService;

    @Mock
    private TutorService tutorService;

    @Mock
    private DemoService demoService;

    @Mock
    private DemoRateLimiter demoRateLimiter;

    private AuthApiController authApiController;

    @BeforeEach
    void setUp() {
        authApiController = new AuthApiController(tutorRepository, passwordEncoder, petService, tutorService, demoService, demoRateLimiter);
    }

    @Test
    void determinarRedirectUrl_deveEnviarParaOnboardingQuandoNaoHaPets() {
        Tutor tutor = new Tutor();
        tutor.setId(10L);

        when(petService.contarPetsPorTutor(10L)).thenReturn(0L);

        String redirectUrl = ReflectionTestUtils.invokeMethod(authApiController, "determinarRedirectUrl", tutor);

        assertEquals("/dashboard?onboarding=primeiro-pet", redirectUrl);
    }

    @Test
    void determinarRedirectUrl_deveEnviarParaDashboardQuandoJaHaPets() {
        Tutor tutor = new Tutor();
        tutor.setId(11L);

        when(petService.contarPetsPorTutor(11L)).thenReturn(2L);

        String redirectUrl = ReflectionTestUtils.invokeMethod(authApiController, "determinarRedirectUrl", tutor);

        assertEquals("/dashboard", redirectUrl);
    }
}

