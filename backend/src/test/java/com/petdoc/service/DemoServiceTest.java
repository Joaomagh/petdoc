package com.petdoc.service;

import com.petdoc.TestMailConfig;
import com.petdoc.model.Pet;
import com.petdoc.model.Tutor;
import com.petdoc.model.Vacina;
import com.petdoc.repository.PetRepository;
import com.petdoc.repository.TutorRepository;
import com.petdoc.repository.VacinaRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@Import(TestMailConfig.class)
@Transactional
class DemoServiceTest {

    @Autowired
    private DemoService demoService;

    @Autowired
    private TutorRepository tutorRepository;

    @Autowired
    private PetRepository petRepository;

    @Autowired
    private VacinaRepository vacinaRepository;

    @Test
    void criarContaDemo_criaTutorDemoComPetsEVacinasDoCatalogo() {
        Tutor tutor = demoService.criarContaDemo();

        assertThat(tutor.isDemo()).isTrue();
        assertThat(tutor.getCriadoEm()).isNotNull();
        assertThat(tutor.getEmail()).endsWith("@" + DemoService.DOMINIO_EMAIL);

        List<Pet> pets = petRepository.findByTutorId(tutor.getId());
        assertThat(pets).extracting(Pet::getNome).containsExactlyInAnyOrder("Thor", "Mia", "Paçoca");

        List<Vacina> vacinas = vacinaRepository.findByTutorIdComPet(tutor.getId());
        assertThat(vacinas).hasSize(9);
        assertThat(vacinas).allSatisfy(v -> assertThat(v.getVacinaModelo())
                .as("vacina %s deveria vir do catálogo", v.getNomeVacinaCompleto())
                .isNotNull());
    }

    @Test
    void criarContaDemo_mostraVacinaAtrasadaEReforcoProximo() {
        Tutor tutor = demoService.criarContaDemo();
        LocalDate hoje = LocalDate.now();

        List<Vacina> vacinas = vacinaRepository.findByTutorIdComPet(tutor.getId());

        assertThat(vacinas).anySatisfy(v -> assertThat(v.getDataReforco()).isBefore(hoje));
        assertThat(vacinas).anySatisfy(v -> assertThat(v.getDataReforco()).isBetween(hoje, hoje.plusDays(30)));
    }

    @Test
    void criarContaDemo_falhaQuandoLimiteDeContasAtivasFoiAtingido() {
        ReflectionTestUtils.setField(demoService, "maxContas", 1L);
        try {
            demoService.criarContaDemo();

            assertThatThrownBy(() -> demoService.criarContaDemo())
                    .isInstanceOf(DemoService.DemoIndisponivelException.class);
        } finally {
            ReflectionTestUtils.setField(demoService, "maxContas", 500L);
        }
    }

    @Test
    void criarContaDemo_falhaQuandoDesabilitada() {
        ReflectionTestUtils.setField(demoService, "habilitada", false);
        try {
            assertThatThrownBy(() -> demoService.criarContaDemo())
                    .isInstanceOf(DemoService.DemoIndisponivelException.class);
        } finally {
            ReflectionTestUtils.setField(demoService, "habilitada", true);
        }
    }

    @Test
    void limparContasExpiradas_apagaSoContasDemoAntigasComSeusDados() {
        Tutor demoAntiga = salvarTutor("antiga@" + DemoService.DOMINIO_EMAIL, true, LocalDateTime.now().minusHours(30));
        Pet pet = salvarPet(demoAntiga);
        salvarVacina(pet, LocalDate.now().plusDays(7));
        Tutor demoRecente = salvarTutor("recente@" + DemoService.DOMINIO_EMAIL, true, LocalDateTime.now().minusHours(1));
        Tutor contaReal = salvarTutor("real@example.com", false, LocalDateTime.now().minusDays(400));

        int removidas = demoService.limparContasExpiradas();

        assertThat(removidas).isEqualTo(1);
        assertThat(tutorRepository.findById(demoAntiga.getId())).isEmpty();
        assertThat(petRepository.findByTutorId(demoAntiga.getId())).isEmpty();
        assertThat(tutorRepository.findById(demoRecente.getId())).isPresent();
        assertThat(tutorRepository.findById(contaReal.getId())).isPresent();
    }

    @Test
    void lembretes_ignoramContasDemo() {
        LocalDate alvo = LocalDate.now().plusDays(123);
        salvarVacina(salvarPet(salvarTutor("demo@" + DemoService.DOMINIO_EMAIL, true, null)), alvo);
        salvarVacina(salvarPet(salvarTutor("real@example.com", false, null)), alvo);

        List<Vacina> paraLembrar = vacinaRepository.findByDataReforcoComPetETutor(alvo);

        assertThat(paraLembrar).extracting(v -> v.getPet().getTutor().getEmail())
                .containsExactly("real@example.com");
    }

    private Tutor salvarTutor(String email, boolean demo, LocalDateTime criadoEm) {
        Tutor tutor = new Tutor();
        tutor.setNome("Teste");
        tutor.setEmail(email);
        tutor.setSenha("hash");
        tutor.setDemo(demo);
        tutor.setCriadoEm(criadoEm);
        return tutorRepository.save(tutor);
    }

    private Pet salvarPet(Tutor tutor) {
        Pet pet = new Pet();
        pet.setNome("Bidu");
        pet.setEspecie("Cachorro");
        pet.setTutor(tutor);
        return petRepository.save(pet);
    }

    private void salvarVacina(Pet pet, LocalDate reforco) {
        Vacina vacina = new Vacina();
        vacina.setPet(pet);
        vacina.setDataAplicacao(LocalDate.now().minusDays(300));
        vacina.setDataReforco(reforco);
        vacina.setNomeCustomizado("Vacina teste");
        vacinaRepository.save(vacina);
    }
}
