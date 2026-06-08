package com.petdoc.dto.api.pet;

import com.petdoc.model.Pet;
import com.petdoc.model.Vacina;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public record CarteiraDigitalDTO(
        Long petId,
        String nomePet,
        String especie,
        String raca,
        String dataNascimento,
        String idadeFormatada,
        String nomeTutor,
        String dataEmissao,
        List<VacinaCarteiraDTO> vacinas
) {
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public static CarteiraDigitalDTO fromPet(Pet pet, List<Vacina> vacinas, String tutorNome) {
        String dataNascimentoFormatted = pet.getDataNascimento() != null
                ? pet.getDataNascimento().format(DATE_FORMATTER)
                : "Não informada";

        String racaInfo = pet.getRaca() != null && !pet.getRaca().isEmpty()
                ? pet.getRaca()
                : "Não informada";

        List<VacinaCarteiraDTO> vacinasDTO = vacinas.stream()
                .map(v -> VacinaCarteiraDTO.fromVacina(v, vacinas))
                .toList();

        return new CarteiraDigitalDTO(
                pet.getId(),
                pet.getNome(),
                pet.getEspecie(),
                racaInfo,
                dataNascimentoFormatted,
                pet.getIdadeFormatada(),
                tutorNome,
                LocalDate.now().format(DATE_FORMATTER),
                vacinasDTO
        );
    }
}
