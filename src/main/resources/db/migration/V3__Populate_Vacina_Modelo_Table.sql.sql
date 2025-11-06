-- ========================================
-- VACINAS ESSENCIAIS PARA CÃES
-- ========================================
INSERT INTO vacina_modelo (nome, especie, tipo, descricao) VALUES
                                                               ('Cinomose (CDV)', 'Cachorro', 'ESSENCIAL', 'Protege contra cinomose, doença viral altamente contagiosa e letal. Geralmente incluída em vacinas V8/V10.'),
                                                               ('Parvovirose (CPV-2)', 'Cachorro', 'ESSENCIAL', 'Protege contra parvovirose canina, doença viral grave que afeta o sistema digestivo. Incluída em vacinas V8/V10.'),
                                                               ('Hepatite Infecciosa (CAV-2)', 'Cachorro', 'ESSENCIAL', 'Protege contra hepatite infecciosa canina (adenovírus tipo 1 e 2). Incluída em vacinas V8/V10.'),
                                                               ('Raiva', 'Cachorro', 'ESSENCIAL', 'Vacina antirrábica obrigatória por lei. Protege contra raiva, doença zoonótica fatal.'),
                                                               ('V8 Polivalente', 'Cachorro', 'ESSENCIAL', 'Vacina múltipla que protege contra cinomose, parvovirose, hepatite infecciosa, adenovírus tipo 2, parainfluenza, coronavirose e leptospirose (2 sorovares).'),
                                                               ('V10 Polivalente', 'Cachorro', 'ESSENCIAL', 'Vacina múltipla que protege contra cinomose, parvovirose, hepatite infecciosa, adenovírus tipo 2, parainfluenza, coronavirose e leptospirose (4 sorovares).');

-- ========================================
-- VACINAS NÃO ESSENCIAIS PARA CÃES
-- ========================================
INSERT INTO vacina_modelo (nome, especie, tipo, descricao) VALUES
                                                               ('Leptospirose', 'Cachorro', 'NAO_ESSENCIAL', 'Recomendada para cães em áreas endêmicas ou com risco de exposição a água contaminada e roedores. Sorogrupos: Icterohaemorrhagiae, Canicola.'),
                                                               ('Tosse dos Canis (Bordetella + Parainfluenza)', 'Cachorro', 'NAO_ESSENCIAL', 'Recomendada para cães em ambientes coletivos (canis, parques, pet shops). Pode ser intranasal ou injetável.'),
                                                               ('Leishmaniose Visceral (Leish-Tec)', 'Cachorro', 'NAO_ESSENCIAL', 'Disponível no Brasil para áreas endêmicas. Requer teste negativo antes da vacinação. Reforço anual.'),
                                                               ('Influenza Canina (H3N8/H3N2)', 'Cachorro', 'NAO_ESSENCIAL', 'Disponibilidade limitada no Brasil. Recomendada para cães em risco elevado.'),
                                                               ('Giárdia', 'Cachorro', 'NAO_ESSENCIAL', 'Eficácia controversa. Não amplamente recomendada pela WSAVA.');

-- ========================================
-- VACINAS ESSENCIAIS PARA GATOS
-- ========================================
INSERT INTO vacina_modelo (nome, especie, tipo, descricao) VALUES
                                                               ('Panleucopenia Felina (FPV)', 'Gato', 'ESSENCIAL', 'Protege contra panleucopenia felina, doença viral grave. Incluída em vacinas V3/V4/V5.'),
                                                               ('Calicivirose Felina (FCV)', 'Gato', 'ESSENCIAL', 'Protege contra calicivírus felino, causador de infecções respiratórias. Incluída em vacinas V3/V4/V5.'),
                                                               ('Rinotraqueíte Viral Felina (FHV-1)', 'Gato', 'ESSENCIAL', 'Protege contra herpesvírus felino tipo 1, causador de infecções respiratórias. Incluída em vacinas V3/V4/V5.'),
                                                               ('Raiva', 'Gato', 'ESSENCIAL', 'Vacina antirrábica obrigatória. Protege contra raiva, doença zoonótica fatal.'),
                                                               ('V3 Felina (Tríplice)', 'Gato', 'ESSENCIAL', 'Vacina múltipla que protege contra panleucopenia, calicivirose e rinotraqueíte.'),
                                                               ('V4 Felina (Quádrupla)', 'Gato', 'ESSENCIAL', 'Vacina múltipla que protege contra panleucopenia, calicivirose, rinotraqueíte e clamidiose.'),
                                                               ('V5 Felina (Quíntupla)', 'Gato', 'ESSENCIAL', 'Vacina múltipla que protege contra panleucopenia, calicivirose, rinotraqueíte, clamidiose e leucemia felina.');

-- ========================================
-- VACINAS NÃO ESSENCIAIS PARA GATOS
-- ========================================
INSERT INTO vacina_modelo (nome, especie, tipo, descricao) VALUES
                                                               ('Leucemia Felina (FeLV)', 'Gato', 'NAO_ESSENCIAL', 'Recomendada para gatos com acesso externo ou contato com gatos de status desconhecido. Requer teste negativo antes da vacinação.'),
                                                               ('Clamidiose Felina (Chlamydia felis)', 'Gato', 'NAO_ESSENCIAL', 'Recomendada para ambientes com múltiplos gatos ou histórico de surtos. Incluída na V4/V5.'),
                                                               ('Bordetella bronchiseptica', 'Gato', 'NAO_ESSENCIAL', 'Recomendada para gatos em ambientes de alto risco como gatils ou abrigos.');