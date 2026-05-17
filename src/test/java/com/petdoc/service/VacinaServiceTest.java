package com.petdoc.service;

import com.petdoc.model.Pet;
import com.petdoc.model.Tutor;
import com.petdoc.model.Vacina;
import com.petdoc.model.VacinaModelo;
import com.petdoc.repository.VacinaRepository;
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
 * Unit tests for VacinaService
 * Tests business logic including authorization (AccessDeniedException)
 */
@ExtendWith(MockitoExtension.class)
class VacinaServiceTest {

    @Mock
    private VacinaRepository vacinaRepository;

    @Mock
    private PetService petService;

    @Mock
    private UsuarioLogadoService usuarioLogadoService;

    @Mock
    private VacinaModeloService vacinaModeloService;

    @InjectMocks
    private VacinaService vacinaService;

    private Tutor tutorLogado;
    private Tutor outroTutor;
    private Pet petDoTutorLogado;
    private Pet petDeOutroTutor;
    private Vacina vacinaDoTutorLogado;
    private Vacina vacinaDeOutroTutor;

    @BeforeEach
    void setUp() {
        tutorLogado = new Tutor();
        tutorLogado.setId(1L);
        tutorLogado.setNome("Tutor Logado");

        outroTutor = new Tutor();
        outroTutor.setId(2L);
        outroTutor.setNome("Outro Tutor");

        petDoTutorLogado = new Pet();
        petDoTutorLogado.setId(1L);
        petDoTutorLogado.setNome("Rex");
        petDoTutorLogado.setTutor(tutorLogado);

        petDeOutroTutor = new Pet();
        petDeOutroTutor.setId(2L);
        petDeOutroTutor.setNome("Mimi");
        petDeOutroTutor.setTutor(outroTutor);

        vacinaDoTutorLogado = new Vacina();
        vacinaDoTutorLogado.setId(1L);
        vacinaDoTutorLogado.setPet(petDoTutorLogado);
        vacinaDoTutorLogado.setDataAplicacao(LocalDate.now().minusDays(30));
        vacinaDoTutorLogado.setDataReforco(LocalDate.now().plusMonths(1));

        vacinaDeOutroTutor = new Vacina();
        vacinaDeOutroTutor.setId(2L);
        vacinaDeOutroTutor.setPet(petDeOutroTutor);
        vacinaDeOutroTutor.setDataAplicacao(LocalDate.now().minusDays(30));
    }

    @Test
    void testContarTotalVacinasPorTutor() {
        // Arrange
        when(vacinaRepository.countByPetTutorId(1L)).thenReturn(10L);

        // Act
        long resultado = vacinaService.contarTotalVacinasPorTutor(1L);

        // Assert
        assertEquals(10L, resultado);
        verify(vacinaRepository, times(1)).countByPetTutorId(1L);
    }

    @Test
    void testContarVacinasVencidas() {
        // Arrange
        LocalDate hoje = LocalDate.now();
        when(vacinaRepository.countByPetTutorIdAndDataReforcoBefore(1L, hoje)).thenReturn(3L);

        // Act
        long resultado = vacinaService.contarVacinasVencidas(1L);

        // Assert
        assertEquals(3L, resultado);
        verify(vacinaRepository, times(1)).countByPetTutorIdAndDataReforcoBefore(1L, hoje);
    }

    @Test
    void testContarLembretesAtivos() {
        // Arrange
        LocalDate hoje = LocalDate.now();
        when(vacinaRepository.countByPetTutorIdAndDataReforcoGreaterThanEqual(1L, hoje)).thenReturn(5L);

        // Act
        long resultado = vacinaService.contarLembretesAtivos(1L);

        // Assert
        assertEquals(5L, resultado);
        verify(vacinaRepository, times(1)).countByPetTutorIdAndDataReforcoGreaterThanEqual(1L, hoje);
    }

    @Test
    void testCriarVacina_ComVacinaModelo() {
        // Arrange
        VacinaModelo modelo = new VacinaModelo();
        modelo.setId(1L);
        modelo.setNome("V10");

        when(vacinaModeloService.buscarPorId(1L)).thenReturn(modelo);
        when(vacinaRepository.save(any(Vacina.class))).thenAnswer(invocation -> {
            Vacina v = invocation.getArgument(0);
            v.setId(100L);
            return v;
        });

        // Act
        Vacina resultado = vacinaService.criarVacina(
                petDoTutorLogado,
                1L, // vacinaModeloId
                null,
                LocalDate.now(),
                LocalDate.now().plusMonths(1),
                "LOTE123"
        );

        // Assert
        assertNotNull(resultado);
        assertEquals(100L, resultado.getId());
        assertEquals(modelo, resultado.getVacinaModelo());
        assertNull(resultado.getNomeCustomizado());
        verify(vacinaModeloService, times(1)).buscarPorId(1L);
        verify(vacinaRepository, times(1)).save(any(Vacina.class));
    }

    @Test
    void testCriarVacina_ComNomeCustomizado() {
        // Arrange
        when(vacinaRepository.save(any(Vacina.class))).thenAnswer(invocation -> {
            Vacina v = invocation.getArgument(0);
            v.setId(100L);
            return v;
        });

        // Act
        Vacina resultado = vacinaService.criarVacina(
                petDoTutorLogado,
                null, // vacinaModeloId
                "Vacina Customizada",
                LocalDate.now(),
                LocalDate.now().plusMonths(1),
                "LOTE456"
        );

        // Assert
        assertNotNull(resultado);
        assertEquals("Vacina Customizada", resultado.getNomeCustomizado());
        assertNull(resultado.getVacinaModelo());
        assertEquals("LOTE456", resultado.getLote());
        verify(vacinaModeloService, never()).buscarPorId(anyLong());
        verify(vacinaRepository, times(1)).save(any(Vacina.class));
    }

    @Test
    void testCriarVacina_SemLote_DeveUsarValorPadrao() {

        when(vacinaRepository.save(any(Vacina.class))).thenAnswer(invocation -> {
            Vacina v = invocation.getArgument(0);
            v.setId(100L);
            return v;
        });

        Vacina resultado = vacinaService.criarVacina(
                petDoTutorLogado,
                null, // vacinaModeloId
                "Vacina Customizada",
                LocalDate.now(),
                LocalDate.now().plusMonths(1),
                null // lote nulo
        );

        assertNotNull(resultado);
        assertEquals("Não Informado", resultado.getLote());
        verify(vacinaRepository, times(1)).save(any(Vacina.class));
    }

    @Test
    void testCriarVacina_ComLoteVazio_DeveUsarValorPadrao() {

        when(vacinaRepository.save(any(Vacina.class))).thenAnswer(invocation -> {
            Vacina v = invocation.getArgument(0);
            v.setId(100L);
            return v;
        });

        Vacina resultado = vacinaService.criarVacina(
                petDoTutorLogado,
                null, // vacinaModeloId
                "Vacina Customizada",
                LocalDate.now(),
                LocalDate.now().plusMonths(1),
                "   " // lote com apenas espaços
        );

        assertNotNull(resultado);
        assertEquals("Não Informado", resultado.getLote());
        verify(vacinaRepository, times(1)).save(any(Vacina.class));
    }

    @Test
    void testCriarVacina_SemModeloESemNome_LancaExcecao() {
        // Act & Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            vacinaService.criarVacina(
                    petDoTutorLogado,
                    null,
                    null,
                    LocalDate.now(),
                    LocalDate.now().plusMonths(1),
                    "LOTE789"
            );
        });

        assertEquals("É necessário selecionar uma vacina do catálogo ou informar um nome customizado", exception.getMessage());
        verify(vacinaRepository, never()).save(any(Vacina.class));
    }

    @Test
    void testListarVacinasPorPet() {
        // Arrange
        Vacina v1 = new Vacina();
        v1.setId(1L);
        Vacina v2 = new Vacina();
        v2.setId(2L);

        when(petService.buscarPetPorId(1L)).thenReturn(petDoTutorLogado);
        when(vacinaRepository.findByPetIdOrderByDataAplicacaoDesc(1L)).thenReturn(Arrays.asList(v1, v2));

        // Act
        List<Vacina> resultado = vacinaService.listarVacinasPorPet(1L);

        // Assert
        assertEquals(2, resultado.size());
        verify(petService, times(1)).buscarPetPorId(1L);
        verify(vacinaRepository, times(1)).findByPetIdOrderByDataAplicacaoDesc(1L);
    }

    @Test
    void testBuscarVacinaPorId_ComSucesso() {
        // Arrange
        when(usuarioLogadoService.getTutorAutenticado()).thenReturn(tutorLogado);
        when(vacinaRepository.findById(1L)).thenReturn(Optional.of(vacinaDoTutorLogado));

        // Act
        Vacina resultado = vacinaService.buscarVacinaPorId(1L);

        // Assert
        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        verify(vacinaRepository, times(1)).findById(1L);
    }

    @Test
    void testBuscarVacinaPorId_SemPermissao() {
        // Arrange - tutor logado tentando acessar vacina de outro tutor
        when(usuarioLogadoService.getTutorAutenticado()).thenReturn(tutorLogado);
        when(vacinaRepository.findById(2L)).thenReturn(Optional.of(vacinaDeOutroTutor));

        // Act & Assert
        AccessDeniedException exception = assertThrows(AccessDeniedException.class, () -> {
            vacinaService.buscarVacinaPorId(2L);
        });

        assertEquals("Você não tem permissão para acessar este recurso.", exception.getMessage());
    }

    @Test
    void testExcluirVacina_ComSucesso() {
        // Arrange
        when(usuarioLogadoService.getTutorAutenticado()).thenReturn(tutorLogado);
        when(vacinaRepository.findById(1L)).thenReturn(Optional.of(vacinaDoTutorLogado));
        doNothing().when(vacinaRepository).delete(any(Vacina.class));

        // Act
        vacinaService.excluirVacina(1L);

        // Assert
        verify(vacinaRepository, times(1)).delete(vacinaDoTutorLogado);
    }

    @Test
    void testExcluirVacina_SemPermissao() {
        // Arrange
        when(usuarioLogadoService.getTutorAutenticado()).thenReturn(tutorLogado);
        when(vacinaRepository.findById(2L)).thenReturn(Optional.of(vacinaDeOutroTutor));

        // Act & Assert
        AccessDeniedException exception = assertThrows(AccessDeniedException.class, () -> {
            vacinaService.excluirVacina(2L);
        });

        assertEquals("Você não tem permissão para acessar este recurso.", exception.getMessage());
        verify(vacinaRepository, never()).delete(any(Vacina.class));
    }
}