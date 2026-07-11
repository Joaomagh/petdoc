package com.petdoc.service;

import com.petdoc.dto.api.pet.VacinaGrupoDTO;
import com.petdoc.dto.api.pet.VacinaInfoDTO;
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
        vacinaDoTutorLogado.setNomeCustomizado("V10");
        vacinaDoTutorLogado.setDataReforco(LocalDate.now().minusDays(3));

        when(vacinaRepository.findByTutorIdComPet(1L)).thenReturn(List.of(vacinaDoTutorLogado));

        long resultado = vacinaService.contarVacinasVencidas(1L);

        assertEquals(1L, resultado);
        verify(vacinaRepository, times(1)).findByTutorIdComPet(1L);
    }

    @Test
    void testContarLembretesAtivos() {
        vacinaDoTutorLogado.setNomeCustomizado("V10");
        vacinaDoTutorLogado.setDataReforco(LocalDate.now().plusDays(10));

        when(vacinaRepository.findByTutorIdComPet(1L)).thenReturn(List.of(vacinaDoTutorLogado));

        long resultado = vacinaService.contarLembretesAtivos(1L);

        assertEquals(1L, resultado);
        verify(vacinaRepository, times(1)).findByTutorIdComPet(1L);
    }

    @Test
    void testCalcularResumoVacinal_DeveIgnorarReforcoJaConcluidoNosKpis() {
        vacinaDoTutorLogado.setNomeCustomizado("Giardia");
        vacinaDoTutorLogado.setDataAplicacao(LocalDate.now().minusMonths(2));
        vacinaDoTutorLogado.setDataReforco(LocalDate.now().minusDays(15));

        Vacina reforcoAplicado = new Vacina();
        reforcoAplicado.setId(3L);
        reforcoAplicado.setPet(petDoTutorLogado);
        reforcoAplicado.setNomeCustomizado("Giardia");
        reforcoAplicado.setDataAplicacao(LocalDate.now().minusDays(1));
        reforcoAplicado.setDataReforco(null);

        VacinaService.ResumoVacinal resumo = vacinaService.calcularResumoVacinal(List.of(reforcoAplicado, vacinaDoTutorLogado));

        assertEquals(2, resumo.totalAplicadas());
        assertEquals(0, resumo.vacinasVencidas());
        assertEquals(0, resumo.vacinasProximas());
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
    void testCriarVacina_ComDataAplicacaoFutura_LancaExcecao() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            vacinaService.criarVacina(
                    petDoTutorLogado,
                    null,
                    "Vacina Customizada",
                    LocalDate.now().plusDays(1),
                    null,
                    "LOTE999"
            );
        });

        assertEquals("Data de aplicação não pode ser no futuro", exception.getMessage());
        verify(vacinaRepository, never()).save(any(Vacina.class));
    }

    @Test
    void testCriarVacina_ComDataReforcoIgualDataAplicacao_LancaExcecao() {
        LocalDate hoje = LocalDate.now();

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            vacinaService.criarVacina(
                    petDoTutorLogado,
                    null,
                    "Vacina Customizada",
                    hoje,
                    hoje,
                    "LOTE-IGUAL"
            );
        });

        assertEquals("Data de reforço deve ser posterior à data de aplicação", exception.getMessage());
        verify(vacinaRepository, never()).save(any(Vacina.class));
    }

    @Test
    void testAtualizarVacina_ComVacinaModelo_DeveLimparNomeCustomizado() {
        VacinaModelo modelo = new VacinaModelo();
        modelo.setId(10L);
        modelo.setNome("V10");

        vacinaDoTutorLogado.setNomeCustomizado("Vacina antiga");

        when(usuarioLogadoService.getTutorAutenticado()).thenReturn(tutorLogado);
        when(vacinaRepository.findById(1L)).thenReturn(Optional.of(vacinaDoTutorLogado));
        when(vacinaModeloService.buscarPorId(10L)).thenReturn(modelo);
        when(vacinaRepository.save(any(Vacina.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Vacina resultado = vacinaService.atualizarVacina(
                1L,
                10L,
                null,
                LocalDate.now(),
                LocalDate.now().plusMonths(1),
                "LOTE-MODELO"
        );

        assertEquals(modelo, resultado.getVacinaModelo());
        assertNull(resultado.getNomeCustomizado());
        assertEquals("LOTE-MODELO", resultado.getLote());
        verify(vacinaModeloService, times(1)).buscarPorId(10L);
        verify(vacinaRepository, times(1)).save(vacinaDoTutorLogado);
    }

    @Test
    void testAtualizarVacina_ComNomeCustomizado_DeveLimparVacinaModelo() {
        VacinaModelo modeloAntigo = new VacinaModelo();
        modeloAntigo.setId(10L);
        modeloAntigo.setNome("V10");

        vacinaDoTutorLogado.setVacinaModelo(modeloAntigo);

        when(usuarioLogadoService.getTutorAutenticado()).thenReturn(tutorLogado);
        when(vacinaRepository.findById(1L)).thenReturn(Optional.of(vacinaDoTutorLogado));
        when(vacinaRepository.save(any(Vacina.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Vacina resultado = vacinaService.atualizarVacina(
                1L,
                null,
                "Vacina especial",
                LocalDate.now(),
                LocalDate.now().plusMonths(1),
                null
        );

        assertNull(resultado.getVacinaModelo());
        assertEquals("Vacina especial", resultado.getNomeCustomizado());
        assertEquals("Não Informado", resultado.getLote());
        verify(vacinaModeloService, never()).buscarPorId(anyLong());
        verify(vacinaRepository, times(1)).save(vacinaDoTutorLogado);
    }

    @Test
    void testAtualizarVacina_SemModeloESemNomeCustomizado_DeveLancarExcecaoENaoSalvar() {
        when(usuarioLogadoService.getTutorAutenticado()).thenReturn(tutorLogado);
        when(vacinaRepository.findById(1L)).thenReturn(Optional.of(vacinaDoTutorLogado));

        assertThrows(IllegalArgumentException.class, () -> vacinaService.atualizarVacina(
                1L,
                null,
                " ",
                LocalDate.now(),
                LocalDate.now().plusMonths(1),
                "LOTE-INVALIDO"
        ));

        verify(vacinaModeloService, never()).buscarPorId(anyLong());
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
    void testDeterminarStatusReforco_DeveRetornarPendenteQuandoNaoExisteDoseMaisRecente() {
        vacinaDoTutorLogado.setNomeCustomizado("V10");
        vacinaDoTutorLogado.setDataReforco(LocalDate.now());

        String status = vacinaService.determinarStatusReforco(vacinaDoTutorLogado, List.of(vacinaDoTutorLogado));

        assertEquals(VacinaService.STATUS_REFORCO_PENDENTE, status);
        assertTrue(vacinaService.podeConcluirReforco(vacinaDoTutorLogado, List.of(vacinaDoTutorLogado)));
    }

    @Test
    void testDeterminarStatusReforco_DeveRetornarConcluidoQuandoExisteDoseMaisRecenteDaMesmaVacina() {
        VacinaModelo modelo = new VacinaModelo();
        modelo.setId(10L);
        modelo.setNome("V10");

        vacinaDoTutorLogado.setVacinaModelo(modelo);

        Vacina reforcoAplicado = new Vacina();
        reforcoAplicado.setId(3L);
        reforcoAplicado.setPet(petDoTutorLogado);
        reforcoAplicado.setVacinaModelo(modelo);
        reforcoAplicado.setDataAplicacao(vacinaDoTutorLogado.getDataReforco().plusDays(1));

        List<Vacina> vacinas = List.of(reforcoAplicado, vacinaDoTutorLogado);

        String status = vacinaService.determinarStatusReforco(vacinaDoTutorLogado, vacinas);
        Vacina doseQueConcluiu = vacinaService.buscarDoseQueConcluiReforco(vacinaDoTutorLogado, vacinas);

        assertEquals(VacinaService.STATUS_REFORCO_CONCLUIDO, status);
        assertFalse(vacinaService.podeConcluirReforco(vacinaDoTutorLogado, vacinas));
        assertNotNull(doseQueConcluiu);
        assertEquals(reforcoAplicado.getDataAplicacao(), doseQueConcluiu.getDataAplicacao());
    }

    @Test
    void testDeterminarStatusReforco_DeveRetornarConcluidoParaVacinaCustomizadaQuandoExisteNovaDoseComMesmoNome() {
        vacinaDoTutorLogado.setVacinaModelo(null);
        vacinaDoTutorLogado.setNomeCustomizado("Giardia");

        Vacina reforcoAplicado = new Vacina();
        reforcoAplicado.setId(4L);
        reforcoAplicado.setPet(petDoTutorLogado);
        reforcoAplicado.setNomeCustomizado("Giardia");
        reforcoAplicado.setDataAplicacao(vacinaDoTutorLogado.getDataReforco().plusDays(5));

        String status = vacinaService.determinarStatusReforco(vacinaDoTutorLogado, List.of(reforcoAplicado, vacinaDoTutorLogado));
        Vacina doseQueConcluiu = vacinaService.buscarDoseQueConcluiReforco(vacinaDoTutorLogado, List.of(reforcoAplicado, vacinaDoTutorLogado));

        assertEquals(VacinaService.STATUS_REFORCO_CONCLUIDO, status);
        assertNotNull(doseQueConcluiu);
        assertEquals(reforcoAplicado.getDataAplicacao(), doseQueConcluiu.getDataAplicacao());
    }

    @Test
    void testDeterminarStatusReforco_DeveRetornarSemReforcoQuandoVacinaNaoTemDataDeReforco() {
        vacinaDoTutorLogado.setDataReforco(null);

        String status = vacinaService.determinarStatusReforco(vacinaDoTutorLogado, List.of(vacinaDoTutorLogado));

        assertEquals(VacinaService.STATUS_REFORCO_SEM_REFORCO, status);
        assertFalse(vacinaService.podeConcluirReforco(vacinaDoTutorLogado, List.of(vacinaDoTutorLogado)));
    }

    @Test
    void testPodeConcluirReforco_DeveRetornarFalseQuandoReforcoAindaEstaNoFuturo() {
        vacinaDoTutorLogado.setNomeCustomizado("V10");
        vacinaDoTutorLogado.setDataReforco(LocalDate.now().plusDays(1));

        assertEquals(VacinaService.STATUS_REFORCO_PENDENTE,
                vacinaService.determinarStatusReforco(vacinaDoTutorLogado, List.of(vacinaDoTutorLogado)));
        assertFalse(vacinaService.podeConcluirReforco(vacinaDoTutorLogado, List.of(vacinaDoTutorLogado)));
    }

    @Test
    void testPodeConcluirReforco_DeveRetornarTrueQuandoReforcoEhHoje() {
        vacinaDoTutorLogado.setNomeCustomizado("V10");
        vacinaDoTutorLogado.setDataReforco(LocalDate.now());

        boolean podeConcluir = vacinaService.podeConcluirReforco(vacinaDoTutorLogado, List.of(vacinaDoTutorLogado));

        assertTrue(podeConcluir);
    }

    @Test
    void testBuscarDoseQueConcluiReforco_DevePreferirMenorIdQuandoDataAplicacaoIgual() {
        vacinaDoTutorLogado.setNomeCustomizado("V10");
        vacinaDoTutorLogado.setDataReforco(LocalDate.now().minusDays(5));

        LocalDate dataAplicacao = LocalDate.now().minusDays(1);

        Vacina doseMenorId = new Vacina();
        doseMenorId.setId(10L);
        doseMenorId.setPet(petDoTutorLogado);
        doseMenorId.setNomeCustomizado("V10");
        doseMenorId.setDataAplicacao(dataAplicacao);

        Vacina doseMaiorId = new Vacina();
        doseMaiorId.setId(11L);
        doseMaiorId.setPet(petDoTutorLogado);
        doseMaiorId.setNomeCustomizado("V10");
        doseMaiorId.setDataAplicacao(dataAplicacao);

        Vacina doseQueConcluiu = vacinaService.buscarDoseQueConcluiReforco(
                vacinaDoTutorLogado,
                List.of(doseMenorId, doseMaiorId, vacinaDoTutorLogado)
        );

        assertNotNull(doseQueConcluiu);
        assertEquals(10L, doseQueConcluiu.getId());
    }

    @Test
    void testMontarVacinasInfo_DeveIncluirStatusEDataDeConclusao() {
        vacinaDoTutorLogado.setNomeCustomizado("Leish-Tec");
        vacinaDoTutorLogado.setDataAplicacao(LocalDate.now().minusDays(20));
        vacinaDoTutorLogado.setDataReforco(LocalDate.now().minusDays(1));

        Vacina reforcoAplicado = new Vacina();
        reforcoAplicado.setId(30L);
        reforcoAplicado.setPet(petDoTutorLogado);
        reforcoAplicado.setNomeCustomizado("Leish-Tec");
        reforcoAplicado.setDataAplicacao(LocalDate.now());
        reforcoAplicado.setLote("L30");

        List<VacinaInfoDTO> vacinasInfo = vacinaService.montarVacinasInfo(List.of(reforcoAplicado, vacinaDoTutorLogado));

        VacinaInfoDTO doseOriginal = vacinasInfo.stream()
                .filter(vacina -> vacina.id().equals(vacinaDoTutorLogado.getId()))
                .findFirst()
                .orElseThrow();

        VacinaInfoDTO doseNova = vacinasInfo.stream()
                .filter(vacina -> vacina.id().equals(reforcoAplicado.getId()))
                .findFirst()
                .orElseThrow();

        assertEquals(VacinaService.STATUS_REFORCO_CONCLUIDO, doseOriginal.statusReforco());
        assertFalse(doseOriginal.podeConcluirReforco());
        assertEquals(reforcoAplicado.getDataAplicacao(), doseOriginal.dataConclusaoReforco());

        assertEquals(VacinaService.STATUS_REFORCO_SEM_REFORCO, doseNova.statusReforco());
        assertFalse(doseNova.podeConcluirReforco());
    }

    @Test
    void testMontarGruposHistorico_DeveAgruparOrdenarEEscolherProximaDose() {
        VacinaInfoDTO leishPendencia = vacinaInfo(11L, "Leish-Tec",
                LocalDate.now().minusDays(14), LocalDate.now(), "PENDENTE", true, null, 101L);
        VacinaInfoDTO leishHistorico = vacinaInfo(10L, "Leish-Tec",
                LocalDate.now().minusMonths(2), LocalDate.now().minusDays(14), "CONCLUIDO", false, LocalDate.now().minusDays(14), 101L);
        VacinaInfoDTO v8Agendada = vacinaInfo(21L, "V8 Polivalente",
                LocalDate.now().minusDays(7), LocalDate.now().plusDays(5), "PENDENTE", false, null, 201L);
        VacinaInfoDTO giardiaSemPendencia = vacinaInfo(31L, "Giárdia",
                LocalDate.now().minusDays(30), null, "SEM_REFORCO", false, null, null);

        List<VacinaGrupoDTO> grupos = vacinaService.montarGruposHistorico(List.of(
                giardiaSemPendencia,
                v8Agendada,
                leishHistorico,
                leishPendencia
        ));

        assertEquals(3, grupos.size());
        assertEquals("Leish-Tec", grupos.get(0).nomeVacina());
        assertEquals("REGISTRAR_HOJE", grupos.get(0).statusGrupo());
        assertEquals(leishPendencia.id(), grupos.get(0).proximaDose().id());
        assertEquals(2, grupos.get(0).totalDoses());

        assertEquals("V8 Polivalente", grupos.get(1).nomeVacina());
        assertEquals("REFORCO_AGENDADO", grupos.get(1).statusGrupo());
        assertEquals(v8Agendada.id(), grupos.get(1).proximaDose().id());

        assertEquals("Giárdia", grupos.get(2).nomeVacina());
        assertEquals("SEM_PENDENCIAS", grupos.get(2).statusGrupo());
        assertNull(grupos.get(2).proximaDose());
    }

    @Test
    void testMontarGruposHistorico_DevePriorizarReforcoAtrasadoAntesDosDemais() {
        VacinaInfoDTO atraso = vacinaInfo(41L, "Raiva",
                LocalDate.now().minusMonths(2), LocalDate.now().minusDays(3), "PENDENTE", true, null, 301L);
        VacinaInfoDTO hoje = vacinaInfo(42L, "V8 Polivalente",
                LocalDate.now().minusMonths(1), LocalDate.now(), "PENDENTE", true, null, 302L);
        VacinaInfoDTO futuro = vacinaInfo(43L, "Giárdia",
                LocalDate.now().minusDays(20), LocalDate.now().plusDays(10), "PENDENTE", false, null, 303L);

        List<VacinaGrupoDTO> grupos = vacinaService.montarGruposHistorico(List.of(hoje, futuro, atraso));

        assertEquals(List.of("Raiva", "V8 Polivalente", "Giárdia"),
                grupos.stream().map(VacinaGrupoDTO::nomeVacina).toList());
        assertEquals("REFORCO_ATRASADO", grupos.get(0).statusGrupo());
        assertEquals("REGISTRAR_HOJE", grupos.get(1).statusGrupo());
        assertEquals("REFORCO_AGENDADO", grupos.get(2).statusGrupo());
    }

    @Test
    void testMontarGruposHistorico_DeveAgruparPorNomeCustomizadoIgnorandoMaiusculasEMinusculas() {
        VacinaInfoDTO dose1 = vacinaInfo(51L, "Giárdia",
                LocalDate.now().minusDays(40), null, "SEM_REFORCO", false, null, null);
        VacinaInfoDTO dose2 = vacinaInfo(52L, "giárdia",
                LocalDate.now().minusDays(10), null, "SEM_REFORCO", false, null, null);

        List<VacinaGrupoDTO> grupos = vacinaService.montarGruposHistorico(List.of(dose1, dose2));

        assertEquals(1, grupos.size());
        assertEquals(2, grupos.get(0).totalDoses());
        assertEquals("Giárdia", grupos.get(0).nomeVacina());
        assertEquals(List.of(52L, 51L), grupos.get(0).doses().stream().map(VacinaInfoDTO::id).toList());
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
    private VacinaInfoDTO vacinaInfo(Long id,
                                     String nomeVacina,
                                     LocalDate dataAplicacao,
                                     LocalDate dataReforco,
                                     String statusReforco,
                                     boolean podeConcluirReforco,
                                     LocalDate dataConclusaoReforco,
                                     Long vacinaModeloId) {
        return new VacinaInfoDTO(
                id,
                nomeVacina,
                dataAplicacao,
                dataReforco,
                dataConclusaoReforco,
                "Não Informado",
                vacinaModeloId,
                vacinaModeloId == null ? nomeVacina : null,
                statusReforco,
                podeConcluirReforco
        );
    }
}

