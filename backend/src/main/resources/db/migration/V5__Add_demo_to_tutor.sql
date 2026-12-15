-- Contas de demonstração ("Entrar como visitante"): marcadas como demo e apagadas
-- automaticamente depois de um tempo. criado_em também serve para auditoria básica.
ALTER TABLE tutor ADD COLUMN demo BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE tutor ADD COLUMN criado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP;

CREATE INDEX idx_tutor_demo_criado_em ON tutor(demo, criado_em);
