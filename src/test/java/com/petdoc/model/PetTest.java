package com.petdoc.model;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Pet model, specifically testing the getIdadeFormatada() business logic
 */
class PetTest {

    @Test
    void testGetIdadeFormatada_ComDataNascimentoNull() {
        Pet pet = new Pet();
        pet.setDataNascimento(null);
        
        assertEquals("Idade desconhecida", pet.getIdadeFormatada());
    }

    @Test
    void testGetIdadeFormatada_MenosDe1Mes() {
        Pet pet = new Pet();
        pet.setDataNascimento(LocalDate.now().minusDays(15));
        
        assertEquals("Menos de 1 mês", pet.getIdadeFormatada());
    }

    @Test
    void testGetIdadeFormatada_1Mes() {
        Pet pet = new Pet();
        pet.setDataNascimento(LocalDate.now().minusMonths(1));
        
        assertEquals("1 mês", pet.getIdadeFormatada());
    }

    @Test
    void testGetIdadeFormatada_VariosMeses() {
        Pet pet = new Pet();
        pet.setDataNascimento(LocalDate.now().minusMonths(5));
        
        assertEquals("5 meses", pet.getIdadeFormatada());
    }

    @Test
    void testGetIdadeFormatada_1Ano() {
        Pet pet = new Pet();
        pet.setDataNascimento(LocalDate.now().minusYears(1));
        
        assertEquals("1 ano", pet.getIdadeFormatada());
    }

    @Test
    void testGetIdadeFormatada_1AnoE1Mes() {
        Pet pet = new Pet();
        pet.setDataNascimento(LocalDate.now().minusYears(1).minusMonths(1));
        
        assertEquals("1 ano e 1 mês", pet.getIdadeFormatada());
    }

    @Test
    void testGetIdadeFormatada_1AnoEVariosMeses() {
        Pet pet = new Pet();
        pet.setDataNascimento(LocalDate.now().minusYears(1).minusMonths(6));
        
        assertEquals("1 ano e 6 meses", pet.getIdadeFormatada());
    }

    @Test
    void testGetIdadeFormatada_VariosAnos() {
        Pet pet = new Pet();
        pet.setDataNascimento(LocalDate.now().minusYears(3));
        
        assertEquals("3 anos", pet.getIdadeFormatada());
    }

    @Test
    void testGetIdadeFormatada_VariosAnosE1Mes() {
        Pet pet = new Pet();
        pet.setDataNascimento(LocalDate.now().minusYears(5).minusMonths(1));
        
        assertEquals("5 anos e 1 mês", pet.getIdadeFormatada());
    }

    @Test
    void testGetIdadeFormatada_VariosAnosEVariosMeses() {
        Pet pet = new Pet();
        pet.setDataNascimento(LocalDate.now().minusYears(2).minusMonths(8));
        
        assertEquals("2 anos e 8 meses", pet.getIdadeFormatada());
    }
}
