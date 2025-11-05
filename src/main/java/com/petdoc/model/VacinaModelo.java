package com.petdoc.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "vacina_modelo")
public class VacinaModelo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String nome;

    @Column(nullable = false, length = 50)
    private String especie; // 'Cachorro' ou 'Gato'

    @Column(nullable = false, length = 20)
    private String tipo; // 'ESSENCIAL' ou 'NAO_ESSENCIAL'

    @Column(columnDefinition = "TEXT")
    private String descricao;
}