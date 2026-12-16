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

import com.petdoc.dto.api.dashboard.PetCadastroRequestDTO;
import com.petdoc.dto.api.dashboard.PetResponseDTO;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import org.springframework.http.HttpStatus;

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
        when(vacinaService.calcularResumoVacinalPorTutor(5L))
                .thenReturn(new VacinaService.ResumoVacinal(6, 1, 3));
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

        List<Vacina> vacinas = List.of(vencida, proxima, futura);

        when(authentication.getName()).thenReturn("maria@example.com");
        when(tutorService.buscarTutorPorEmail("maria@example.com")).thenReturn(tutor);
        when(petService.contarPetsPorTutor(6L)).thenReturn(1L);
        when(vacinaService.calcularResumoVacinalPorTutor(6L))
                .thenReturn(new VacinaService.ResumoVacinal(3, 1, 1));
        when(petService.listarPetsDoTutor(null)).thenReturn(List.of(pet));
        when(vacinaService.listarVacinasPorPet(100L)).thenReturn(vacinas);
        when(vacinaService.calcularResumoVacinal(vacinas))
                .thenReturn(new VacinaService.ResumoVacinal(3, 1, 1));

        ResponseEntity<DashboardDTO> response = dashboardApiController.getDashboard(null, null, authentication);

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        PetDTO petDTO = response.getBody().pets().get(0);
        assertEquals(3, petDTO.totalVacinas());
        assertEquals(1, petDTO.vacinasVencidas());
        assertEquals(1, petDTO.vacinasProximas());
    }

    @Test
    void getDashboard_deveContarSomenteVacinasComReforcoAgendado() {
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

        List<Vacina> vacinas = List.of(reforcoHoje, reforcoEmVinteENoveDias, reforcoEmTrintaDias);

        when(authentication.getName()).thenReturn("carlos@example.com");
        when(tutorService.buscarTutorPorEmail("carlos@example.com")).thenReturn(tutor);
        when(petService.contarPetsPorTutor(7L)).thenReturn(1L);
        when(vacinaService.calcularResumoVacinalPorTutor(7L))
            .thenReturn(new VacinaService.ResumoVacinal(3, 0, 0));
        when(petService.listarPetsDoTutor(null)).thenReturn(List.of(pet));
        when(vacinaService.listarVacinasPorPet(200L)).thenReturn(vacinas);
        when(vacinaService.calcularResumoVacinal(vacinas))
            .thenReturn(new VacinaService.ResumoVacinal(3, 0, 0));

        ResponseEntity<DashboardDTO> response = dashboardApiController.getDashboard(null, null, authentication);

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        PetDTO petDTO = response.getBody().pets().get(0);
        assertEquals(3, petDTO.totalVacinas());
        assertEquals(0, petDTO.vacinasVencidas());
        assertEquals(0, petDTO.vacinasProximas());
    }

    @Test
    void getDashboard_deveLidarComBuscaEPetsVazios() {
        Tutor tutor = new Tutor();
        tutor.setId(8L);
        tutor.setNome("Ana");

        when(authentication.getName()).thenReturn("ana@example.com");
        when(tutorService.buscarTutorPorEmail("ana@example.com")).thenReturn(tutor);
        Pet pet = new Pet();
        pet.setId(3L);
        pet.setNome("Bidu");
        pet.setRaca("Poodle");

        when(petService.contarPetsPorTutor(8L)).thenReturn(1L);
        when(vacinaService.calcularResumoVacinalPorTutor(8L))
                .thenReturn(new VacinaService.ResumoVacinal(0, 0, 0));
        when(petService.listarPetsDoTutor("Cachorro")).thenReturn(List.of(pet));
        when(vacinaService.listarVacinasPorPet(3L)).thenReturn(List.of());
        when(vacinaService.calcularResumoVacinal(List.of()))
                .thenReturn(new VacinaService.ResumoVacinal(0, 0, 0));

        ResponseEntity<DashboardDTO> response = dashboardApiController.getDashboard("Cachorro", " Bidu ", authentication);
        
        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().pets().size());
    }

    @Test
    void getDashboard_deveFiltrarBuscaPorRaca() {
        Tutor tutor = new Tutor();
        tutor.setId(9L);
        tutor.setNome("Bianca");

        Pet pet = new Pet();
        pet.setId(4L);
        pet.setNome("Luna");
        pet.setRaca("Siamês");

        when(authentication.getName()).thenReturn("bianca@example.com");
        when(tutorService.buscarTutorPorEmail("bianca@example.com")).thenReturn(tutor);
        when(petService.contarPetsPorTutor(9L)).thenReturn(1L);
        when(vacinaService.calcularResumoVacinalPorTutor(9L))
                .thenReturn(new VacinaService.ResumoVacinal(0, 0, 0));
        when(petService.listarPetsDoTutor(null)).thenReturn(List.of(pet));
        when(vacinaService.listarVacinasPorPet(4L)).thenReturn(List.of());
        when(vacinaService.calcularResumoVacinal(List.of()))
                .thenReturn(new VacinaService.ResumoVacinal(0, 0, 0));

        ResponseEntity<DashboardDTO> response = dashboardApiController.getDashboard(null, " siamês ", authentication);

        assertEquals(200, response.getStatusCode().value());
        assertNotNull(response.getBody());
        assertEquals(1, response.getBody().pets().size());
        assertEquals("Luna", response.getBody().pets().get(0).nome());
    }

    @Test
    void getDashboard_deveRetornarInternalServerError() {
        when(authentication.getName()).thenThrow(new RuntimeException("DB error"));
        ResponseEntity<DashboardDTO> response = dashboardApiController.getDashboard(null, null, authentication);
        assertEquals(500, response.getStatusCode().value());
    }

    @Test
    void criarPet_sucesso() {
        Tutor tutor = new Tutor();
        tutor.setId(1L);
        
        Pet petSalvo = new Pet();
        petSalvo.setId(10L);
        petSalvo.setNome("Nina");

        when(authentication.getName()).thenReturn("teste@test.com");
        when(tutorService.buscarTutorPorEmail("teste@test.com")).thenReturn(tutor);
        when(petService.salvarPet(any(Pet.class))).thenReturn(petSalvo);

        PetCadastroRequestDTO dto = new PetCadastroRequestDTO("Nina", "Gato", "Persa", null);
        ResponseEntity<PetResponseDTO> response = dashboardApiController.criarPet(dto, authentication);

        assertEquals(HttpStatus.CREATED.value(), response.getStatusCode().value());
        assertTrue(response.getBody().sucesso());
    }

    @Test
    void criarPet_erroException() {
        when(authentication.getName()).thenThrow(new RuntimeException("Error"));
        PetCadastroRequestDTO dto = new PetCadastroRequestDTO("Nina", "Gato", "Persa", null);
        
        ResponseEntity<PetResponseDTO> response = dashboardApiController.criarPet(dto, authentication);
        assertEquals(HttpStatus.BAD_REQUEST.value(), response.getStatusCode().value());
        assertFalse(response.getBody().sucesso());
    }

    @Test
    void atualizarPet_sucesso() {
        Pet petExistente = new Pet();
        petExistente.setId(10L);
        
        when(petService.buscarPetPorId(10L)).thenReturn(petExistente);
        when(petService.salvarPet(any(Pet.class))).thenReturn(petExistente);

        PetCadastroRequestDTO dto = new PetCadastroRequestDTO("Bidu2", "Cachorro", "Poodle", null);
        ResponseEntity<PetResponseDTO> response = dashboardApiController.atualizarPet(10L, dto, authentication);
        
        assertEquals(HttpStatus.OK.value(), response.getStatusCode().value());
        assertTrue(response.getBody().sucesso());
    }

    @Test
    void atualizarPet_acessoNegado() {
        when(petService.buscarPetPorId(10L)).thenThrow(new org.springframework.security.access.AccessDeniedException(""));
        
        ResponseEntity<PetResponseDTO> response = dashboardApiController.atualizarPet(10L, new PetCadastroRequestDTO("Bidu2", "Cachorro", "Poodle", null), authentication);
        assertEquals(HttpStatus.FORBIDDEN.value(), response.getStatusCode().value());
    }

    @Test
    void atualizarPet_naoEncontrado() {
        when(petService.buscarPetPorId(10L)).thenThrow(new RuntimeException("Not found"));
        
        ResponseEntity<PetResponseDTO> response = dashboardApiController.atualizarPet(10L, new PetCadastroRequestDTO("Bidu2", "Cachorro", "Poodle", null), authentication);
        assertEquals(HttpStatus.NOT_FOUND.value(), response.getStatusCode().value());
    }

    @Test
    void excluirPet_sucesso() {
        ResponseEntity<PetResponseDTO> response = dashboardApiController.excluirPet(1L, authentication);
        assertEquals(HttpStatus.OK.value(), response.getStatusCode().value());
    }

    @Test
    void excluirPet_acessoNegado() {
        doThrow(new org.springframework.security.access.AccessDeniedException("")).when(petService).excluirPet(1L);
        
        ResponseEntity<PetResponseDTO> response = dashboardApiController.excluirPet(1L, authentication);
        assertEquals(HttpStatus.FORBIDDEN.value(), response.getStatusCode().value());
    }

    @Test
    void excluirPet_naoEncontrado() {
        doThrow(new RuntimeException("Not found")).when(petService).excluirPet(1L);
        
        ResponseEntity<PetResponseDTO> response = dashboardApiController.excluirPet(1L, authentication);
        assertEquals(HttpStatus.NOT_FOUND.value(), response.getStatusCode().value());
    }
}
