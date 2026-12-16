package com.petdoc.model;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "vacina")
public class Vacina {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "data_aplicacao", nullable = false)
    private LocalDate dataAplicacao;

    @Column(name = "data_reforco")
    private LocalDate dataReforco;

    @Column(name = "lote", length = 100)
    private String lote;

    @Column(name = "nome_customizado", length = 200)
    private String nomeCustomizado;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "vacina_modelo_id")
    private VacinaModelo vacinaModelo;

    @ToString.Exclude
    @JsonBackReference
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pet_id", nullable = false)
    private Pet pet;

    /**
     * Returns the complete vaccine name, either from the modelo or custom name.
     * @return The vaccine name
     */
    @Transient
    public String getNomeVacinaCompleto() {
        if (vacinaModelo != null) {
            return vacinaModelo.getNome();
        } else if (nomeCustomizado != null && !nomeCustomizado.isEmpty()) {
            return nomeCustomizado;
        } else {
            return "Vacina não especificada";
        }
    }
}