-- =========================================================
-- V4: Inserção de Dados de Teste para Pets e Vacinas
-- Garante a existência do tutor "João Pedro Rego Magalhães"
-- e associa 3 pets com vacinas de teste ao tutor encontrado.
-- =========================================================

WITH tutor_existente AS (
    SELECT id
    FROM tutor
    WHERE email = 'joaomagh@gmail.com'
),
     tutor_inserido AS (
         INSERT INTO tutor (nome, email, senha)
             SELECT 'João Pedro Rego Magalhães', 'joaomagh@gmail.com', '$2a$12$0W//OKU6zy9UNbPMbxR8PeREC9LAChsIAFIA/Xip/t.fLbD.rQtl.'
             WHERE NOT EXISTS (SELECT 1 FROM tutor_existente)
             RETURNING id
     ),
     tutor_destino AS (
         SELECT id FROM tutor_existente
         UNION ALL
         SELECT id FROM tutor_inserido
     ),
     pets_para_inserir AS (
         SELECT 'Rex' AS nome, 'Cachorro' AS especie, 'Labrador Retriever' AS raca, DATE '2022-08-20' AS data_nascimento
         UNION ALL
         SELECT 'Mia', 'Gato', 'Siamês', DATE '2023-01-10'
         UNION ALL
         SELECT 'Thor', 'Cachorro', 'Golden Retriever', DATE '2023-11-05'
     ),
     pets_existentes AS (
         SELECT id, nome
         FROM pet
         WHERE tutor_id = (SELECT id FROM tutor_destino LIMIT 1)
           AND nome IN (SELECT nome FROM pets_para_inserir)
     ),
     pets_criados AS (
         INSERT INTO pet (nome, especie, raca, data_nascimento, tutor_id)
             SELECT p.nome, p.especie, p.raca, p.data_nascimento, t.id
             FROM pets_para_inserir p
                      JOIN tutor_destino t ON TRUE
             WHERE NOT EXISTS (
                 SELECT 1
                 FROM pet pe
                 WHERE pe.tutor_id = t.id
                   AND pe.nome = p.nome
             )
             RETURNING id, nome
     ),
     pets_destino AS (
         SELECT id, nome FROM pets_existentes
         UNION ALL
         SELECT id, nome FROM pets_criados
     ),
     vacinas_para_inserir AS (
         SELECT 'Rex' AS pet_nome, 'V10 Polivalente (Puppy)' AS nome_vacina, DATE '2022-10-01' AS data_aplicacao, DATE '2022-10-22' AS data_reforco
         UNION ALL SELECT 'Rex', 'V10 Polivalente (Reforço 1)', DATE '2022-10-22', DATE '2022-11-12'
         UNION ALL SELECT 'Rex', 'V10 Polivalente (Reforço 2)', DATE '2022-11-12', DATE '2023-11-12'
         UNION ALL SELECT 'Rex', 'Antirrábica', DATE '2022-12-15', DATE '2023-12-15'
         UNION ALL SELECT 'Rex', 'Giárdia (Dose 1)', DATE '2023-01-10', DATE '2023-01-31'
         UNION ALL SELECT 'Mia', 'V4 Felina (Puppy)', DATE '2023-03-01', DATE '2023-03-22'
         UNION ALL SELECT 'Mia', 'V4 Felina (Reforço)', DATE '2023-03-22', DATE '2024-03-22'
         UNION ALL SELECT 'Mia', 'Antirrábica', DATE '2023-04-15', DATE '2024-04-15'
         UNION ALL SELECT 'Mia', 'Leucemia Felina (FeLV) - Dose 1', DATE '2023-05-10', DATE '2023-06-01'
         UNION ALL SELECT 'Mia', 'Leucemia Felina (FeLV) - Dose 2', DATE '2023-06-01', DATE '2024-06-01'
         UNION ALL SELECT 'Thor', 'V10 Polivalente (Puppy)', DATE '2024-01-05', DATE '2024-01-26'
         UNION ALL SELECT 'Thor', 'V10 Polivalente (Reforço 1)', DATE '2024-01-26', DATE '2024-02-16'
         UNION ALL SELECT 'Thor', 'V10 Polivalente (Reforço 2)', DATE '2024-02-16', DATE '2025-02-16'
         UNION ALL SELECT 'Thor', 'Antirrábica', DATE '2024-03-10', DATE '2025-03-10'
         UNION ALL SELECT 'Thor', 'Tosse dos Canis (Intranasal)', DATE '2024-04-01', DATE '2025-04-01'
     ),
     vacinas_inseridas AS (
         INSERT INTO vacina (nome_vacina, data_aplicacao, data_reforco, pet_id)
             SELECT v.nome_vacina, v.data_aplicacao, v.data_reforco, p.id
             FROM vacinas_para_inserir v
                      JOIN pets_destino p ON p.nome = v.pet_nome
             WHERE NOT EXISTS (
                 SELECT 1
                 FROM vacina va
                 WHERE va.pet_id = p.id
                   AND va.nome_vacina = v.nome_vacina
                   AND va.data_aplicacao = v.data_aplicacao
             )
             RETURNING id
     )
SELECT COUNT(*) FROM vacinas_inseridas;