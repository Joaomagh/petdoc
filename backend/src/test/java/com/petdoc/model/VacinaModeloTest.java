package com.petdoc.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for VacinaModelo model
 */
class VacinaModeloTest {

    @Test
    void testVacinaModeloCreation() {
        VacinaModelo modelo = new VacinaModelo();
        modelo.setId(1L);
        modelo.setNome("V10");
        modelo.setEspecie("Cachorro");
        modelo.setTipo("ESSENCIAL");
        modelo.setDescricao("Vacina polivalente");
        
        assertEquals(1L, modelo.getId());
        assertEquals("V10", modelo.getNome());
        assertEquals("Cachorro", modelo.getEspecie());
        assertEquals("ESSENCIAL", modelo.getTipo());
        assertEquals("Vacina polivalente", modelo.getDescricao());
    }

    @Test
    void testVacinaModeloConstructor() {
        VacinaModelo modelo = new VacinaModelo(1L, "V10", "Cachorro", "ESSENCIAL", "Vacina polivalente");
        
        assertEquals(1L, modelo.getId());
        assertEquals("V10", modelo.getNome());
        assertEquals("Cachorro", modelo.getEspecie());
        assertEquals("ESSENCIAL", modelo.getTipo());
        assertEquals("Vacina polivalente", modelo.getDescricao());
    }

    @Test
    void testVacinaModeloEquality() {
        VacinaModelo modelo1 = new VacinaModelo(1L, "V10", "Cachorro", "ESSENCIAL", "Descrição");
        VacinaModelo modelo2 = new VacinaModelo(1L, "V10", "Cachorro", "ESSENCIAL", "Descrição");
        
        assertEquals(modelo1, modelo2);
        assertEquals(modelo1.hashCode(), modelo2.hashCode());
    }

    @Test
    void testVacinaModeloInequality() {
        VacinaModelo modelo1 = new VacinaModelo(1L, "V10", "Cachorro", "ESSENCIAL", "Descrição");
        VacinaModelo modelo2 = new VacinaModelo(2L, "V8", "Cachorro", "ESSENCIAL", "Descrição");
        
        assertNotEquals(modelo1, modelo2);
    }

    @Test
    void testVacinaModeloToString() {
        VacinaModelo modelo = new VacinaModelo(1L, "V10", "Cachorro", "ESSENCIAL", "Vacina polivalente");
        
        String toString = modelo.toString();
        assertNotNull(toString);
        assertTrue(toString.contains("V10"));
        assertTrue(toString.contains("Cachorro"));
    }

    @Test
    void testVacinaModeloTipoNaoEssencial() {
        VacinaModelo modelo = new VacinaModelo();
        modelo.setNome("Giardia");
        modelo.setEspecie("Cachorro");
        modelo.setTipo("NAO_ESSENCIAL");
        
        assertEquals("NAO_ESSENCIAL", modelo.getTipo());
    }

    @Test
    void testVacinaModeloEspecieGato() {
        VacinaModelo modelo = new VacinaModelo();
        modelo.setNome("V4 Felina");
        modelo.setEspecie("Gato");
        
        assertEquals("Gato", modelo.getEspecie());
    }
}
