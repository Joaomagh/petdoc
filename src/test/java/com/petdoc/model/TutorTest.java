package com.petdoc.model;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Tutor model and UserDetails implementation
 */
class TutorTest {

    @Test
    void testTutorCreation() {
        Tutor tutor = new Tutor();
        tutor.setId(1L);
        tutor.setNome("João Silva");
        tutor.setEmail("joao@email.com");
        tutor.setSenha("senha123");
        tutor.setRole("USER");
        
        assertEquals(1L, tutor.getId());
        assertEquals("João Silva", tutor.getNome());
        assertEquals("joao@email.com", tutor.getEmail());
        assertEquals("senha123", tutor.getSenha());
        assertEquals("USER", tutor.getRole());
    }

    @Test
    void testTutorConstructor() {
        List<Pet> pets = new ArrayList<>();
        Tutor tutor = new Tutor(1L, "João Silva", "joao@email.com", "senha123", "USER", pets);
        
        assertEquals(1L, tutor.getId());
        assertEquals("João Silva", tutor.getNome());
        assertEquals("joao@email.com", tutor.getEmail());
        assertEquals("senha123", tutor.getSenha());
        assertEquals("USER", tutor.getRole());
        assertNotNull(tutor.getPets());
    }

    @Test
    void testGetAuthorities() {
        Tutor tutor = new Tutor();
        tutor.setRole("USER");
        
        Collection<? extends GrantedAuthority> authorities = tutor.getAuthorities();
        
        assertNotNull(authorities);
        assertEquals(1, authorities.size());
        assertTrue(authorities.stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_USER")));
    }

    @Test
    void testGetAuthoritiesAdmin() {
        Tutor tutor = new Tutor();
        tutor.setRole("ADMIN");
        
        Collection<? extends GrantedAuthority> authorities = tutor.getAuthorities();
        
        assertNotNull(authorities);
        assertEquals(1, authorities.size());
        assertTrue(authorities.stream()
                .anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN")));
    }

    @Test
    void testGetPassword() {
        Tutor tutor = new Tutor();
        tutor.setSenha("senha123");
        
        assertEquals("senha123", tutor.getPassword());
    }

    @Test
    void testGetUsername() {
        Tutor tutor = new Tutor();
        tutor.setEmail("joao@email.com");
        
        assertEquals("joao@email.com", tutor.getUsername());
    }

    @Test
    void testIsAccountNonExpired() {
        Tutor tutor = new Tutor();
        assertTrue(tutor.isAccountNonExpired());
    }

    @Test
    void testIsAccountNonLocked() {
        Tutor tutor = new Tutor();
        assertTrue(tutor.isAccountNonLocked());
    }

    @Test
    void testIsCredentialsNonExpired() {
        Tutor tutor = new Tutor();
        assertTrue(tutor.isCredentialsNonExpired());
    }

    @Test
    void testIsEnabled() {
        Tutor tutor = new Tutor();
        assertTrue(tutor.isEnabled());
    }

    @Test
    void testTutorEquality() {
        Tutor tutor1 = new Tutor();
        tutor1.setId(1L);
        tutor1.setEmail("joao@email.com");
        
        Tutor tutor2 = new Tutor();
        tutor2.setId(1L);
        tutor2.setEmail("joao@email.com");
        
        assertEquals(tutor1, tutor2);
        assertEquals(tutor1.hashCode(), tutor2.hashCode());
    }

    @Test
    void testTutorInequality() {
        Tutor tutor1 = new Tutor();
        tutor1.setId(1L);
        tutor1.setEmail("joao@email.com");
        
        Tutor tutor2 = new Tutor();
        tutor2.setId(2L);
        tutor2.setEmail("maria@email.com");
        
        assertNotEquals(tutor1, tutor2);
    }

    @Test
    void testTutorToString() {
        Tutor tutor = new Tutor();
        tutor.setId(1L);
        tutor.setNome("João Silva");
        tutor.setEmail("joao@email.com");
        
        String toString = tutor.toString();
        assertNotNull(toString);
        assertTrue(toString.contains("João Silva"));
        assertTrue(toString.contains("joao@email.com"));
    }

    @Test
    void testDefaultRole() {
        Tutor tutor = new Tutor();
        assertEquals("USER", tutor.getRole());
    }

    @Test
    void testTutorWithPets() {
        Tutor tutor = new Tutor();
        List<Pet> pets = new ArrayList<>();
        Pet pet = new Pet();
        pet.setNome("Rex");
        pets.add(pet);
        
        tutor.setPets(pets);
        
        assertNotNull(tutor.getPets());
        assertEquals(1, tutor.getPets().size());
        assertEquals("Rex", tutor.getPets().get(0).getNome());
    }

    @Test
    void testSettersAndGetters() {
        Tutor tutor = new Tutor();
        tutor.setId(5L);
        tutor.setNome("Maria");
        tutor.setEmail("maria@gmail.com");
        tutor.setSenha("123");
        tutor.setRole("ADMIN");

        assertEquals(5L, tutor.getId());
        assertEquals("Maria", tutor.getNome());
        assertEquals("maria@gmail.com", tutor.getEmail());
        assertEquals("123", tutor.getSenha());
        assertEquals("ADMIN", tutor.getRole());
    }

    @Test
    void testAllArgsConstructorCoverage() {
        Tutor tutor = new Tutor(10L, "José", "jo@jo.com", "senha", "USER", new ArrayList<>());
        assertEquals(10L, tutor.getId());
        assertEquals("José", tutor.getNome());
    }

    @Test
    void testEqualsAndHashCodeCoverage() {
        Tutor t1 = new Tutor(1L, "T1", "t1@email", "s", "U", null);
        Tutor t2 = new Tutor(1L, "T1", "t1@email", "s", "U", null);
        Tutor t3 = new Tutor(2L, "T3", "t3@email", "s", "U", null);

        assertEquals(t1, t2);
        assertNotEquals(t1, t3);
        assertEquals(t1.hashCode(), t2.hashCode());
        assertNotEquals(t1.hashCode(), t3.hashCode());
    }
}
