package com.petdoc.service;

import com.petdoc.dto.web.RacaDTO;
import com.petdoc.repository.RacaRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RacaService {

    private static final String VIRA_LATA_SRD = "Vira-lata (SRD)";

    private final RacaRepository racaRepository;

    public RacaService(RacaRepository racaRepository) {
        this.racaRepository = racaRepository;
    }

    public List<RacaDTO> buscarRacasPorEspecie(String especie) {
        List<RacaDTO> racas = racaRepository.findByEspecieOrderByNomeAsc(especie)
                .stream()
                .map(raca -> new RacaDTO(raca.getNome()))
                .collect(Collectors.toList());

        // Ordena para que "Vira-lata (SRD)" seja sempre a primeira opção
        racas.sort(Comparator.comparing(
                        (RacaDTO raca) -> !VIRA_LATA_SRD.equals(raca.nome()))
                .thenComparing(RacaDTO::nome)
        );

        return racas;
    }
}