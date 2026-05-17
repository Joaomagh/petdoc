# PetDoc - Carteira de Vacinação Digital para Pets

[![Status](https://img.shields.io/badge/status-em%20desenvolvimento-yellow)](https://github.com/bmatox/petdoc-app)
[![Java](https://img.shields.io/badge/Java-21-orange)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.0-brightgreen)](https://spring.io/projects/spring-boot)
[![Vue.js](https://img.shields.io/badge/Vue.js-3.5.13-42b883)](https://vuejs.org/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15-336791)](https://www.postgresql.org/)
[![Demo Online](https://img.shields.io/badge/Demo%20Online-blue)](https://6dfs8v3kpf.us-east-1.awsapprunner.com/login)

## 📋 Visão Geral

O **PetDoc** é uma aplicação web para gerenciamento de carteiras de vacinação de animais de estimação. A plataforma permite que tutores cadastrem seus pets, registrem vacinas aplicadas e recebam lembretes automáticos por e-mail sobre doses de reforço.

> Acesse a demonstração online: [https://6dfs8v3kpf.us-east-1.awsapprunner.com/login](https://6dfs8v3kpf.us-east-1.awsapprunner.com/login)

### O que o software faz hoje:
- Cadastro e autenticação de tutores (proprietários de pets)
- Gerenciamento de pets (cães e gatos) com informações detalhadas
- Registro de vacinas aplicadas com catálogo de vacinas essenciais e não-essenciais
- Lembretes automáticos de reforço de vacinas via e-mail
- Geração de carteira digital de vacinação em PDF
- Dashboard com KPIs (total de pets, vacinas aplicadas, vacinas vencidas, lembretes ativos)
- Central de ajuda integrada

---

## 🛠️ Stack Tecnológica

### Backend

| Tecnologia | Versão | Descrição |
|------------|--------|-----------|
| **Java** | 21 | Linguagem de programação |
| **Spring Boot** | 3.3.0 | Framework principal |
| **Spring Security** | 6.x | Autenticação baseada em sessão com CSRF |
| **Spring Data JPA** | - | Acesso a dados com Hibernate |
| **Flyway** | - | Migrações de banco de dados |
| **PostgreSQL** | 15 | Banco de dados relacional |
| **Lombok** | - | Redução de boilerplate |
| **Thymeleaf** | - | Templates HTML (shell para Vue.js) |
| **SpringDoc OpenAPI** | 2.5.0 | Documentação da API (Swagger UI) |
| **Spring Mail** | - | Envio de e-mails via SMTP (não usa SDK SendGrid) |
| **OpenHTMLToPDF** | 1.0.10 | Geração de PDFs (carteira digital) |
| **JaCoCo** | 0.8.11 | Cobertura de testes (mínimo 50%) |

### Frontend

| Tecnologia | Versão | Descrição |
|------------|--------|-----------|
| **Vue.js** | 3.5.13 | Framework JavaScript (via CDN) |
| **Font Awesome** | 6.5.2 | Biblioteca de ícones (via CDN) |
| **CSS3** | - | Estilização customizada |

### Infraestrutura

| Tecnologia | Descrição |
|------------|-----------|
| **AWS App Runner** | PaaS para execução da aplicação containerizada |
| **AWS RDS** | Banco de dados PostgreSQL gerenciado |
| **Docker** | Containerização do PostgreSQL (dev) e da aplicação (prod) |
| **GitHub Actions** | CI/CD (Maven CI + Deploy para AWS ECR) |
| **AWS ECR** | Registro de imagens Docker |

---

## 🏛️ Arquitetura de Solução

O PetDoc utiliza uma arquitetura **Monolito Modular com SPA embarcada**:

```
┌─────────────────────────────────────────────────────────────────────┐
│                        Navegador do Usuário                         │
├─────────────────────────────────────────────────────────────────────┤
│                                                                     │
│  ┌─────────────────┐     ┌─────────────────────────────────────┐   │
│  │ Web Controllers │────▶│ Templates HTML (Thymeleaf Shell)    │   │
│  │ (GET /login,    │     │ + Vue.js 3 Components (CDN)         │   │
│  │  /dashboard...) │     └─────────────────────────────────────┘   │
│  └─────────────────┘                     │                         │
│                                          │ HTTP/JSON               │
│                                          ▼                         │
│  ┌─────────────────────────────────────────────────────────────┐   │
│  │              REST Controllers (/api/**)                      │   │
│  │  • AuthApiController     • DashboardApiController           │   │
│  │  • PetApiController      • ProfileApiController             │   │
│  │  • RacaApiController                                        │   │
│  └─────────────────────────────────────────────────────────────┘   │
│                              │                                     │
│                              ▼                                     │
│  ┌─────────────────────────────────────────────────────────────┐   │
│  │                      Services                                │   │
│  │  • TutorService    • PetService      • VacinaService        │   │
│  │  • RacaService     • LembreteService • EmailService         │   │
│  │  • CarteiraDigitalService • VacinaModeloService             │   │
│  └─────────────────────────────────────────────────────────────┘   │
│                              │                                     │
│                              ▼                                     │
│  ┌─────────────────────────────────────────────────────────────┐   │
│  │                   Repositories (JPA)                         │   │
│  │  • TutorRepository  • PetRepository  • VacinaRepository     │   │
│  │  • RacaRepository   • VacinaModeloRepository                │   │
│  └─────────────────────────────────────────────────────────────┘   │
│                              │                                     │
│                              ▼                                     │
│  ┌─────────────────────────────────────────────────────────────┐   │
│  │                    PostgreSQL 15                             │   │
│  └─────────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────────┘
```

### Fluxo de Dados

1. **Requisição de Página**: Usuário acessa uma rota (ex: `/dashboard`)
2. **Web Controller**: Retorna template HTML contendo imports do Vue.js via CDN
3. **Carregamento Vue.js**: Browser carrega e monta os componentes Vue.js
4. **API Requests**: Componentes fazem chamadas `fetch()` para `/api/**`
5. **REST Controllers**: Processam requisições e retornam JSON
6. **Atualização UI**: Vue.js atualiza a interface reativamente

### Autenticação

- **Tipo**: Session-based com Spring Security
- **Proteção CSRF**: Habilitada (cookies HttpOnly desativado para leitura pelo JS)
- **Roles**: `ROLE_USER` (usuários normais) e `ROLE_ADMIN` (acesso ao Swagger)

---

## 📦 Entidades do Sistema

| Entidade | Descrição |
|----------|-----------|
| **Tutor** | Usuário do sistema (implementa `UserDetails` do Spring Security) |
| **Pet** | Animal de estimação (cão ou gato) pertencente a um tutor |
| **Vacina** | Registro de vacina aplicada a um pet |
| **VacinaModelo** | Catálogo de vacinas (essenciais e não-essenciais por espécie) |
| **Raca** | Catálogo de raças por espécie |

### Modelo de Dados

```
Tutor (1) ─────< (*) Pet (1) ─────< (*) Vacina (*) >───── (1) VacinaModelo
                       │
                       └──── Raca (campo texto, não FK - usa catálogo apenas para sugestão)
```

---

## ✨ Funcionalidades Implementadas

### Backend

- [x] CRUD de Tutores (registro, autenticação, perfil, alteração de senha)
- [x] CRUD de Pets (criar, listar, editar, excluir)
- [x] CRUD de Vacinas (registrar, listar, editar, excluir)
- [x] Catálogo de vacinas por espécie (essenciais e não-essenciais)
- [x] Catálogo de raças por espécie
- [x] Dashboard com KPIs (total pets, vacinas, vencidas, lembretes)
- [x] Lembretes automáticos de reforço (scheduler) - 15, 7 e 1 dia antes
- [x] Envio de e-mails HTML com template Thymeleaf
- [x] Geração de carteira digital em PDF
- [x] Documentação API com Swagger/OpenAPI (restrito a ADMIN)

### Frontend

- [x] Página de Login com carrossel de imagens
- [x] Página de Cadastro de novos tutores
- [x] Dashboard com grid de pets e KPIs
- [x] Modal para adicionar/editar pets
- [x] Modal para adicionar vacinas (com catálogo)
- [x] Página de detalhes do pet com histórico de vacinas
- [x] Página de perfil do usuário
- [x] Central de ajuda (FAQ)
- [x] Componentes reutilizáveis (Header, Footer, ConfirmModal)

---

## 📁 Estrutura de Pastas

```
petdoc-app/
├── .github/
│   └── workflows/
│       ├── maven.yml          # CI: Build e testes
│       └── deploy.yml         # CD: Deploy para AWS ECR
├── src/
│   ├── main/
│   │   ├── java/com/petdoc/
│   │   │   ├── config/
│   │   │   │   ├── SecurityConfig.java      # Spring Security
│   │   │   │   └── OpenApiConfig.java       # Swagger/OpenAPI
│   │   │   ├── controller/
│   │   │   │   ├── rest/                    # API REST Controllers
│   │   │   │   │   ├── AuthApiController.java
│   │   │   │   │   ├── DashboardApiController.java
│   │   │   │   │   ├── PetApiController.java
│   │   │   │   │   ├── ProfileApiController.java
│   │   │   │   │   └── RacaApiController.java
│   │   │   │   └── web/                     # Web Controllers (templates)
│   │   │   │       ├── AuthController.java
│   │   │   │       ├── DashboardController.java
│   │   │   │       └── ...
│   │   │   ├── dto/
│   │   │   │   ├── api/                     # DTOs para API REST
│   │   │   │   └── web/                     # DTOs para formulários web
│   │   │   ├── model/
│   │   │   │   ├── Tutor.java               # Entidade usuário
│   │   │   │   ├── Pet.java                 # Entidade pet
│   │   │   │   ├── Vacina.java              # Entidade vacina aplicada
│   │   │   │   ├── VacinaModelo.java        # Catálogo de vacinas
│   │   │   │   └── Raca.java                # Catálogo de raças
│   │   │   ├── repository/
│   │   │   ├── security/
│   │   │   │   ├── AutenticacaoService.java
│   │   │   │   └── UsuarioLogadoService.java
│   │   │   ├── service/
│   │   │   │   ├── TutorService.java
│   │   │   │   ├── PetService.java
│   │   │   │   ├── VacinaService.java
│   │   │   │   ├── LembreteService.java     # Scheduler de lembretes
│   │   │   │   ├── EmailService.java        # Envio de e-mails
│   │   │   │   └── CarteiraDigitalService.java # Geração PDF
│   │   │   └── PetdocAppApplication.java
│   │   └── resources/
│   │       ├── db/migration/                # Scripts Flyway
│   │       │   ├── V1__Create_initial_tables.sql
│   │       │   ├── V2__Populate_Raca_Table.sql
│   │       │   ├── V3__Populate_Vacina_Modelo_Table.sql
│   │       │   └── V4__Add_role_to_tutor.sql
│   │       ├── static/
│   │       │   ├── css/                     # Estilos CSS
│   │       │   ├── js/components/           # Componentes Vue.js
│   │       │   │   ├── LoginComponent.js
│   │       │   │   ├── CadastroComponent.js
│   │       │   │   ├── DashboardComponent.js
│   │       │   │   ├── PetDetalhesComponent.js
│   │       │   │   ├── ProfileComponent.js
│   │       │   │   ├── AjudaComponent.js
│   │       │   │   ├── HeaderComponent.js
│   │       │   │   ├── FooterComponent.js
│   │       │   │   └── ConfirmModal.js
│   │       │   └── images/
│   │       ├── templates/
│   │       │   ├── auth/                    # Login, Cadastro
│   │       │   ├── carteira/                # Template PDF
│   │       │   ├── email/                   # Template de e-mail
│   │       │   ├── pets/                    # Detalhes do pet
│   │       │   └── ...
│   │       ├── application.properties       # Configurações base
│   │       └── application-dev.properties.example
│   └── test/                                # Testes unitários e integração
├── docker-compose.yml                       # PostgreSQL para dev
├── Dockerfile                               # Build multi-stage
├── pom.xml                                  # Dependências Maven
├── mvnw / mvnw.cmd                          # Maven Wrapper
└── iniciar.bat                              # Script Windows
```

---

## 🚀 Instalação e Execução

### Pré-requisitos

- **Java JDK 21+** ([Download](https://www.oracle.com/java/technologies/downloads/))
- **Docker** e **Docker Compose** ([Download](https://www.docker.com/products/docker-desktop/))

### 1. Clone o repositório

```bash
git clone https://github.com/bmatox/petdoc-app.git
cd petdoc-app
```

### 2. Configure as variáveis de ambiente

**Arquivo `.env`** (raiz do projeto):
```bash
cp .env.example .env
```

Edite `.env`:
```properties
POSTGRES_USER=petdoc_user
POSTGRES_PASSWORD=sua_senha_local
POSTGRES_DB=petdoc_db
```

**Arquivo `application-dev.properties`**:
```bash
cp src/main/resources/application-dev.properties.example src/main/resources/application-dev.properties
```

Edite `src/main/resources/application-dev.properties`:
```properties
spring.datasource.username=petdoc_user
spring.datasource.password=sua_senha_local

# Configuração SMTP (exemplo com SendGrid, mas funciona com qualquer provedor SMTP)
spring.mail.host=smtp.sendgrid.net
spring.mail.port=587
spring.mail.username=apikey
spring.mail.password=SUA_API_KEY
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true

petdoc.mail.sender=seu-email@verificado.com

# CORS (ajustar conforme ambiente)
cors.allowed-origins=http://localhost:8080
```

### 3. Inicie o banco de dados

```bash
docker-compose up -d
```

### 4. Execute a aplicação

**Linux/macOS:**
```bash
./mvnw spring-boot:run
```

**Windows:**
```bash
.\iniciar.bat
```

### 5. Acesse a aplicação

- **Aplicação**: http://localhost:8080
- **Swagger UI** (apenas ADMIN): http://localhost:8080/swagger-ui.html

### Comandos úteis

```bash
# Rodar testes
./mvnw test

# Build completo
./mvnw clean install

# Parar PostgreSQL
docker-compose down

# Limpar dados do PostgreSQL
docker-compose down -v
```

---

## 🔌 API REST Endpoints

### Autenticação (`/api/auth`)
| Método | Endpoint | Descrição |
|--------|----------|-----------|
| POST | `/api/auth/login` | Login de usuário |
| POST | `/api/auth/registro` | Registro de novo tutor |
| GET | `/api/auth/status` | Status de autenticação |

### Dashboard (`/api/dashboard`)
| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/api/dashboard` | Dados do dashboard (pets + KPIs) |
| POST | `/api/dashboard/pets` | Criar novo pet |
| PUT | `/api/dashboard/pets/{id}` | Atualizar pet |
| DELETE | `/api/dashboard/pets/{id}` | Excluir pet |

### Pets e Vacinas (`/api/pets`)
| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/api/pets/{id}` | Detalhes do pet |
| GET | `/api/pets/{id}/vacinas-modelo` | Catálogo de vacinas por espécie |
| POST | `/api/pets/{id}/vacinas` | Adicionar vacina |
| GET | `/api/pets/{id}/vacinas/{vacinaId}` | Obter vacina |
| PUT | `/api/pets/{id}/vacinas/{vacinaId}` | Atualizar vacina |
| DELETE | `/api/pets/{id}/vacinas/{vacinaId}` | Excluir vacina |
| GET | `/api/pets/{id}/carteira-digital` | Download PDF da carteira |

### Perfil (`/api/perfil`)
| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/api/perfil` | Dados do perfil |
| PUT | `/api/perfil/dados` | Atualizar nome/email |
| PUT | `/api/perfil/senha` | Alterar senha |

### Raças (`/api/racas`)
| Método | Endpoint | Descrição |
|--------|----------|-----------|
| GET | `/api/racas?especie={especie}` | Listar raças por espécie |

---

## 🔄 CI/CD Pipeline

### GitHub Actions Workflows

1. **Java CI with Maven** (`.github/workflows/maven.yml`)
   - Trigger: Push/PR para `master`
   - Sobe PostgreSQL 15 em container
   - Executa `./mvnw clean install`
   - Atualiza grafo de dependências

2. **Deploy to AWS ECR** (`.github/workflows/deploy.yml`)
   - Trigger: Após sucesso do workflow Maven (apenas `master`)
   - Build Docker multi-stage
   - Push para AWS ECR com tag do commit SHA
   - **Nota**: O AWS App Runner detecta automaticamente a nova imagem no ECR e realiza o deploy da aplicação.

### Secrets necessários no GitHub
- `AWS_ACCESS_KEY_ID`
- `AWS_SECRET_ACCESS_KEY`
- `AWS_REGION`
- `ECR_REPOSITORY`