package com.petdoc.repository;

import com.petdoc.model.Tutor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TutorRepository extends JpaRepository<Tutor, Long> {
    Optional<Tutor> findByEmail(String email);

    long countByDemoTrue();

    @Query("SELECT t.id FROM Tutor t WHERE t.demo = true AND t.criadoEm < :limite")
    List<Long> findIdsDemoCriadosAntes(LocalDateTime limite);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("DELETE FROM Tutor t WHERE t.id IN :ids")
    int deleteByIdIn(List<Long> ids);
}