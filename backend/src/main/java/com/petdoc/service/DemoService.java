package com.petdoc.service;

import com.petdoc.model.Pet;
import com.petdoc.model.Tutor;
import com.petdoc.model.Vacina;
import com.petdoc.model.VacinaModelo;
import com.petdoc.repository.PetRepository;
import com.petdoc.repository.TutorRepository;
import com.petdoc.repository.VacinaModeloRepository;
import com.petdoc.repository.VacinaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Contas de demonstração ("Entrar como visitante").
 *
 * <p>Cada visitante ganha uma conta própria, já com pets e vacinas em situações
 * diferentes (em dia, perto do reforço e atrasada), para explorar o app sem
 * cadastro e sem ver dados de outras pessoas. As contas são marcadas como demo,
 * não recebem e-mails de lembrete e são apagadas depois de {@code validade-horas}.</p>
 */
@Service
public class DemoService {

    /** Domínio reservado (RFC 2606): nenhum e-mail para ele é entregue. */
    public static final String DOMINIO_EMAIL = "demo.petdoc.invalid";

    private static final Logger log = LoggerFactory.getLogger(DemoService.class);

    private final TutorRepository tutorRepository;
    private final PetRepository petRepository;
    private final VacinaRepository vacinaRepository;
    private final VacinaModeloRepository vacinaModeloRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${petdoc.demo.habilitada:true}")
    boolean habilitada = true;

    @Value("${petdoc.demo.validade-horas:24}")
    long validadeHoras = 24;

    @Value("${petdoc.demo.max-contas:500}")
    long maxContas = 500;

    public DemoService(TutorRepository tutorRepository,
                       PetRepository petRepository,
                       VacinaRepository vacinaRepository,
                       VacinaModeloRepository vacinaModeloRepository,
                       PasswordEncoder passwordEncoder) {
        this.tutorRepository = tutorRepository;
        this.petRepository = petRepository;
        this.vacinaRepository = vacinaRepository;
        this.vacinaModeloRepository = vacinaModeloRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public boolean isHabilitada() {
        return habilitada;
    }

    /**
     * Cria uma conta de visitante com dados de exemplo.
     *
     * @throws DemoIndisponivelException se a demo estiver desligada ou o limite de contas ativas for atingido
     */
    @Transactional
    public Tutor criarContaDemo() {
        if (!habilitada) {
            throw new DemoIndisponivelException("A demonstração está desativada neste ambiente.");
        }
        if (tutorRepository.countByDemoTrue() >= maxContas) {
            limparContasExpiradas();
            if (tutorRepository.countByDemoTrue() >= maxContas) {
                throw new DemoIndisponivelException(
                        "Muitas pessoas testando agora. Tente de novo em alguns minutos ou crie sua conta.");
            }
        }

        Tutor tutor = new Tutor();
        tutor.setNome("Visitante");
        tutor.setEmail("visitante-" + UUID.randomUUID().toString().substring(0, 8) + "@" + DOMINIO_EMAIL);
        // Senha aleatória e descartada: a conta só é acessada pela sessão criada agora.
        tutor.setSenha(passwordEncoder.encode(UUID.randomUUID().toString()));
        tutor.setRole("USER");
        tutor.setDemo(true);
        tutor = tutorRepository.save(tutor);

        criarDadosDeExemplo(tutor, LocalDate.now());
        log.info("Conta demo criada: id={}", tutor.getId());
        return tutor;
    }

    /** Apaga as contas demo mais antigas que a validade, com seus pets e vacinas. */
    @Scheduled(cron = "${petdoc.demo.limpeza-cron:0 0 * * * *}")
    @Transactional
    public int limparContasExpiradas() {
        List<Long> ids = tutorRepository.findIdsDemoCriadosAntes(LocalDateTime.now().minusHours(validadeHoras));
        if (ids.isEmpty()) {
            return 0;
        }
        vacinaRepository.deleteByTutorIdIn(ids);
        petRepository.deleteByTutorIdIn(ids);
        tutorRepository.deleteByIdIn(ids);
        log.info("Contas demo expiradas removidas: {}", ids.size());
        return ids.size();
    }

    /**
     * Três pets com histórico variado. As datas são relativas a {@code hoje}, então a
     * demo sempre mostra uma vacina atrasada, reforços chegando e doses em dia.
     */
    void criarDadosDeExemplo(Tutor tutor, LocalDate hoje) {
        Pet thor = pet(tutor, "Thor", "Cachorro", "Golden Retriever", hoje.minusYears(3).minusMonths(2));
        vacina(thor, "V10 Polivalente", hoje.minusDays(400), hoje.minusDays(35), "VX-2291");
        vacina(thor, "V10 Polivalente", hoje.minusDays(35), hoje.plusDays(330), "VX-3107");
        vacina(thor, "Raiva", hoje.minusDays(350), hoje.plusDays(15), "RB-1180");
        vacina(thor, "Giárdia", hoje.minusDays(200), hoje.minusDays(20), "GD-0457");

        Pet mia = pet(tutor, "Mia", "Gato", "Siamês", hoje.minusYears(1).minusMonths(4));
        vacina(mia, "V4 Felina (Quádrupla)", hoje.minusDays(60), hoje.plusDays(305), "FL-7720");
        vacina(mia, "Raiva", hoje.minusDays(30), hoje.plusDays(335), "RB-1342");
        vacina(mia, "Leucemia Felina (FeLV)", hoje.minusDays(90), hoje.plusDays(275), null);

        Pet pacoca = pet(tutor, "Paçoca", "Cachorro", "Vira-lata (SRD)", hoje.minusMonths(4));
        vacina(pacoca, "V10 Polivalente", hoje.minusDays(50), hoje.minusDays(25), "VX-3001");
        vacina(pacoca, "V10 Polivalente", hoje.minusDays(25), hoje.plusDays(3), "VX-3150");
    }

    private Pet pet(Tutor tutor, String nome, String especie, String raca, LocalDate nascimento) {
        Pet pet = new Pet();
        pet.setNome(nome);
        pet.setEspecie(especie);
        pet.setRaca(raca);
        pet.setDataNascimento(nascimento);
        pet.setTutor(tutor);
        return petRepository.save(pet);
    }

    private void vacina(Pet pet, String nomeModelo, LocalDate aplicacao, LocalDate reforco, String lote) {
        Vacina vacina = new Vacina();
        vacina.setPet(pet);
        vacina.setDataAplicacao(aplicacao);
        vacina.setDataReforco(reforco);
        vacina.setLote(lote);
        buscarModelo(pet.getEspecie(), nomeModelo).ifPresentOrElse(
                vacina::setVacinaModelo,
                () -> vacina.setNomeCustomizado(nomeModelo));
        vacinaRepository.save(vacina);
    }

    private Optional<VacinaModelo> buscarModelo(String especie, String nome) {
        return vacinaModeloRepository.findByEspecieOrderByTipoAscNomeAsc(especie).stream()
                .filter(modelo -> modelo.getNome().equals(nome))
                .findFirst();
    }

    /** A demo está desligada ou lotada. */
    public static class DemoIndisponivelException extends RuntimeException {
        public DemoIndisponivelException(String mensagem) {
            super(mensagem);
        }
    }
}
