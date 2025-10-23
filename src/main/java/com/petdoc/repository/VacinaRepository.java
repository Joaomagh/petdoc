package com.petdoc.repository;

import com.petdoc.model.Vacina;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface VacinaRepository extends JpaRepository<Vacina, Long> {
    List<Vacina> findByPetIdOrderByDataAplicacaoDesc(Long petId);
    @Query("SELECT v FROM Vacina v JOIN FETCH v.pet p JOIN FETCH p.tutor WHERE v.dataReforco = :dataAlvo")
    List<Vacina> findByDataReforcoComPetETutor(LocalDate dataAlvo);
}