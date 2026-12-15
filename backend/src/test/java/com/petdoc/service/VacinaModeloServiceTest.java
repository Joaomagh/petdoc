package com.petdoc.service;

import com.petdoc.model.VacinaModelo;
import com.petdoc.repository.VacinaModeloRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VacinaModeloServiceTest {

    @Mock
    private VacinaModeloRepository vacinaModeloRepository;

    private VacinaModeloService vacinaModeloService;

    @BeforeEach
    void setUp() {
        vacinaModeloService = new VacinaModeloService(vacinaModeloRepository);
    }

    @Test
    void testListarPorEspecie_Cachorro() {
        List<VacinaModelo> modelos = new ArrayList<>();
        VacinaModelo modelo1 = new VacinaModelo();
        modelo1.setId(1L);
        modelo1.setNome("V10");
        modelo1.setEspecie("Cachorro");
        modelo1.setTipo("ESSENCIAL");
        modelos.add(modelo1);

        VacinaModelo modelo2 = new VacinaModelo();
        modelo2.setId(2L);
        modelo2.setNome("Raiva");
        modelo2.setEspecie("Cachorro");
        modelo2.setTipo("ESSENCIAL");
        modelos.add(modelo2);

        when(vacinaModeloRepository.findByEspecieOrderByTipoAscNomeAsc("Cachorro"))
                .thenReturn(modelos);

        List<VacinaModelo> resultado = vacinaModeloService.listarPorEspecie("Cachorro");

        assertNotNull(resultado);
        assertEquals(2, resultado.size());
        assertEquals("V10", resultado.get(0).getNome());
        assertEquals("Raiva", resultado.get(1).getNome());
    }

    @Test
    void testListarPorEspecie_Gato() {
        List<VacinaModelo> modelos = new ArrayList<>();
        VacinaModelo modelo = new VacinaModelo();
        modelo.setId(1L);
        modelo.setNome("V4 Felina");
        modelo.setEspecie("Gato");
        modelo.setTipo("ESSENCIAL");
        modelos.add(modelo);

        when(vacinaModeloRepository.findByEspecieOrderByTipoAscNomeAsc("Gato"))
                .thenReturn(modelos);

        List<VacinaModelo> resultado = vacinaModeloService.listarPorEspecie("Gato");

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals("V4 Felina", resultado.get(0).getNome());
    }

    @Test
    void testListarPorEspecie_Vazia() {
        when(vacinaModeloRepository.findByEspecieOrderByTipoAscNomeAsc("Ave"))
                .thenReturn(new ArrayList<>());

        List<VacinaModelo> resultado = vacinaModeloService.listarPorEspecie("Ave");

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());
    }

    @Test
    void testBuscarPorId_Success() {
        VacinaModelo modelo = new VacinaModelo();
        modelo.setId(1L);
        modelo.setNome("V10");

        when(vacinaModeloRepository.findById(1L)).thenReturn(Optional.of(modelo));

        VacinaModelo resultado = vacinaModeloService.buscarPorId(1L);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        assertEquals("V10", resultado.getNome());
    }

    @Test
    void testBuscarPorId_NotFound() {
        when(vacinaModeloRepository.findById(999L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            vacinaModeloService.buscarPorId(999L);
        });

        assertTrue(exception.getMessage().contains("não encontrada"));
    }
}
