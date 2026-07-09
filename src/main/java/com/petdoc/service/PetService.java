package com.petdoc.service;

import com.petdoc.model.Pet;
import com.petdoc.model.Tutor;
import com.petdoc.repository.PetRepository;
import com.petdoc.security.UsuarioLogadoService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

@Service
public class PetService {

    private final PetRepository petRepository;
    private final UsuarioLogadoService usuarioLogadoService;

    public PetService(PetRepository petRepository, UsuarioLogadoService usuarioLogadoService) {
        this.petRepository = petRepository;
        this.usuarioLogadoService = usuarioLogadoService;
    }

    public long contarPetsPorTutor(Long tutorId) {
        return petRepository.countByTutorId(tutorId);
    }

    @Transactional
    public void excluirPet(Long petId) {
        buscarPetDoTutorLogado(petId);
        petRepository.deleteById(petId);
    }

    public List<Pet> listarPetsDoTutor() {
        return listarPetsDoTutor(null);
    }

    public Pet buscarPetPorId(Long petId) {
        return buscarPetDoTutorLogado(petId);
    }

    private Pet buscarPetDoTutorLogado(Long petId) {
        Tutor tutorLogado = usuarioLogadoService.getTutorAutenticado();
        Pet pet = buscarPetOuFalhar(petId);

        validarPetPertenceAoTutor(pet, tutorLogado);
        return pet;
    }

    private Pet buscarPetOuFalhar(Long petId) {
        return petRepository.findById(petId)
                .orElseThrow(() -> new RuntimeException("Pet com ID " + petId + " não encontrado."));
    }

    private void validarPetPertenceAoTutor(Pet pet, Tutor tutorLogado) {
        if (!pet.getTutor().getId().equals(tutorLogado.getId())) {
            throw new AccessDeniedException("Você não tem permissão para acessar este recurso.");
        }
    }

    public List<Pet> listarPetsDoTutor(String especieFiltro) {
        try {
            Tutor tutorLogado = usuarioLogadoService.getTutorAutenticado();

            if (semFiltroDeEspecie(especieFiltro)) {
                return petRepository.findByTutorId(tutorLogado.getId());
            }

            return petRepository.findByTutorIdAndEspecie(tutorLogado.getId(), especieFiltro);
        } catch (IllegalStateException e) {
            return Collections.emptyList();
        }
    }

    private boolean semFiltroDeEspecie(String especieFiltro) {
        return especieFiltro == null || especieFiltro.isBlank();
    }

    @Transactional
    public Pet salvarPet(Pet pet) {
        return petRepository.save(pet);
    }
}
