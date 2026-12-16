package com.petdoc.service;

import com.petdoc.model.Pet;
import com.petdoc.model.Tutor;
import com.petdoc.repository.PetRepository;
import com.petdoc.security.UsuarioLogadoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

/**
 * Unit tests for PetService
 * Tests business logic including authorization (AccessDeniedException)
 */
@ExtendWith(MockitoExtension.class)
class PetServiceTest {

    @Mock
    private PetRepository petRepository;

    @Mock
    private UsuarioLogadoService usuarioLogadoService;

    @InjectMocks
    private PetService petService;

    private Tutor tutorLogado;
    private Tutor outroTutor;
    private Pet petDoTutorLogado;
    private Pet petDeOutroTutor;

    @BeforeEach
    void setUp() {
        tutorLogado = new Tutor();
        tutorLogado.setId(1L);
        tutorLogado.setNome("Tutor Logado");
        tutorLogado.setEmail("tutor@example.com");

        outroTutor = new Tutor();
        outroTutor.setId(2L);
        outroTutor.setNome("Outro Tutor");
        outroTutor.setEmail("outro@example.com");

        petDoTutorLogado = new Pet();
        petDoTutorLogado.setId(1L);
        petDoTutorLogado.setNome("Rex");
        petDoTutorLogado.setEspecie("Cachorro");
        petDoTutorLogado.setTutor(tutorLogado);

        petDeOutroTutor = new Pet();
        petDeOutroTutor.setId(2L);
        petDeOutroTutor.setNome("Mimi");
        petDeOutroTutor.setEspecie("Gato");
        petDeOutroTutor.setTutor(outroTutor);
    }

    @Test
    void testContarPetsPorTutor() {
        // Arrange
        when(petRepository.countByTutorId(1L)).thenReturn(5L);

        // Act
        long resultado = petService.contarPetsPorTutor(1L);

        // Assert
        assertEquals(5L, resultado);
        verify(petRepository, times(1)).countByTutorId(1L);
    }

    @Test
    void testExcluirPet_ComSucesso() {
        // Arrange
        when(usuarioLogadoService.getTutorAutenticado()).thenReturn(tutorLogado);
        when(petRepository.findById(1L)).thenReturn(Optional.of(petDoTutorLogado));
        doNothing().when(petRepository).deleteById(1L);

        // Act
        petService.excluirPet(1L);

        // Assert
        verify(usuarioLogadoService, times(1)).getTutorAutenticado();
        verify(petRepository, times(1)).findById(1L);
        verify(petRepository, times(1)).deleteById(1L);
    }

    @Test
    void testExcluirPet_SemPermissao() {
        // Arrange - tutor logado tentando excluir pet de outro tutor
        when(usuarioLogadoService.getTutorAutenticado()).thenReturn(tutorLogado);
        when(petRepository.findById(2L)).thenReturn(Optional.of(petDeOutroTutor));

        // Act & Assert
        AccessDeniedException exception = assertThrows(AccessDeniedException.class, () -> {
            petService.excluirPet(2L);
        });

        assertEquals("Você não tem permissão para acessar este recurso.", exception.getMessage());
        verify(petRepository, never()).deleteById(anyLong());
    }

    @Test
    void testListarPetsDoTutor_ComSucesso() {
        // Arrange
        Pet pet1 = new Pet();
        pet1.setId(1L);
        pet1.setNome("Rex");

        Pet pet2 = new Pet();
        pet2.setId(2L);
        pet2.setNome("Totó");

        when(usuarioLogadoService.getTutorAutenticado()).thenReturn(tutorLogado);
        when(petRepository.findByTutorId(1L)).thenReturn(Arrays.asList(pet1, pet2));

        // Act
        List<Pet> resultado = petService.listarPetsDoTutor();

        // Assert
        assertNotNull(resultado);
        assertEquals(2, resultado.size());
        assertEquals("Rex", resultado.get(0).getNome());
        verify(petRepository, times(1)).findByTutorId(1L);
    }

    @Test
    void testBuscarPetPorId_ComSucesso() {
        // Arrange
        when(usuarioLogadoService.getTutorAutenticado()).thenReturn(tutorLogado);
        when(petRepository.findById(1L)).thenReturn(Optional.of(petDoTutorLogado));

        // Act
        Pet resultado = petService.buscarPetPorId(1L);

        // Assert
        assertNotNull(resultado);
        assertEquals("Rex", resultado.getNome());
        verify(petRepository, times(1)).findById(1L);
    }

    @Test
    void testBuscarPetPorId_SemPermissao() {
        // Arrange - tutor logado tentando acessar pet de outro tutor
        when(usuarioLogadoService.getTutorAutenticado()).thenReturn(tutorLogado);
        when(petRepository.findById(2L)).thenReturn(Optional.of(petDeOutroTutor));

        // Act & Assert
        AccessDeniedException exception = assertThrows(AccessDeniedException.class, () -> {
            petService.buscarPetPorId(2L);
        });

        assertEquals("Você não tem permissão para acessar este recurso.", exception.getMessage());
    }

    @Test
    void testBuscarPetPorId_PetNaoEncontrado() {
        // Arrange
        when(usuarioLogadoService.getTutorAutenticado()).thenReturn(tutorLogado);
        when(petRepository.findById(999L)).thenReturn(Optional.empty());

        // Act & Assert
        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            petService.buscarPetPorId(999L);
        });

        assertEquals("Pet com ID 999 não encontrado.", exception.getMessage());
    }

    @Test
    void testListarPetsDoTutorComFiltro_SemFiltro() {
        // Arrange
        Pet pet1 = new Pet();
        pet1.setEspecie("Cachorro");
        Pet pet2 = new Pet();
        pet2.setEspecie("Gato");

        when(usuarioLogadoService.getTutorAutenticado()).thenReturn(tutorLogado);
        when(petRepository.findByTutorId(1L)).thenReturn(Arrays.asList(pet1, pet2));

        // Act
        List<Pet> resultado = petService.listarPetsDoTutor(null);

        // Assert
        assertEquals(2, resultado.size());
        verify(petRepository, times(1)).findByTutorId(1L);
        verify(petRepository, never()).findByTutorIdAndEspecie(anyLong(), anyString());
    }

    @Test
    void testListarPetsDoTutorComFiltro_EmBranco() {
        // Arrange
        Pet pet1 = new Pet();
        pet1.setEspecie("Cachorro");
        Pet pet2 = new Pet();
        pet2.setEspecie("Gato");

        when(usuarioLogadoService.getTutorAutenticado()).thenReturn(tutorLogado);
        when(petRepository.findByTutorId(1L)).thenReturn(Arrays.asList(pet1, pet2));

        // Act
        List<Pet> resultado = petService.listarPetsDoTutor("   ");

        // Assert
        assertEquals(2, resultado.size());
        verify(petRepository, times(1)).findByTutorId(1L);
        verify(petRepository, never()).findByTutorIdAndEspecie(anyLong(), anyString());
    }

    @Test
    void testListarPetsDoTutorComFiltro_ComFiltro() {
        // Arrange
        Pet pet1 = new Pet();
        pet1.setEspecie("Cachorro");

        when(usuarioLogadoService.getTutorAutenticado()).thenReturn(tutorLogado);
        when(petRepository.findByTutorIdAndEspecie(1L, "Cachorro")).thenReturn(Arrays.asList(pet1));

        // Act
        List<Pet> resultado = petService.listarPetsDoTutor("Cachorro");

        // Assert
        assertEquals(1, resultado.size());
        assertEquals("Cachorro", resultado.get(0).getEspecie());
        verify(petRepository, times(1)).findByTutorIdAndEspecie(1L, "Cachorro");
    }

    @Test
    void testSalvarPet() {
        // Arrange
        Pet pet = new Pet();
        pet.setNome("Bobby");
        pet.setEspecie("Cachorro");

        when(petRepository.save(any(Pet.class))).thenAnswer(invocation -> {
            Pet savedPet = invocation.getArgument(0);
            savedPet.setId(10L);
            return savedPet;
        });

        // Act
        Pet resultado = petService.salvarPet(pet);

        // Assert
        assertNotNull(resultado);
        assertEquals(10L, resultado.getId());
        assertEquals("Bobby", resultado.getNome());
        verify(petRepository, times(1)).save(pet);
    }
}
