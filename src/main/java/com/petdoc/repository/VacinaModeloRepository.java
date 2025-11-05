package com.petdoc.repository;

import com.petdoc.model.VacinaModelo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VacinaModeloRepository extends JpaRepository<VacinaModelo, Long> {
    List<VacinaModelo> findByEspecieOrderByTipoAscNomeAsc(String especie);
}