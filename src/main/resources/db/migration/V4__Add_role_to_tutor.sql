-- Adiciona coluna role na tabela tutor para suporte a controle de acesso baseado em papéis
ALTER TABLE tutor ADD COLUMN role VARCHAR(20) NOT NULL DEFAULT 'USER';

-- Cria índice para melhorar performance de queries por role
CREATE INDEX idx_tutor_role ON tutor(role);

-- Comentários somente para documentação mesmo
COMMENT ON COLUMN tutor.role IS 'Role do usuário para controle de acesso. Valores possíveis: USER, ADMIN';