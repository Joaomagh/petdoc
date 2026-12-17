# 🐾 PetDoc — carteira de vacinação digital para pets

[![CI](https://github.com/Joaomagh/petdoc/actions/workflows/ci.yml/badge.svg)](https://github.com/Joaomagh/petdoc/actions/workflows/ci.yml)
![Java 21](https://img.shields.io/badge/Java-21-orange)
![Spring Boot 3.3](https://img.shields.io/badge/Spring%20Boot-3.3-6db33f)
![Angular 22](https://img.shields.io/badge/Angular-22-dd0031)
![PostgreSQL 16](https://img.shields.io/badge/PostgreSQL-16-336791)

O **PetDoc** ajuda tutores a manter a vacinação de cães e gatos em dia: cadastre seus pets, registre as doses aplicadas, acompanhe o que está próximo de vencer e receba lembretes por e-mail antes do reforço. A carteira de vacinação pode ser baixada em PDF.

> 🚀 **Demo no ar:** **[petdoc.138-2-243-253.sslip.io](https://petdoc.138-2-243-253.sslip.io)** (Oracle Cloud). Para explorar sem criar conta, clique em **"Testar sem cadastro"**: você ganha uma conta de demonstração com pets e vacinas de exemplo, apagada automaticamente em 24h.

## Funcionalidades

- Cadastro e login de tutores (sessão segura com Spring Security)
- Cadastro de pets (cão ou gato, raça, data de nascimento)
- Registro de vacinas com catálogo de vacinas essenciais e não essenciais
- Controle de reforços: doses em dia, próximas do vencimento e atrasadas
- Dashboard com indicadores e próximos reforços
- Lembretes automáticos por e-mail (15, 7, 1 dia antes e no dia)
- Carteira digital de vacinação em PDF
- Perfil do tutor e central de ajuda
- Conta de demonstração: cada visitante ganha uma conta própria com dados de exemplo (vacina atrasada, reforços agendados e histórico), sem e-mails e com limpeza automática

## Prints

![Fluxo: landing, conta demo, painel e histórico do pet](docs/prints/fluxo.gif)

| Landing | Painel |
|---|---|
| ![Landing](docs/prints/landing.png) | ![Painel com indicadores e pets](docs/prints/dashboard.png) |

| Histórico de vacinas do pet | Celular |
|---|---|
| ![Histórico de vacinas do Thor](docs/prints/historico-pet.png) | <img src="docs/prints/dashboard-mobile.png" alt="Painel no celular" width="260"> |

_Capturas da [demo no ar](https://petdoc.138-2-243-253.sslip.io), usando a conta de demonstração._

## Stack

| Camada | Tecnologias |
| --- | --- |
| **Backend** | Java 21, Spring Boot 3.3, Spring Security (sessão), Spring Data JPA, Flyway, PostgreSQL, Spring Mail, OpenHTMLtoPDF, springdoc (Swagger), JaCoCo |
| **Frontend** | Angular 22 (standalone, signals, zoneless), Tailwind CSS 4, ícones [Lucide](https://lucide.dev) (ISC), fonte Plus Jakarta Sans, Vitest |
| **Infra** | Docker (multi-stage), Docker Compose, Caddy compartilhado (HTTPS automático), Oracle Cloud (VM Ampere A1), GitHub Actions |

### Arquitetura

```
petdoc/
├── backend/    API REST Spring Boot (/api/**). Em produção também serve o build do Angular
├── frontend/   SPA Angular (em dev roda no :4200 com proxy para o :8080)
├── deploy/     script de deploy e bloco do Caddy de entrada
├── Dockerfile  build do front + back numa única imagem
└── docker-compose.yml / docker-compose.prod.yml
```

Em produção o Angular é compilado e empacotado dentro do jar do Spring Boot: front e API ficam na mesma origem, sem CORS. O Caddy de entrada do servidor faz o HTTPS na frente.

## Como rodar localmente

**Pré-requisitos:** Java 21, Node 22+ e Docker (para o Postgres). Sem Docker, use um PostgreSQL local e ajuste `DB_PORT`/credenciais no `.env`.

```bash
# 1. Variáveis de ambiente (o Spring lê o .env da raiz automaticamente)
cp .env.example .env

# 2. Banco de dados (Postgres na porta 5434)
docker compose up -d

# 3. Backend em http://localhost:8080
cd backend
./mvnw spring-boot:run

# 4. Frontend em http://localhost:4200 (em outro terminal)
cd frontend
npm ci
npm start
```

As migrations do Flyway criam o schema na primeira subida. Para testar os e-mails de lembrete sem enviar nada de verdade, suba o Mailpit com `docker compose --profile mail up -d`, descomente as linhas `MAIL_*` do `.env` e abra http://localhost:8025.

A documentação da API (Swagger) fica em http://localhost:8080/swagger-ui.html, acessível para usuários ADMIN.

### Testes

```bash
cd backend && ./mvnw verify          # testes + cobertura mínima (JaCoCo)
cd frontend && npx ng test --watch=false
```

**Ponta a ponta (Playwright):** a pasta `e2e/` testa o app completo no navegador: conta demo, histórico e carteira em PDF, cadastro de tutor → pet → vacina, login inválido, rota protegida e 404 (desktop e celular). Na CI, o job **E2E** sobe a imagem Docker com um Postgres e roda tudo a cada PR. Para rodar com o app em `localhost:8080`:

```bash
cd e2e && npm ci && npx playwright install chromium
npx playwright test                  # ou E2E_BASE_URL=https://... para outro endereço
```

### Variáveis de ambiente

| Variável | Padrão | Descrição |
| --- | --- | --- |
| `POSTGRES_DB` / `POSTGRES_USER` / `POSTGRES_PASSWORD` | `petdoc_db` / `petdoc_user` / — | Banco de dados |
| `DB_HOST` / `DB_PORT` ou `DB_URL` | `localhost` / `5432` | Onde está o Postgres |
| `SPRING_PROFILES_ACTIVE` | `dev` | `dev` ou `prod` |
| `APP_URL` | `http://localhost:4200` | URL pública (usada nos links dos e-mails) |
| `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `MAIL_SENDER` | SendGrid | SMTP dos lembretes |
| `LEMBRETES_CRON` | `0 0 8 * * *` | Quando os lembretes rodam |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:4200` | Origens liberadas no CORS |
| `DEMO_HABILITADA` / `DEMO_VALIDADE_HORAS` / `DEMO_MAX_CONTAS` / `DEMO_MAX_POR_IP_HORA` | `true` / `24` / `500` / `5` | Conta de demonstração: liga/desliga, quanto tempo dura, limite de contas ativas e de contas criadas por IP a cada hora |

## Deploy (Oracle Cloud)

O PetDoc roda numa VM **Ampere A1 (ARM) do Oracle Cloud Free Tier**, que fica sempre ligada, sem o "sono" de planos gratuitos de PaaS. A VM é compartilhada com outros projetos:

- um **Caddy de entrada** em `/opt/borda` atende as portas 80/443, separa os projetos pelo domínio e cuida do HTTPS;
- cada projeto fica em `/opt/<projeto>` com o próprio Docker Compose, ligado à rede externa `borda` e **sem publicar portas**;
- o backup diário inclui os bancos com o label `backup.postgres: "true"`.

O `docker-compose.prod.yml` sobe o Postgres (256 MB) e o app (768 MB), que entra na rede `borda` com o alias `petdoc-web`.

### Primeira subida (na VM, via SSH)

```bash
sudo mkdir -p /opt/petdoc && sudo chown ubuntu:ubuntu /opt/petdoc
git clone https://github.com/Joaomagh/petdoc.git /opt/petdoc
cd /opt/petdoc
cp .env.production.example .env.production
sed -i "s|^POSTGRES_PASSWORD=.*|POSTGRES_PASSWORD=$(openssl rand -hex 24)|" .env.production
chmod 600 .env.production      # revise DOMAIN e MAIL_* antes de subir
docker compose --env-file .env.production -f docker-compose.prod.yml up -d --build
```

Depois, cole o bloco de [`deploy/borda.Caddyfile`](deploy/borda.Caddyfile) no fim de `/opt/borda/Caddyfile`, valide e recarregue a borda. O `reload` aplica a mudança sem derrubar os outros sites e recusa um Caddyfile com erro (troque `caddy` pelo nome do serviço no compose da borda, se for outro):

```bash
cd /opt/borda
docker compose exec caddy caddy validate --config /etc/caddy/Caddyfile
docker compose exec caddy caddy reload --config /etc/caddy/Caddyfile
```

O app responde em `https://<DOMAIN>` e a saúde em `https://<DOMAIN>/actuator/health`.

### Deploy automático

A cada merge na `main` com o CI verde, o workflow **Deploy** entra na VM por SSH, roda [`deploy/deploy.sh`](deploy/deploy.sh) (atualiza o código em `/opt/petdoc`, reconstrói a imagem, recria os containers e limpa o cache de build antigo) e confere se `/actuator/health` responde `UP`. Também dá para disparar à mão pela aba *Actions*.

Configuração em *Settings → Secrets and variables → Actions*:

- secrets `OCI_HOST`, `OCI_USER` (`ubuntu`) e `OCI_SSH_KEY`;
- variables `DEPLOY_ENABLED=true` e `APP_URL=https://<DOMAIN>`.

A `OCI_SSH_KEY` é uma chave **só de deploy**, sem uso pessoal. Na VM ela fica travada em `authorized_keys` com `command="bash /opt/petdoc/deploy/deploy.sh",no-pty,...`: mesmo que vaze, só consegue rodar o deploy. Para atualizar à mão, rode o mesmo script na VM.

> A conta é Pay As You Go: os recursos Always Free continuam gratuitos, mas mantenha o alerta de orçamento (Billing → Budgets) e não crie máquinas além do limite grátis.

## Próximos passos

- [x] Prints e GIF do fluxo principal
- [x] Ligar o deploy automático pelo GitHub Actions
- [x] Testes end-to-end com Playwright no CI
- [ ] Domínio próprio no lugar do sslip.io
- [ ] Envio real dos lembretes por e-mail em produção (SendGrid)

## Créditos

O PetDoc nasceu como projeto em equipe no repositório [bmatox/petdoc-app](https://github.com/bmatox/petdoc-app), com Vue.js no frontend. Este repositório mantém todo o histórico de commits do time e continua o projeto com um frontend novo em Angular e deploy na Oracle Cloud, com autorização dos integrantes.

**Equipe original:** Bruno Matos ([@bmatox](https://github.com/bmatox)), João Pedro Rego Magalhães ([@Joaomagh](https://github.com/Joaomagh)), Cauã Melo e Infernape333.

Imagens de pets herdadas do projeto original. Ícones: [Lucide](https://lucide.dev) (licença ISC).
