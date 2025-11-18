package com.petdoc.service;

import com.petdoc.dto.web.TutorCadastroDTO;
import com.petdoc.model.Tutor;
import com.petdoc.repository.TutorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit tests for TutorService
 * Tests business logic including duplicate email validation and password encryption
 */
@ExtendWith(MockitoExtension.class)
class TutorServiceTest {

    @Mock
    private TutorRepository tutorRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private TutorService tutorService;

    private TutorCadastroDTO tutorCadastroDTO;

    @BeforeEach
    void setUp() {
        tutorCadastroDTO = new TutorCadastroDTO(
            "João Silva",
            "joao@example.com",
            "senha123"
        );
    }

    @Test
    void testCadastrar_ComSucesso() {
        // Arrange
        when(tutorRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(passwordEncoder.encode(anyString())).thenReturn("senha_criptografada");
        when(tutorRepository.save(any(Tutor.class))).thenAnswer(invocation -> {
            Tutor tutor = invocation.getArgument(0);
            tutor.setId(1L);
            return tutor;
        });

        // Act
        Tutor resultado = tutorService.cadastrar(tutorCadastroDTO);

        // Assert
        assertNotNull(resultado);
        assertEquals("João Silva", resultado.getNome());
        assertEquals("joao@example.com", resultado.getEmail());
        assertEquals("senha_criptografada", resultado.getSenha());
        verify(tutorRepository, times(1)).findByEmail("joao@example.com");
        verify(passwordEncoder, times(1)).encode("senha123");
        verify(tutorRepository, times(1)).save(any(Tutor.class));
    }

    @Test
    void testCadastrar_ComEmailDuplicado() {
        // Arrange
        Tutor tutorExistente = new Tutor();
        tutorExistente.setEmail("joao@example.com");
        when(tutorRepository.findByEmail(anyString())).thenReturn(Optional.of(tutorExistente));

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            tutorService.cadastrar(tutorCadastroDTO);
        });

        assertEquals("E-mail já cadastrado no sistema.", exception.getMessage());
        verify(tutorRepository, times(1)).findByEmail("joao@example.com");
        verify(passwordEncoder, never()).encode(anyString());
        verify(tutorRepository, never()).save(any(Tutor.class));
    }

    @Test
    void testBuscarTutorPorEmail_Encontrado() {
        // Arrange
        Tutor tutor = new Tutor();
        tutor.setId(1L);
        tutor.setEmail("joao@example.com");
        tutor.setNome("João Silva");
        when(tutorRepository.findByEmail("joao@example.com")).thenReturn(Optional.of(tutor));

        // Act
        Tutor resultado = tutorService.buscarTutorPorEmail("joao@example.com");

        // Assert
        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        assertEquals("joao@example.com", resultado.getEmail());
        verify(tutorRepository, times(1)).findByEmail("joao@example.com");
    }

    @Test
    void testBuscarTutorPorEmail_NaoEncontrado() {
        // Arrange
        when(tutorRepository.findByEmail("inexistente@example.com")).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            tutorService.buscarTutorPorEmail("inexistente@example.com");
        });

        assertEquals("Tutor não encontrado", exception.getMessage());
        verify(tutorRepository, times(1)).findByEmail("inexistente@example.com");
    }
}
