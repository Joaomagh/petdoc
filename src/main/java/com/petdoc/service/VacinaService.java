package com.petdoc.service;

import com.petdoc.dto.web.VacinaCadastroDTO;
import com.petdoc.model.Pet;
import com.petdoc.model.Vacina;
import com.petdoc.repository.VacinaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class VacinaService {

    private final VacinaRepository vacinaRepository;
    private final PetService petService;

    public VacinaService(VacinaRepository vacinaRepository, PetService petService) {
        this.vacinaRepository = vacinaRepository;
        this.petService = petService;
    }

    @Transactional
    public void cadastrar(VacinaCadastroDTO dados) {
        Pet pet = petService.buscarPetPorId(dados.petId());
        Vacina novaVacina = new Vacina();
        novaVacina.setNomeVacina(dados.nomeVacina());
        novaVacina.setDataAplicacao(dados.dataAplicacao());
        novaVacina.setDataReforco(dados.dataReforco());
        novaVacina.setPet(pet);

        vacinaRepository.save(novaVacina);
    }
}