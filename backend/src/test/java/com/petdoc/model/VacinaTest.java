package com.petdoc.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Vacina model, specifically testing the getNomeVacinaCompleto() business logic
 */
class VacinaTest {

    @Test
    void testVacinaCreation() {
        Vacina vacina = new Vacina();
        vacina.setId(1L);
        vacina.setDataAplicacao(LocalDate.now());
        vacina.setLote("LOTE123");
        
        assertEquals(1L, vacina.getId());
        assertNotNull(vacina.getDataAplicacao());
        assertEquals("LOTE123", vacina.getLote());
    }

    @Test
    void testVacinaConstructor() {
        LocalDate dataAplicacao = LocalDate.of(2024, 1, 15);
        LocalDate dataReforco = LocalDate.of(2025, 1, 15);
        VacinaModelo modelo = new VacinaModelo();
        Pet pet = new Pet();
        
        Vacina vacina = new Vacina(1L, dataAplicacao, dataReforco, "LOTE123", null, modelo, pet);
        
        assertEquals(1L, vacina.getId());
        assertEquals(dataAplicacao, vacina.getDataAplicacao());
        assertEquals(dataReforco, vacina.getDataReforco());
        assertEquals("LOTE123", vacina.getLote());
    }

    @Test
    void testGetNomeVacinaCompleto_ComModelo() {
        VacinaModelo modelo = new VacinaModelo();
        modelo.setNome("V10");
        
        Vacina vacina = new Vacina();
        vacina.setVacinaModelo(modelo);
        
        assertEquals("V10", vacina.getNomeVacinaCompleto());
    }

    @Test
    void testGetNomeVacinaCompleto_ComNomeCustomizado() {
        Vacina vacina = new Vacina();
        vacina.setNomeCustomizado("Vacina Custom");
        
        assertEquals("Vacina Custom", vacina.getNomeVacinaCompleto());
    }

    @Test
    void testGetNomeVacinaCompleto_ComNomeCustomizadoVazio() {
        Vacina vacina = new Vacina();
        vacina.setNomeCustomizado("");
        
        assertEquals("Vacina não especificada", vacina.getNomeVacinaCompleto());
    }

    @Test
    void testGetNomeVacinaCompleto_SemNomeModeloNemCustomizado() {
        Vacina vacina = new Vacina();
        
        assertEquals("Vacina não especificada", vacina.getNomeVacinaCompleto());
    }

    @Test
    void testGetNomeVacinaCompleto_ModeloPrecedeCustomizado() {
        VacinaModelo modelo = new VacinaModelo();
        modelo.setNome("V10");
        
        Vacina vacina = new Vacina();
        vacina.setVacinaModelo(modelo);
        vacina.setNomeCustomizado("Vacina Custom");
        
        // O modelo tem precedência sobre o nome customizado
        assertEquals("V10", vacina.getNomeVacinaCompleto());
    }

    @Test
    void testVacinaEquality() {
        Vacina vacina1 = new Vacina();
        vacina1.setId(1L);
        vacina1.setLote("LOTE123");
        
        Vacina vacina2 = new Vacina();
        vacina2.setId(1L);
        vacina2.setLote("LOTE123");
        
        assertEquals(vacina1, vacina2);
        assertEquals(vacina1.hashCode(), vacina2.hashCode());
    }

    @Test
    void testVacinaInequality() {
        Vacina vacina1 = new Vacina();
        vacina1.setId(1L);
        
        Vacina vacina2 = new Vacina();
        vacina2.setId(2L);
        
        assertNotEquals(vacina1, vacina2);
    }

    @Test
    void testVacinaToString() {
        Vacina vacina = new Vacina();
        vacina.setId(1L);
        vacina.setLote("LOTE123");
        vacina.setDataAplicacao(LocalDate.now());
        
        String toString = vacina.toString();
        assertNotNull(toString);
        assertTrue(toString.contains("LOTE123"));
    }

    @Test
    void testVacinaWithDates() {
        LocalDate dataAplicacao = LocalDate.of(2024, 1, 15);
        LocalDate dataReforco = LocalDate.of(2025, 1, 15);
        
        Vacina vacina = new Vacina();
        vacina.setDataAplicacao(dataAplicacao);
        vacina.setDataReforco(dataReforco);
        
        assertEquals(dataAplicacao, vacina.getDataAplicacao());
        assertEquals(dataReforco, vacina.getDataReforco());
    }

    @Test
    void testVacinaWithPet() {
        Pet pet = new Pet();
        pet.setNome("Rex");
        
        Vacina vacina = new Vacina();
        vacina.setPet(pet);
        
        assertNotNull(vacina.getPet());
        assertEquals("Rex", vacina.getPet().getNome());
    }

    @Test
    void testGettersAndSettersCoverage() {
        Vacina v = new Vacina();
        v.setId(99L);
        v.setDataAplicacao(LocalDate.of(2023, 1, 1));
        v.setDataReforco(LocalDate.of(2024, 1, 1));
        v.setLote("XXX");
        v.setNomeCustomizado("V10 C");
        
        VacinaModelo vm = new VacinaModelo();
        vm.setId(1L);
        v.setVacinaModelo(vm);

        assertEquals(99L, v.getId());
        assertEquals(LocalDate.of(2023, 1, 1), v.getDataAplicacao());
        assertEquals(LocalDate.of(2024, 1, 1), v.getDataReforco());
        assertEquals("XXX", v.getLote());
        assertEquals("V10 C", v.getNomeCustomizado());
        assertEquals(vm, v.getVacinaModelo());
    }

    @Test
    void testAllArgsConstructorCoverage() {
        Vacina v = new Vacina(5L, LocalDate.now(), LocalDate.now().plusMonths(1), "L2", "N", null, null);
        assertEquals(5L, v.getId());
        assertEquals("L2", v.getLote());
        assertEquals("N", v.getNomeCustomizado());
    }

    @Test
    void testEqualsAndHashCodeCoverage() {
        Vacina v1 = new Vacina(1L, LocalDate.now(), null, "L", "N", null, null);
        Vacina v2 = new Vacina(1L, LocalDate.now(), null, "L", "N", null, null);
        Vacina v3 = new Vacina(2L, LocalDate.now(), null, "L2", "N2", null, null);

        assertEquals(v1, v2);
        assertNotEquals(v1, v3);
        assertEquals(v1.hashCode(), v2.hashCode());
        assertNotEquals(v1.hashCode(), v3.hashCode());
    }
}
