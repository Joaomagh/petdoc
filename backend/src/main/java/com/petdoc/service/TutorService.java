package com.petdoc.service;

import com.petdoc.dto.web.TutorCadastroDTO;
import com.petdoc.model.Tutor;
import com.petdoc.repository.TutorRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TutorService {

    private final TutorRepository tutorRepository;
    private final PasswordEncoder passwordEncoder;

    public TutorService(TutorRepository tutorRepository, PasswordEncoder passwordEncoder) {
        this.tutorRepository = tutorRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Tutor cadastrar(TutorCadastroDTO dto) {
        // 1) Verificar se o e-mail já existe no banco
        if (tutorRepository.findByEmail(dto.email()).isPresent()) {
            throw new RuntimeException("E-mail já cadastrado no sistema.");
        }

        // 2) Criptografa a senha recebida
        var senhaCriptografada = passwordEncoder.encode(dto.senha());

        // Cria a nova entidade Tutor
        Tutor novoTutor = new Tutor();
        novoTutor.setNome(dto.nome());
        novoTutor.setEmail(dto.email());
        novoTutor.setSenha(senhaCriptografada); // Salva a senha JÁ CRIPTOGRAFADA

        return tutorRepository.save(novoTutor);
    }

    /**
     * Busca um tutor por e-mail
     */
    public Tutor buscarTutorPorEmail(String email) {
        return tutorRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Tutor não encontrado"));
    }
}