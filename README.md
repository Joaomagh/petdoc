# 🐾 PetDoc — carteira de vacinação digital para pets

[![CI](https://github.com/Joaomagh/petdoc/actions/workflows/ci.yml/badge.svg)](https://github.com/Joaomagh/petdoc/actions/workflows/ci.yml)
![Java 21](https://img.shields.io/badge/Java-21-orange)
![Spring Boot 3.3](https://img.shields.io/badge/Spring%20Boot-3.3-6db33f)
![Angular 22](https://img.shields.io/badge/Angular-22-dd0031)
![PostgreSQL 16](https://img.shields.io/badge/PostgreSQL-16-336791)

O **PetDoc** ajuda tutores a manter a vacinação de cães e gatos em dia: cadastre seus pets, registre as doses aplicadas, acompanhe o que está próximo de vencer e receba lembretes por e-mail antes do reforço. A carteira de vacinação pode ser baixada em PDF.

> 🚀 **Deploy:** _em breve_ (Oracle Cloud). Para explorar sem criar conta, use **"Testar sem cadastro"**: uma conta de demonstração com pets e vacinas de exemplo, apagada automaticamente em 24h.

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

> _Adicionar capturas da landing, do dashboard e do histórico de vacinas do pet em `docs/prints/`._

## Stack

| Camada | Tecnologias |
| --- | --- |
| **Backend** | Java 21, Spring Boot 3.3, Spring Security (sessão), Spring Data JPA, Flyway, PostgreSQL, Spring Mail, OpenHTMLtoPDF, springdoc (Swagger), JaCoCo |
| **Frontend** | Angular 22 (standalone, signals, zoneless), Tailwind CSS 4, ícones [Lucide](https://lucide.dev) (ISC), fonte Plus Jakarta Sans, Vitest |
| **Infra** | Docker (multi-stage), Docker Compose, Caddy (HTTPS automático), Oracle Cloud (VM Ampere A1), GitHub Actions |

### Arquitetura

```
petdoc/
├── backend/    API REST Spring Boot (/api/**). Em produção também serve o build do Angular
├── frontend/   SPA Angular (em dev roda no :4200 com proxy para o :8080)
├── deploy/     Caddyfile e scripts da VM
├── Dockerfile  build do front + back numa única imagem
└── docker-compose.yml / docker-compose.prod.yml
```

Em produção o Angular é compilado e empacotado dentro do jar do Spring Boot: front e API ficam na mesma origem, sem CORS. O Caddy faz o HTTPS na frente.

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

O deploy roda numa VM **Ampere A1 (ARM) do Oracle Cloud Free Tier**, que fica sempre ligada, sem o "sono" de planos gratuitos de PaaS. Na VM tudo sobe com Docker Compose: Postgres, app e Caddy.

1. **Crie a VM:** Compute → Instances → Create, imagem **Ubuntu 24.04**, shape **VM.Standard.A1.Flex** (ex.: 2 OCPUs / 12 GB). Guarde a chave SSH.
2. **Abra as portas:** na *Security List* da VCN, adicione regras de entrada TCP 80 e 443 (origem `0.0.0.0/0`).
3. **Prepare a VM** (uma vez, via SSH):
   ```bash
   curl -fsSL https://raw.githubusercontent.com/Joaomagh/petdoc/main/deploy/setup-oracle.sh | bash
   ```
   O script instala o Docker, libera o firewall do Ubuntu, cria swap, clona o repositório e gera o `.env.production` com senha aleatória e `DOMAIN=<ip>.sslip.io` (HTTPS válido sem precisar comprar domínio).
4. **Suba a aplicação:**
   ```bash
   cd ~/petdoc && docker compose --env-file .env.production -f docker-compose.prod.yml up -d --build
   ```
5. **Deploy automático (opcional):** em *Settings → Secrets and variables → Actions* do GitHub, cadastre os secrets `OCI_HOST`, `OCI_USER` (`ubuntu`) e `OCI_SSH_KEY` (chave privada), e as variables `DEPLOY_ENABLED=true` e `APP_URL=https://<seu-domínio>`. A cada merge na `main` com o CI verde, o workflow **Deploy** atualiza a VM.

> Na conta Pay As You Go, os recursos Always Free continuam gratuitos. Vale criar um alerta de orçamento (Billing → Budgets) para ser avisado de qualquer cobrança.

## Créditos

O PetDoc nasceu como projeto em equipe no repositório [bmatox/petdoc-app](https://github.com/bmatox/petdoc-app), com Vue.js no frontend. Este repositório mantém todo o histórico de commits do time e continua o projeto com um frontend novo em Angular e deploy na Oracle Cloud, com autorização dos integrantes.

**Equipe original:** Bruno Matos ([@bmatox](https://github.com/bmatox)), João Pedro Rego Magalhães ([@Joaomagh](https://github.com/Joaomagh)), Cauã Melo e Infernape333.

Imagens de pets herdadas do projeto original. Ícones: [Lucide](https://lucide.dev) (licença ISC).
