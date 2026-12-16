-- Tabela para armazenar os dados dos tutores (usuários)
CREATE TABLE tutor (
                       id BIGSERIAL PRIMARY KEY,
                       nome VARCHAR(100) NOT NULL,
                       email VARCHAR(100) NOT NULL UNIQUE,
                       senha VARCHAR(255) NOT NULL
);

-- Tabela para armazenar as raças de pets
CREATE TABLE raca (
                      id BIGSERIAL PRIMARY KEY,
                      nome VARCHAR(100) NOT NULL,
                      especie VARCHAR(50) NOT NULL
);

-- Tabela para armazenar os dados dos pets, com relacionamento para um tutor
CREATE TABLE pet (
                     id BIGSERIAL PRIMARY KEY,
                     nome VARCHAR(100) NOT NULL,
                     especie VARCHAR(50),
                     raca VARCHAR(50),
                     data_nascimento DATE,
                     tutor_id BIGINT NOT NULL,
                     CONSTRAINT fk_pet_tutor FOREIGN KEY (tutor_id) REFERENCES tutor(id)
);

-- Tabela de catálogo de vacinas (modelos)
CREATE TABLE vacina_modelo (
                               id BIGSERIAL PRIMARY KEY,
                               nome VARCHAR(200) NOT NULL,
                               especie VARCHAR(50) NOT NULL,
                               tipo VARCHAR(20) NOT NULL,
                               descricao TEXT
);

-- Tabela para armazenar os registros de vacinas, com relacionamento para um pet
-- Nota: não inclui a coluna nome_vacina (legado removido)
CREATE TABLE vacina (
                        id BIGSERIAL PRIMARY KEY,
                        data_aplicacao DATE NOT NULL,
                        data_reforco DATE,
                        lote VARCHAR(100),
                        nome_customizado VARCHAR(200),
                        vacina_modelo_id BIGINT,
                        pet_id BIGINT NOT NULL,
                        CONSTRAINT fk_vacina_pet FOREIGN KEY (pet_id) REFERENCES pet(id),
                        CONSTRAINT fk_vacina_vacina_modelo FOREIGN KEY (vacina_modelo_id) REFERENCES vacina_modelo(id)
);