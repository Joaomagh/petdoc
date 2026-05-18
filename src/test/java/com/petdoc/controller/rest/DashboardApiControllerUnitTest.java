package com.petdoc.controller.rest;

import com.petdoc.dto.api.dashboard.DashboardDTO;
import com.petdoc.dto.api.dashboard.PetDTO;
import com.petdoc.model.Pet;
import com.petdoc.model.Tutor;
import com.petdoc.model.Vacina;
import com.petdoc.service.PetService;
import com.petdoc.service.TutorService;
import com.petdoc.service.VacinaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DashboardApiControllerUnitTest {

    @Mock
    private PetService petService;

    @Mock
    private TutorService tutorService;

    @Mock
    private VacinaService vacinaService;

    @Mock
    private Authentication authentication;

    private DashboardApiController dashboardApiController;

    @BeforeEach
    void setUp() {
        dashboardApiController = new DashboardApiController(petService, tutorService, vacinaService);
    }

    @Test
    void getDashboard_deveRetornarKpisDeServicos() {
        Tutor tutor = new Tutor();
        tutor.setId(5L);
        tutor.setNome("Joao");
        tutor.setEmail("joao@example.com");

        when(authentication.getName()).thenReturn("joao@example.com");
        when(tutorService.buscarTutorPorEmail("joao@example.com")).thenReturn(tutor);
        when(petService.contarPetsPorTutor(5L)).thenReturn(2L);
        when(vacinaService.contarTotalVacinasPorTutor(5L)).thenReturn(6L);
        when(vacinaService.contarVacinasVencidas(5L)).thenReturn(1L);
        when(vacinaService.contarLembretesAtivos(5L)).thenReturn(3L);
        when(petService.listarPetsDoTutor(null)).thenReturn(List.of());

        ResponseEntity<DashboardDTO> response = dashboardApiController.getDashboard(null, null, authentication);

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        DashboardDTO.KPIsDTO kpis = response.getBody().kpis();
        assertEquals(2, kpis.totalPets());
        assertEquals(6, kpis.vacinasDadas());
        assertEquals(1, kpis.vacinasVencidas());
        assertEquals(3, kpis.visitasMarcadas());
    }

    @Test
    void getDashboard_deveCalcularKpisPorPetSemContarReforcosFuturosComoVencidos() {
        Tutor tutor = new Tutor();
        tutor.setId(6L);
        tutor.setNome("Maria");
        tutor.setEmail("maria@example.com");

        Pet pet = new Pet();
        pet.setId(100L);
        pet.setNome("Rex");
        pet.setEspecie("Cachorro");

        LocalDate hoje = LocalDate.now();

        Vacina vencida = new Vacina();
        vencida.setDataAplicacao(hoje.minusMonths(6));
        vencida.setDataReforco(hoje.minusDays(2));

        Vacina proxima = new Vacina();
        proxima.setDataAplicacao(hoje.minusMonths(3));
        proxima.setDataReforco(hoje.plusDays(10));

        Vacina futura = new Vacina();
        futura.setDataAplicacao(hoje.minusMonths(1));
        futura.setDataReforco(hoje.plusDays(60));

        when(authentication.getName()).thenReturn("maria@example.com");
        when(tutorService.buscarTutorPorEmail("maria@example.com")).thenReturn(tutor);
        when(petService.contarPetsPorTutor(6L)).thenReturn(1L);
        when(vacinaService.contarTotalVacinasPorTutor(6L)).thenReturn(3L);
        when(vacinaService.contarVacinasVencidas(6L)).thenReturn(1L);
        when(vacinaService.contarLembretesAtivos(6L)).thenReturn(2L);
        when(petService.listarPetsDoTutor(null)).thenReturn(List.of(pet));
        when(vacinaService.listarVacinasPorPet(100L)).thenReturn(List.of(vencida, proxima, futura));

        ResponseEntity<DashboardDTO> response = dashboardApiController.getDashboard(null, null, authentication);

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        PetDTO petDTO = response.getBody().pets().get(0);
        assertEquals(3, petDTO.totalVacinas());
        assertEquals(1, petDTO.vacinasVencidas());
        assertEquals(1, petDTO.vacinasProximas());
    }

    @Test
    void getDashboard_deveContarVacinasProximasAteVinteENoveDias() {
        Tutor tutor = new Tutor();
        tutor.setId(7L);
        tutor.setNome("Carlos");
        tutor.setEmail("carlos@example.com");

        Pet pet = new Pet();
        pet.setId(200L);
        pet.setNome("Luna");
        pet.setEspecie("Gato");

        LocalDate hoje = LocalDate.now();

        Vacina reforcoHoje = new Vacina();
        reforcoHoje.setDataAplicacao(hoje.minusMonths(2));
        reforcoHoje.setDataReforco(hoje);

        Vacina reforcoEmVinteENoveDias = new Vacina();
        reforcoEmVinteENoveDias.setDataAplicacao(hoje.minusMonths(1));
        reforcoEmVinteENoveDias.setDataReforco(hoje.plusDays(29));

        Vacina reforcoEmTrintaDias = new Vacina();
        reforcoEmTrintaDias.setDataAplicacao(hoje.minusMonths(1));
        reforcoEmTrintaDias.setDataReforco(hoje.plusDays(30));

        when(authentication.getName()).thenReturn("carlos@example.com");
        when(tutorService.buscarTutorPorEmail("carlos@example.com")).thenReturn(tutor);
        when(petService.contarPetsPorTutor(7L)).thenReturn(1L);
        when(vacinaService.contarTotalVacinasPorTutor(7L)).thenReturn(3L);
        when(vacinaService.contarVacinasVencidas(7L)).thenReturn(0L);
        when(vacinaService.contarLembretesAtivos(7L)).thenReturn(3L);
        when(petService.listarPetsDoTutor(null)).thenReturn(List.of(pet));
        when(vacinaService.listarVacinasPorPet(200L)).thenReturn(List.of(reforcoHoje, reforcoEmVinteENoveDias, reforcoEmTrintaDias));

        ResponseEntity<DashboardDTO> response = dashboardApiController.getDashboard(null, null, authentication);

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        PetDTO petDTO = response.getBody().pets().get(0);
        assertEquals(3, petDTO.totalVacinas());
        assertEquals(0, petDTO.vacinasVencidas());
        assertEquals(2, petDTO.vacinasProximas());
    }
}
