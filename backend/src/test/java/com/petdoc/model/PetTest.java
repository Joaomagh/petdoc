package com.petdoc.model;

import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Pet model, testing getters, setters, lombok and the getIdadeFormatada() logic
 */
class PetTest {

    @Test
    void testGettersAndSetters() {
        Pet pet = new Pet();
        pet.setId(1L);
        pet.setNome("Rex");
        pet.setEspecie("Cachorro");
        pet.setRaca("Beagle");
        pet.setDataNascimento(LocalDate.of(2020, 1, 1));

        Tutor tutor = new Tutor();
        tutor.setId(1L);
        pet.setTutor(tutor);

        Vacina vacina = new Vacina();
        pet.setVacinas(Collections.singletonList(vacina));

        assertEquals(1L, pet.getId());
        assertEquals("Rex", pet.getNome());
        assertEquals("Cachorro", pet.getEspecie());
        assertEquals("Beagle", pet.getRaca());
        assertEquals(LocalDate.of(2020, 1, 1), pet.getDataNascimento());
        assertEquals(tutor, pet.getTutor());
        assertEquals(1, pet.getVacinas().size());
    }

    @Test
    void testAllArgsConstructor() {
        Tutor tutor = new Tutor();
        Vacina vacina = new Vacina();
        Pet pet = new Pet(1L, "Rex", "Cachorro", "Beagle", LocalDate.of(2020, 1, 1), tutor, Collections.singletonList(vacina));

        assertEquals(1L, pet.getId());
        assertEquals("Rex", pet.getNome());
        assertEquals("Cachorro", pet.getEspecie());
    }

    @Test
    void testEqualsAndHashCode() {
        Pet pet1 = new Pet(1L, "Rex", "Cachorro", "Beagle", LocalDate.of(2020, 1, 1), null, null);
        Pet pet2 = new Pet(1L, "Rex", "Cachorro", "Beagle", LocalDate.of(2020, 1, 1), null, null);
        Pet pet3 = new Pet(2L, "Max", "Cachorro", "Poodle", LocalDate.of(2021, 1, 1), null, null);

        assertEquals(pet1, pet2);
        assertEquals(pet1.hashCode(), pet2.hashCode());
        assertNotEquals(pet1, pet3);
    }

    @Test
    void testToString() {
        Pet pet = new Pet(1L, "Rex", "Cachorro", "Beagle", LocalDate.of(2020, 1, 1), null, null);
        String toStringResult = pet.toString();
        
        assertTrue(toStringResult.contains("id=1"));
        assertTrue(toStringResult.contains("nome=Rex"));
        // A lista de vacinas tem @ToString.Exclude no model original
        assertFalse(toStringResult.contains("vacinas="));
    }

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
