package com.petdoc.service;

import com.petdoc.model.Pet;
import com.petdoc.model.Tutor;
import com.petdoc.model.Vacina;
import com.petdoc.repository.VacinaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.thymeleaf.context.Context;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for LembreteService
 * Tests that EmailService is called the correct number of times based on vaccines found
 */
@ExtendWith(MockitoExtension.class)
class LembreteServiceTest {

    @Mock
    private VacinaRepository vacinaRepository;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private LembreteService lembreteService;

    private Tutor tutor;
    private Pet pet;
    private Vacina vacina1;
    private Vacina vacina2;

    @BeforeEach
    void setUp() {
        tutor = new Tutor();
        tutor.setId(1L);
        tutor.setNome("João Silva");
        tutor.setEmail("joao@example.com");

        pet = new Pet();
        pet.setId(1L);
        pet.setNome("Rex");
        pet.setTutor(tutor);

        vacina1 = new Vacina();
        vacina1.setId(1L);
        vacina1.setPet(pet);
        vacina1.setNomeCustomizado("V10");
        vacina1.setDataReforco(LocalDate.now());
        vacina1.setDataAplicacao(LocalDate.now().minusMonths(1));

        vacina2 = new Vacina();
        vacina2.setId(2L);
        vacina2.setPet(pet);
        vacina2.setNomeCustomizado("Antirrábica");
        vacina2.setDataReforco(LocalDate.now().plusDays(15));
        vacina2.setDataAplicacao(LocalDate.now().minusMonths(1));
    }

    @Test
    void testExecutarVerificacao_ComVacinasEncontradas() {
        // Arrange
        LocalDate dataAlvo = LocalDate.now().plusDays(15);
        List<Vacina> vacinas = Arrays.asList(vacina1, vacina2);
        
        when(vacinaRepository.findByDataReforcoComPetETutor(dataAlvo)).thenReturn(vacinas);
        doNothing().when(emailService).enviarEmailHtml(anyString(), anyString(), anyString(), any(Context.class));

        // Act
        lembreteService.executarVerificacao(15);

        // Assert
        verify(vacinaRepository, times(1)).findByDataReforcoComPetETutor(dataAlvo);
        // Deve enviar 2 emails, um para cada vacina encontrada
        verify(emailService, times(2)).enviarEmailHtml(
            eq("joao@example.com"),
            anyString(),
            eq("lembrete-vacina.html"),
            any(Context.class)
        );
    }

    @Test
    void testExecutarVerificacao_SemVacinasEncontradas() {
        // Arrange
        LocalDate dataAlvo = LocalDate.now().plusDays(7);
        
        when(vacinaRepository.findByDataReforcoComPetETutor(dataAlvo)).thenReturn(Collections.emptyList());

        // Act
        lembreteService.executarVerificacao(7);

        // Assert
        verify(vacinaRepository, times(1)).findByDataReforcoComPetETutor(dataAlvo);
        // Não deve enviar nenhum email
        verify(emailService, never()).enviarEmailHtml(anyString(), anyString(), anyString(), any(Context.class));
    }

    @Test
    void testExecutarVerificacao_ComUmaVacina() {
        // Arrange
        LocalDate dataAlvo = LocalDate.now().plusDays(1);
        
        when(vacinaRepository.findByDataReforcoComPetETutor(dataAlvo)).thenReturn(Arrays.asList(vacina1));
        doNothing().when(emailService).enviarEmailHtml(anyString(), anyString(), anyString(), any(Context.class));

        // Act
        lembreteService.executarVerificacao(1);

        // Assert
        verify(vacinaRepository, times(1)).findByDataReforcoComPetETutor(dataAlvo);
        // Deve enviar exatamente 1 email
        verify(emailService, times(1)).enviarEmailHtml(
            eq("joao@example.com"),
            anyString(),
            eq("lembrete-vacina.html"),
            any(Context.class)
        );
    }

    @Test
    void testExecutarVerificacao_ParaHoje() {
        // Arrange
        LocalDate hoje = LocalDate.now();
        
        when(vacinaRepository.findByDataReforcoComPetETutor(hoje)).thenReturn(Arrays.asList(vacina1));
        doNothing().when(emailService).enviarEmailHtml(anyString(), anyString(), anyString(), any(Context.class));

        // Act
        lembreteService.executarVerificacao(0);

        // Assert
        verify(vacinaRepository, times(1)).findByDataReforcoComPetETutor(hoje);
        // Deve enviar 1 email para o lembrete de hoje
        verify(emailService, times(1)).enviarEmailHtml(
            eq("joao@example.com"),
            anyString(),
            eq("lembrete-vacina.html"),
            any(Context.class)
        );
    }

    @Test
    void testExecutarVerificacao_MultiplosPets() {
        // Arrange
        Pet pet2 = new Pet();
        pet2.setId(2L);
        pet2.setNome("Totó");
        pet2.setTutor(tutor);

        Vacina vacina3 = new Vacina();
        vacina3.setId(3L);
        vacina3.setPet(pet2);
        vacina3.setNomeCustomizado("Giárdia");
        vacina3.setDataReforco(LocalDate.now().plusDays(7));

        LocalDate dataAlvo = LocalDate.now().plusDays(7);
        List<Vacina> vacinas = Arrays.asList(vacina1, vacina2, vacina3);
        
        when(vacinaRepository.findByDataReforcoComPetETutor(dataAlvo)).thenReturn(vacinas);
        doNothing().when(emailService).enviarEmailHtml(anyString(), anyString(), anyString(), any(Context.class));

        // Act
        lembreteService.executarVerificacao(7);

        // Assert
        verify(vacinaRepository, times(1)).findByDataReforcoComPetETutor(dataAlvo);
        // Deve enviar 3 emails, um para cada vacina (mesmo que seja o mesmo tutor)
        verify(emailService, times(3)).enviarEmailHtml(
            eq("joao@example.com"),
            anyString(),
            eq("lembrete-vacina.html"),
            any(Context.class)
        );
    }
}
