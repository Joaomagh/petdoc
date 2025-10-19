package com.petdoc.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import java.time.Period;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDate;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "pet")
public class Pet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    private String especie;

    private String raca;

    @Column(name = "data_nascimento")
    private LocalDate dataNascimento;

    @JsonBackReference
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tutor_id", nullable = false)
    private Tutor tutor;


    @ToString.Exclude
    @JsonManagedReference
    @OneToMany(mappedBy = "pet", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Vacina> vacinas;

    @Transient
    public String getIdadeFormatada() {
        if (this.dataNascimento == null) {
            return "Idade desconhecida";
        }

        Period periodo = Period.between(this.dataNascimento, LocalDate.now());
        int anos = periodo.getYears();
        int meses = periodo.getMonths();

        if (anos > 0) {
            if (meses > 0) {
                return String.format("%d %s e %d %s",
                        anos, (anos == 1 ? "ano" : "anos"),
                        meses, (meses == 1 ? "mês" : "meses"));
            } else {
                return String.format("%d %s", anos, (anos == 1 ? "ano" : "anos"));
            }
        } else if (meses > 0) {
            return String.format("%d %s", meses, (meses == 1 ? "mês" : "meses"));
        } else {
            return "Menos de 1 mês";
        }
    }
}