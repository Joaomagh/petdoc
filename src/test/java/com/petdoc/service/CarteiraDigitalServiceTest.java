package com.petdoc.service;

import com.petdoc.dto.api.pet.CarteiraDigitalDTO;
import com.petdoc.dto.api.pet.VacinaCarteiraDTO;
import com.petdoc.model.Pet;
import com.petdoc.model.Tutor;
import com.petdoc.model.Vacina;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

/**
 * Unit tests for CarteiraDigitalService
 */
@ExtendWith(MockitoExtension.class)
class CarteiraDigitalServiceTest {

    @Mock
    private TemplateEngine templateEngine;

    @InjectMocks
    private CarteiraDigitalService carteiraDigitalService;

    private Pet pet;
    private Tutor tutor;
    private Vacina vacinaEmDia;
    private Vacina vacinaVencida;
    private Vacina vacinaProxima;

    @BeforeEach
    void setUp() {
        tutor = new Tutor();
        tutor.setId(1L);
        tutor.setNome("João Silva");
        tutor.setEmail("joao@example.com");

        pet = new Pet();
        pet.setId(1L);
        pet.setNome("Rex");
        pet.setEspecie("Cachorro");
        pet.setRaca("Labrador");
        pet.setDataNascimento(LocalDate.of(2020, 1, 15));
        pet.setTutor(tutor);

        // Vacina em dia (reforço no futuro, mais de 30 dias)
        vacinaEmDia = new Vacina();
        vacinaEmDia.setId(1L);
        vacinaEmDia.setNomeCustomizado("Vacina Antirrábica");
        vacinaEmDia.setDataAplicacao(LocalDate.now().minusMonths(6));
        vacinaEmDia.setDataReforco(LocalDate.now().plusMonths(6));
        vacinaEmDia.setLote("L123");
        vacinaEmDia.setPet(pet);

        // Vacina vencida (reforço no passado)
        vacinaVencida = new Vacina();
        vacinaVencida.setId(2L);
        vacinaVencida.setNomeCustomizado("V10");
        vacinaVencida.setDataAplicacao(LocalDate.now().minusYears(1).minusMonths(1));
        vacinaVencida.setDataReforco(LocalDate.now().minusDays(10));
        vacinaVencida.setLote("L456");
        vacinaVencida.setPet(pet);

        // Vacina próxima (reforço dentro de 30 dias)
        vacinaProxima = new Vacina();
        vacinaProxima.setId(3L);
        vacinaProxima.setNomeCustomizado("Vacina contra Gripe");
        vacinaProxima.setDataAplicacao(LocalDate.now().minusMonths(11));
        vacinaProxima.setDataReforco(LocalDate.now().plusDays(15));
        vacinaProxima.setLote("L789");
        vacinaProxima.setPet(pet);
    }

    @Test
    void deveCalcularStatusVacinaEmDiaCorretamente() {
        // Vacina com reforço mais de 30 dias no futuro
        LocalDate dataReforcoFuturo = LocalDate.now().plusMonths(3);
        String status = VacinaCarteiraDTO.calcularStatus(dataReforcoFuturo, false);
        assertEquals("EM_DIA", status);
    }

    @Test
    void deveCalcularStatusVacinaVencidaCorretamente() {
        // Vacina com reforço no passado
        LocalDate dataReforcoPassado = LocalDate.now().minusDays(1);
        String status = VacinaCarteiraDTO.calcularStatus(dataReforcoPassado, false);
        assertEquals("VENCIDA", status);
    }

    @Test
    void deveCalcularStatusVacinaProximaCorretamente() {
        // Vacina com reforço dentro de 30 dias
        LocalDate dataReforcoProximo = LocalDate.now().plusDays(15);
        String status = VacinaCarteiraDTO.calcularStatus(dataReforcoProximo, false);
        assertEquals("PROXIMA", status);
    }

    @Test
    void deveCalcularStatusVacinaSemReforcoComoEmDia() {
        // Vacina sem data de reforço
        String status = VacinaCarteiraDTO.calcularStatus(null, false);
        assertEquals("EM_DIA", status);
    }

    @Test
    void deveCalcularStatusVacinaReforcoHojeComoProxima() {
        // Vacina com reforço hoje
        LocalDate hoje = LocalDate.now();
        String status = VacinaCarteiraDTO.calcularStatus(hoje, false);
        assertEquals("PROXIMA", status);
    }

    @Test
    void deveCalcularStatusVacinaReforcoEm30DiasComoProxima() {
        // Vacina com reforço exatamente em 30 dias
        LocalDate trintaDias = LocalDate.now().plusDays(30);
        String status = VacinaCarteiraDTO.calcularStatus(trintaDias, false);
        assertEquals("PROXIMA", status);
    }

    @Test
    void deveCalcularStatusVacinaReforcoEm31DiasComoEmDia() {
        // Vacina com reforço em 31 dias (fora da janela de 30 dias)
        LocalDate trintaUmDias = LocalDate.now().plusDays(31);
        String status = VacinaCarteiraDTO.calcularStatus(trintaUmDias, false);
        assertEquals("EM_DIA", status);
    }

    @Test
    void deveCalcularStatusVacinaReforcoConcluida() {
        LocalDate dataReforcoPassado = LocalDate.now().minusDays(1);
        String status = VacinaCarteiraDTO.calcularStatus(dataReforcoPassado, true);
        assertEquals("CONCLUIDA", status);
    }

    @Test
    void deveGerarPDFComVacinasComSucesso() {
        // Arrange
        List<Vacina> vacinas = Arrays.asList(vacinaEmDia, vacinaVencida, vacinaProxima);
        String htmlMock = "<html><body>PDF Content</body></html>";
        when(templateEngine.process(eq("carteira/carteira-digital"), any(Context.class))).thenReturn(htmlMock);

        // Act
        byte[] pdf = carteiraDigitalService.gerarCarteiraPDF(pet, vacinas, tutor.getNome());

        // Assert
        assertNotNull(pdf);
        assertTrue(pdf.length > 0);
        verify(templateEngine, times(1)).process(eq("carteira/carteira-digital"), any(Context.class));
    }

    @Test
    void devePrepararContextoComDadosDaCarteiraELogo() {
        when(templateEngine.process(eq("carteira/carteira-digital"), any(Context.class)))
                .thenReturn("<html><body>PDF Content</body></html>");

        carteiraDigitalService.gerarCarteiraPDF(pet, List.of(vacinaEmDia), tutor.getNome());

        ArgumentCaptor<Context> contextoCaptor = ArgumentCaptor.forClass(Context.class);
        verify(templateEngine).process(eq("carteira/carteira-digital"), contextoCaptor.capture());

        Context contexto = contextoCaptor.getValue();
        CarteiraDigitalDTO carteira = (CarteiraDigitalDTO) contexto.getVariable("carteira");

        assertEquals(pet.getNome(), carteira.nomePet());
        assertEquals(tutor.getNome(), carteira.nomeTutor());
        assertTrue(((String) contexto.getVariable("logoPetDoc")).startsWith("data:image/png;base64,"));
    }

    @Test
    void deveGerarPDFSemVacinasComSucesso() {
        // Arrange
        List<Vacina> vacinas = Collections.emptyList();
        String htmlMock = "<html><body>PDF sem vacinas</body></html>";
        when(templateEngine.process(eq("carteira/carteira-digital"), any(Context.class))).thenReturn(htmlMock);

        // Act
        byte[] pdf = carteiraDigitalService.gerarCarteiraPDF(pet, vacinas, tutor.getNome());

        // Assert
        assertNotNull(pdf);
        assertTrue(pdf.length > 0);
        verify(templateEngine, times(1)).process(eq("carteira/carteira-digital"), any(Context.class));
    }

    @Test
    void deveConverterVacinaParaDTO() {
        // Act
        VacinaCarteiraDTO dto = VacinaCarteiraDTO.fromVacina(vacinaEmDia, Collections.emptyList());

        // Assert
        assertEquals("Vacina Antirrábica", dto.nomeVacina());
        assertEquals("L123", dto.lote());
        assertNotNull(dto.dataAplicacao());
        assertNotNull(dto.dataReforco());
        assertEquals("EM_DIA", dto.status());
    }

    @Test
    void deveConverterVacinaSemLoteParaDTO() {
        // Arrange
        Vacina vacinaSemLote = new Vacina();
        vacinaSemLote.setNomeCustomizado("Teste");
        vacinaSemLote.setDataAplicacao(LocalDate.now());
        vacinaSemLote.setLote(null);
        vacinaSemLote.setPet(pet);

        // Act
        VacinaCarteiraDTO dto = VacinaCarteiraDTO.fromVacina(vacinaSemLote, Collections.emptyList());

        // Assert
        assertEquals("Não informado", dto.lote());
    }

    @Test
    void deveConverterVacinaSemReforcoParaDTO() {
        // Arrange
        Vacina vacinaSemReforco = new Vacina();
        vacinaSemReforco.setNomeCustomizado("Teste");
        vacinaSemReforco.setDataAplicacao(LocalDate.now());
        vacinaSemReforco.setDataReforco(null);
        vacinaSemReforco.setPet(pet);

        // Act
        VacinaCarteiraDTO dto = VacinaCarteiraDTO.fromVacina(vacinaSemReforco, Collections.emptyList());

        // Assert
        assertEquals("Não agendado", dto.dataReforco());
        assertEquals("EM_DIA", dto.status());
    }
}
