package com.petdoc.service;

import com.petdoc.TestMailConfig;
import com.petdoc.dto.web.RacaDTO;
import com.petdoc.model.Raca;
import com.petdoc.repository.RacaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes para o RacaService
 */
@SpringBootTest
@Import(TestMailConfig.class)
@Transactional
class RacaServiceTest {

    @Autowired
    private RacaService racaService;

    @Autowired
    private RacaRepository racaRepository;

    @Test
    void testBuscarRacasPorEspecie_ViraLataPrimeiraOpcao() {
        // Act - busca raças de cachorro
        List<RacaDTO> racas = racaService.buscarRacasPorEspecie("Cachorro");

        // Assert - "Vira-lata (SRD)" deve ser a primeira opção
        assertFalse(racas.isEmpty(), "Lista de raças não deve estar vazia");
        assertEquals("Vira-lata (SRD)", racas.get(0).nome(),
                "Vira-lata (SRD) deve ser a primeira opção na lista de raças");
    }

    @Test
    void testBuscarRacasPorEspecie_ViraLataPrimeiraOpcao_Gato() {
        // Act - busca raças de gato
        List<RacaDTO> racas = racaService.buscarRacasPorEspecie("Gato");

        // Assert - "Vira-lata (SRD)" deve ser a primeira opção
        assertFalse(racas.isEmpty(), "Lista de raças não deve estar vazia");
        assertEquals("Vira-lata (SRD)", racas.get(0).nome(),
                "Vira-lata (SRD) deve ser a primeira opção na lista de raças de gato");
    }

    @Test
    void testBuscarRacasPorEspecie_DemaisRacasOrdenadas() {
        // Act - busca raças de cachorro
        List<RacaDTO> racas = racaService.buscarRacasPorEspecie("Cachorro");

        // Assert - após Vira-lata (SRD), as demais devem estar em ordem alfabética
        assertTrue(racas.size() > 2, "Deve haver mais de 2 raças");

        // Verifica se as demais raças (após a primeira) estão em ordem alfabética
        for (int i = 2; i < racas.size(); i++) {
            String anterior = racas.get(i - 1).nome();
            String atual = racas.get(i).nome();
            assertTrue(anterior.compareTo(atual) <= 0,
                    "Raças devem estar em ordem alfabética: " + anterior + " deve vir antes de " + atual);
        }
    }

    @Test
    void testBuscarRacasPorEspecie_EspecieNaoExistente() {
        // Act - busca raças de uma espécie que não existe
        List<RacaDTO> racas = racaService.buscarRacasPorEspecie("Pássaro");

        // Assert - lista deve estar vazia
        assertTrue(racas.isEmpty(), "Lista de raças deve estar vazia para espécie inexistente");
    }
}