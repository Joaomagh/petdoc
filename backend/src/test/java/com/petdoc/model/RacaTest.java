package com.petdoc.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Raca model
 */
class RacaTest {

    @Test
    void testRacaCreation() {
        Raca raca = new Raca();
        raca.setId(1L);
        raca.setNome("Labrador");
        raca.setEspecie("Cachorro");
        
        assertEquals(1L, raca.getId());
        assertEquals("Labrador", raca.getNome());
        assertEquals("Cachorro", raca.getEspecie());
    }

    @Test
    void testRacaEquality() {
        Raca raca1 = new Raca();
        raca1.setId(1L);
        raca1.setNome("Labrador");
        raca1.setEspecie("Cachorro");
        
        Raca raca2 = new Raca();
        raca2.setId(1L);
        raca2.setNome("Labrador");
        raca2.setEspecie("Cachorro");
        
        assertEquals(raca1, raca2);
        assertEquals(raca1.hashCode(), raca2.hashCode());
    }

    @Test
    void testRacaInequality() {
        Raca raca1 = new Raca();
        raca1.setId(1L);
        raca1.setNome("Labrador");
        
        Raca raca2 = new Raca();
        raca2.setId(2L);
        raca2.setNome("Poodle");
        
        assertNotEquals(raca1, raca2);
    }

    @Test
    void testRacaToString() {
        Raca raca = new Raca();
        raca.setId(1L);
        raca.setNome("Labrador");
        raca.setEspecie("Cachorro");
        
        String toString = raca.toString();
        assertNotNull(toString);
        assertTrue(toString.contains("Labrador"));
        assertTrue(toString.contains("Cachorro"));
    }

    @Test
    void testRacaWithNullValues() {
        Raca raca = new Raca();
        
        assertNull(raca.getId());
        assertNull(raca.getNome());
        assertNull(raca.getEspecie());
    }
}
