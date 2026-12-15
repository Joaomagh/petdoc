package com.petdoc.controller.rest;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.petdoc.dto.api.pet.VacinaGrupoDTO;
import com.petdoc.dto.api.pet.VacinaInfoDTO;
import com.petdoc.dto.api.pet.VacinaCadastroRequestDTO;
import com.petdoc.model.Pet;
import com.petdoc.model.Tutor;
import com.petdoc.model.Vacina;
import com.petdoc.model.VacinaModelo;
import com.petdoc.security.UsuarioLogadoService;
import com.petdoc.service.CarteiraDigitalService;
import com.petdoc.service.PetService;
import com.petdoc.service.VacinaModeloService;
import com.petdoc.service.VacinaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PetApiControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private PetService petService;

    @MockBean
    private VacinaService vacinaService;

    @MockBean
    private VacinaModeloService vacinaModeloService;

    @MockBean
    private UsuarioLogadoService usuarioLogadoService;

    @MockBean
    private CarteiraDigitalService carteiraDigitalService;

    @Test
    @WithMockUser
    void testGetPetById_Success() throws Exception {
        Tutor tutor = new Tutor();
        tutor.setNome("Jo\u00E3o Silva");

        Pet pet = new Pet();
        pet.setId(1L);
        pet.setNome("Rex");
        pet.setEspecie("Cachorro");

        Vacina vacina = new Vacina();
        vacina.setId(10L);
        vacina.setNomeCustomizado("V10");
        vacina.setDataAplicacao(LocalDate.now().minusDays(30));
        vacina.setDataReforco(LocalDate.now().plusDays(10));

        List<Vacina> vacinas = new ArrayList<>();
        vacinas.add(vacina);

        VacinaInfoDTO vacinaInfo = new VacinaInfoDTO(
                10L,
                "V10",
                vacina.getDataAplicacao(),
                vacina.getDataReforco(),
                null,
                null,
                null,
                "V10",
                "PENDENTE",
                false
        );
        VacinaGrupoDTO grupo = new VacinaGrupoDTO(
                "nome-v10",
                "V10",
                1,
                "REFORCO_AGENDADO",
                vacinaInfo,
                List.of(vacinaInfo)
        );

        when(petService.buscarPetPorId(1L)).thenReturn(pet);
        when(vacinaService.listarVacinasPorPet(1L)).thenReturn(vacinas);
        when(vacinaService.montarVacinasInfo(vacinas)).thenReturn(List.of(vacinaInfo));
        when(vacinaService.montarGruposHistorico(List.of(vacinaInfo))).thenReturn(List.of(grupo));
        when(usuarioLogadoService.getTutorAutenticado()).thenReturn(tutor);

        mockMvc.perform(get("/api/pets/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pet.nome").value("Rex"))
                .andExpect(jsonPath("$.pet.especie").value("Cachorro"))
                .andExpect(jsonPath("$.vacinas[0].nomeVacina").value("V10"))
                .andExpect(jsonPath("$.vacinaGroups[0].nomeVacina").value("V10"))
                .andExpect(jsonPath("$.vacinaGroups[0].statusGrupo").value("REFORCO_AGENDADO"))
                .andExpect(jsonPath("$.vacinas[0].statusReforco").value("PENDENTE"))
                .andExpect(jsonPath("$.vacinas[0].dataConclusaoReforco").doesNotExist())
                .andExpect(jsonPath("$.vacinas[0].podeConcluirReforco").value(false));
    }

    @Test
    @WithMockUser
    void testGetPetById_DeveRetornarDoseQueConcluiuReforco() throws Exception {
        Tutor tutor = new Tutor();
        tutor.setNome("Jo\u00E3o Silva");

        Pet pet = new Pet();
        pet.setId(1L);
        pet.setNome("Rex");
        pet.setEspecie("Cachorro");

        Vacina vacina = new Vacina();
        vacina.setId(10L);
        vacina.setNomeCustomizado("V10");
        vacina.setDataAplicacao(LocalDate.now().minusMonths(4));
        vacina.setDataReforco(LocalDate.now().minusMonths(1));

        Vacina doseQueConcluiu = new Vacina();
        doseQueConcluiu.setId(11L);
        doseQueConcluiu.setNomeCustomizado("V10");
        doseQueConcluiu.setDataAplicacao(LocalDate.now().minusDays(10));

        List<Vacina> vacinas = new ArrayList<>();
        vacinas.add(doseQueConcluiu);
        vacinas.add(vacina);

        VacinaInfoDTO doseConcluidaInfo = new VacinaInfoDTO(
                10L,
                "V10",
                vacina.getDataAplicacao(),
                vacina.getDataReforco(),
                doseQueConcluiu.getDataAplicacao(),
                null,
                null,
                "V10",
                "CONCLUIDO",
                false
        );
        VacinaInfoDTO novaDoseInfo = new VacinaInfoDTO(
                11L,
                "V10",
                doseQueConcluiu.getDataAplicacao(),
                null,
                null,
                null,
                null,
                "V10",
                "SEM_REFORCO",
                false
        );
        VacinaGrupoDTO grupo = new VacinaGrupoDTO(
                "nome-v10",
                "V10",
                2,
                "HISTORICO_EM_DIA",
                null,
                List.of(novaDoseInfo, doseConcluidaInfo)
        );

        when(petService.buscarPetPorId(1L)).thenReturn(pet);
        when(vacinaService.listarVacinasPorPet(1L)).thenReturn(vacinas);
        when(vacinaService.montarVacinasInfo(vacinas)).thenReturn(List.of(novaDoseInfo, doseConcluidaInfo));
        when(vacinaService.montarGruposHistorico(List.of(novaDoseInfo, doseConcluidaInfo))).thenReturn(List.of(grupo));
        when(usuarioLogadoService.getTutorAutenticado()).thenReturn(tutor);

        mockMvc.perform(get("/api/pets/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.vacinas[1].nomeVacina").value("V10"))
                .andExpect(jsonPath("$.vacinas[1].statusReforco").value("CONCLUIDO"))
                .andExpect(jsonPath("$.vacinas[1].podeConcluirReforco").value(false))
                .andExpect(jsonPath("$.vacinas[1].dataConclusaoReforco").value(doseQueConcluiu.getDataAplicacao().toString()))
                .andExpect(jsonPath("$.vacinaGroups[0].statusGrupo").value("HISTORICO_EM_DIA"));
    }

    @Test
    @WithMockUser
    void testGetPetById_NotFound() throws Exception {
        when(petService.buscarPetPorId(999L)).thenThrow(new RuntimeException("Pet n\u00E3o encontrado"));

        mockMvc.perform(get("/api/pets/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void testListarVacinasModelo_Success() throws Exception {
        Pet pet = new Pet();
        pet.setEspecie("Cachorro");

        List<VacinaModelo> modelos = new ArrayList<>();
        VacinaModelo modelo = new VacinaModelo();
        modelo.setId(1L);
        modelo.setNome("V10");
        modelo.setEspecie("Cachorro");
        modelos.add(modelo);

        when(petService.buscarPetPorId(1L)).thenReturn(pet);
        when(vacinaModeloService.listarPorEspecie("Cachorro")).thenReturn(modelos);

        mockMvc.perform(get("/api/pets/1/vacinas-modelo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nome").value("V10"));
    }

    @Test
    @WithMockUser
    void testCriarVacina_Success() throws Exception {
        Pet pet = new Pet();
        pet.setId(1L);

        Vacina vacina = new Vacina();
        vacina.setId(1L);
        vacina.setDataAplicacao(LocalDate.now());

        VacinaCadastroRequestDTO dto = new VacinaCadastroRequestDTO(
                1L, null, LocalDate.now(), null, "LOTE123"
        );

        when(petService.buscarPetPorId(1L)).thenReturn(pet);
        when(vacinaService.criarVacina(any(), any(), any(), any(), any(), any()))
                .thenReturn(vacina);

        mockMvc.perform(post("/api/pets/1/vacinas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sucesso").value(true));
    }

    @Test
    @WithMockUser
    void testCriarVacina_ComDataAplicacaoFutura_DeveRetornarBadRequest() throws Exception {
        VacinaCadastroRequestDTO dto = new VacinaCadastroRequestDTO(
                1L, null, LocalDate.now().plusDays(1), null, "LOTE123"
        );

        mockMvc.perform(post("/api/pets/1/vacinas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void testGetVacina_Success() throws Exception {
        Vacina vacina = new Vacina();
        vacina.setId(1L);
        vacina.setDataAplicacao(LocalDate.now());

        when(vacinaService.buscarVacinaPorId(1L)).thenReturn(vacina);

        mockMvc.perform(get("/api/pets/1/vacinas/1"))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void testGetVacina_NotFound() throws Exception {
        when(vacinaService.buscarVacinaPorId(999L))
                .thenThrow(new RuntimeException("Vacina n\u00E3o encontrada"));

        mockMvc.perform(get("/api/pets/1/vacinas/999"))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser
    void testAtualizarVacina_Success() throws Exception {
        Vacina vacina = new Vacina();
        vacina.setId(1L);
        vacina.setDataAplicacao(LocalDate.now());

        VacinaCadastroRequestDTO dto = new VacinaCadastroRequestDTO(
                1L, null, LocalDate.now(), null, "LOTE456"
        );

        when(vacinaService.atualizarVacina(eq(1L), any(), any(), any(), any(), any()))
                .thenReturn(vacina);

        mockMvc.perform(put("/api/pets/1/vacinas/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sucesso").value(true));
    }

    @Test
    @WithMockUser
    void testAtualizarVacina_ComDataAplicacaoFutura_DeveRetornarBadRequest() throws Exception {
        VacinaCadastroRequestDTO dto = new VacinaCadastroRequestDTO(
                1L, null, LocalDate.now().plusDays(1), null, "LOTE456"
        );

        mockMvc.perform(put("/api/pets/1/vacinas/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser
    void testExcluirVacina_Success() throws Exception {
        mockMvc.perform(delete("/api/pets/1/vacinas/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sucesso").value(true));
    }

    @Test
    @WithMockUser
    void testGerarCarteiraDigital_Success() throws Exception {
        Tutor tutor = new Tutor();
        tutor.setNome("Jo\u00E3o Silva");

        Pet pet = new Pet();
        pet.setId(1L);
        pet.setNome("Rex");
        pet.setEspecie("Cachorro");
        pet.setRaca("Labrador");
        pet.setDataNascimento(LocalDate.of(2020, 1, 15));

        List<Vacina> vacinas = new ArrayList<>();
        Vacina vacina = new Vacina();
        vacina.setId(1L);
        vacina.setNomeCustomizado("V10");
        vacina.setDataAplicacao(LocalDate.now().minusMonths(6));
        vacina.setDataReforco(LocalDate.now().plusMonths(6));
        vacina.setLote("L123");
        vacina.setPet(pet);
        vacinas.add(vacina);

        byte[] pdfBytes = "PDF Content".getBytes();

        when(petService.buscarPetPorId(1L)).thenReturn(pet);
        when(vacinaService.listarVacinasPorPet(1L)).thenReturn(vacinas);
        when(usuarioLogadoService.getTutorAutenticado()).thenReturn(tutor);
        when(carteiraDigitalService.gerarCarteiraPDF(any(), any(), any())).thenReturn(pdfBytes);

        mockMvc.perform(get("/api/pets/1/carteira-digital"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_PDF));
    }

    @Test
    @WithMockUser
    void testGerarCarteiraDigital_PetNotFound() throws Exception {
        when(petService.buscarPetPorId(999L)).thenThrow(new RuntimeException("Pet n\u00E3o encontrado"));

        mockMvc.perform(get("/api/pets/999/carteira-digital"))
                .andExpect(status().isInternalServerError());
    }

    @Test
    void testGerarCarteiraDigital_Unauthorized() throws Exception {
        mockMvc.perform(get("/api/pets/1/carteira-digital"))
                .andExpect(status().isUnauthorized());
    }
}
