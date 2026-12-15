package com.petdoc.service;

import com.petdoc.model.VacinaModelo;
import com.petdoc.repository.VacinaModeloRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VacinaModeloService {

    private final VacinaModeloRepository vacinaModeloRepository;

    public VacinaModeloService(VacinaModeloRepository vacinaModeloRepository) {
        this.vacinaModeloRepository = vacinaModeloRepository;
    }

    public List<VacinaModelo> listarPorEspecie(String especie) {
        return vacinaModeloRepository.findByEspecieOrderByTipoAscNomeAsc(especie);
    }

    public VacinaModelo buscarPorId(Long id) {
        return vacinaModeloRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Vacina modelo com ID " + id + " não encontrada."));
    }
}