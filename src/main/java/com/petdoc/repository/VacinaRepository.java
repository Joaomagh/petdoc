package com.petdoc.repository;

import com.petdoc.model.Vacina;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VacinaRepository extends JpaRepository<Vacina, Long> {
    List<Vacina> findByPetIdOrderByDataAplicacaoDesc(Long petId);
}