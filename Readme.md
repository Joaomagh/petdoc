# Pet Doc - Sua Carteira de Vacinação PET

[![Status](https://img.shields.io/badge/status-em%20desenvolvimento-yellow)](https://github.com/bmatox/petdoc-app)

O Pet Doc é uma plataforma digital para centralizar e gerenciar o histórico de vacinação de animais de estimação, substituindo a caderneta de papel e automatizando lembretes de doses futuras.

## ✨ Funcionalidades (MVP)

-   [x] **Cadastro de Tutores e Pets:** Gerenciamento centralizado das informações dos animais.
-   [x] **Carteira de Vacinação Digital:** Registro completo do histórico de vacinas.
-   [x] **Lembretes Automáticos:** Notificações por e-mail (via SendGrid) sobre as próximas doses.
-   [x] **Autenticação Segura:** Acesso protegido por login e senha com controle de sessão.
-   [x] **Gerenciamento de Perfil:** Atualização de dados pessoais e alteração de senha.

## 🏛️ Arquitetura do Projeto

A aplicação foi **completamente modernizada** e agora utiliza uma **Arquitetura Moderna baseada em Vue.js + API REST**.

### Arquitetura Atual (Vue.js + API REST)

A aplicação moderna utiliza:
- **Frontend**: Vue.js 3 para interfaces reativas e modernas
- **Backend**: API REST (Spring Boot) para comunicação com o frontend
- **Autenticação**: Sessões Spring Security gerenciando autenticação entre frontend e backend
- **Templates**: HTML simples que carregam componentes Vue.js, sem renderização server-side de dados

```mermaid
graph TD
    A["Navegador do Usuário"] -- Requisição --> B{"Spring Boot"};
    
    B -- GET /login, /dashboard, etc --> C[Web Controller];
    C -- Retorna --> D[Template HTML + Vue.js];
    D --> A;
    
    A -- Vue.js carregado --> E[Componentes Vue.js];
    E -- API Request /api/** --> F[REST Controller];
    F --> G[Service];
    G --> H[Repository];
    H --> I[(Banco de Dados PostgreSQL)];
    I --> H;
    H --> G;
    G --> F;
    F -- JSON Response --> E;
    E -- Atualiza UI --> A;
```

### Fluxo de Dados na Arquitetura Moderna

1. **Requisição Inicial**: Usuário acessa uma rota (ex: `/dashboard`)
2. **Web Controller**: Retorna o template HTML contendo os imports do Vue.js
3. **Carregamento Vue.js**: Browser carrega e inicializa os componentes Vue.js
4. **API Requests**: Componentes Vue.js fazem requisições HTTP para `/api/**`
5. **REST Controllers**: Processam as requisições e retornam dados em JSON
6. **Atualização Dinâmica**: Vue.js atualiza a interface sem reload de página

### Arquitetura Original (Descontinuada)

> **Nota**: A arquitetura original baseada em Thymeleaf SSR foi descontinuada. O código legado (controllers web com POST handlers e métodos de service que recebiam DTOs web) foi comentado mas mantido no código-fonte para referência histórica.

A base original era construída sobre uma **Arquitetura Monolítica com Renderização no Servidor (Server-Side Rendering)**, utilizando o padrão **MVC (Model-View-Controller)** com Thymeleaf processando formulários HTML tradicionais.

### Camadas da Aplicação

A aplicação é organizada em uma **Arquitetura em Camadas** para garantir a separação de responsabilidades:

-   **`Controller` (Camada de Apresentação):**
    - **Web Controllers**: Retornam templates HTML que carregam componentes Vue.js (ex: `/login`, `/dashboard`)
    - **REST Controllers** (`/api/**`): Expõem endpoints REST que retornam JSON para o frontend Vue.js
-   **`Service` (Camada de Negócio):** Orquestra a lógica de negócio da aplicação, validando regras e garantindo a integridade dos processos.
-   **`Repository` (Camada de Acesso a Dados):** Interface responsável pela comunicação com o banco de dados, utilizando o Spring Data JPA.
-   **`Model` (Camada de Domínio):** Contém as entidades JPA (`@Entity`) que mapeiam o modelo de dados relacional.
-   **`DTO` (Data Transfer Objects):** Objetos específicos para transferência de dados na API REST (pacote `dto.api`).

### Componentes Frontend

-   **Templates HTML** (`src/main/resources/templates/`): Templates HTML básicos que carregam Vue.js e componentes JavaScript
-   **Componentes Vue.js** (`src/main/resources/static/js/components/`): Componentes JavaScript modernos para interfaces reativas
-   **Estilos** (`src/main/resources/static/css/`): Folhas de estilo CSS modernas

## 🛠️ Tecnologias Utilizadas

### Backend
| Ferramenta | Versão/Tecnologia | Descrição |
| ------------------- | ----------------- | -------------------------------------------------- |
| **Linguagem** | Java | Versão 21+ |
| **Framework** | Spring Boot 3 | Framework para desenvolvimento da aplicação web |
| **API REST** | Spring Web | Endpoints REST para comunicação com frontend Vue.js |
| **Banco de Dados** | PostgreSQL | Gerenciado via **Docker** e com migrações **Flyway** |
| **Gerenciador** | Maven | Gerenciador de dependências e build do projeto |
| **Autenticação** | Spring Security | Autenticação e autorização baseada em Sessão |
| **E-mail** | SendGrid + Spring Mail | Serviço de envio de e-mails transacionais |

### Frontend Moderno
| Ferramenta | Versão/Tecnologia | Descrição |
| ------------------- | ----------------- | -------------------------------------------------- |
| **Framework** | Vue.js 3 | Framework JavaScript progressivo para UIs reativas |
| **Estilização** | CSS3 | Estilos modernos com animações e transições |
| **Ícones** | Font Awesome 6 | Biblioteca de ícones |

## 🚀 Como Executar o Projeto

Este guia irá te ajudar a configurar e executar o ambiente de desenvolvimento localmente.

### Pré-requisitos

Antes de começar, garanta que você tenha as seguintes ferramentas instaladas em sua máquina:

-   **Java JDK 21+** ([Download](https://www.oracle.com/java/technologies/downloads/))
-   **Docker** e **Docker Compose** ([Download Docker Desktop](https://www.docker.com/products/docker-desktop/))

O Maven será gerenciado pelo wrapper (`mvnw`) incluído no projeto.

### 1. Configuração Inicial (Apenas na primeira vez)

#### 1.1. Clone o Repositório

```bash
# Clone o repositório para sua máquina local
git clone https://github.com/bmatox/petdoc-app.git

# Navegue para a pasta do projeto
cd petdoc-app
```

#### 1.2. Configure o Banco de Dados

A aplicação precisa de dois arquivos de configuração local que **não são versionados** no Git:

##### Arquivo `.env` (Configuração do Docker)

Na **raiz do projeto**, crie o arquivo `.env` baseado no exemplo:

```bash
# Copie o arquivo de exemplo
cp .env.example .env
```

Edite o arquivo `.env` e defina sua senha local:

```properties
POSTGRES_USER=petdoc_user
POSTGRES_PASSWORD=sua_senha_aqui
POSTGRES_DB=petdoc_db
```

##### Arquivo `application-dev.properties` (Configuração da Aplicação)

Na pasta `src/main/resources/`, crie o arquivo `application-dev.properties` baseado no exemplo:

```bash
# A partir da raiz do projeto
cp src/main/resources/application-dev.properties.example src/main/resources/application-dev.properties
```

Edite o arquivo `src/main/resources/application-dev.properties` e configure:

```properties
# Credenciais do Banco de Dados (use a mesma senha do .env)
spring.datasource.username=petdoc_user
spring.datasource.password=sua_senha_aqui

# Configurações do SendGrid para envio de e-mails
spring.mail.host=smtp.sendgrid.net
spring.mail.port=587
spring.mail.username=apikey
spring.mail.password=[sua_chave_api_sendgrid]
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true

# E-mail remetente (deve estar verificado no SendGrid)
petdoc.mail.sender=[seu-email@exemplo.com]
```

**📧 Configuração do SendGrid (Envio de E-mails):**

A aplicação usa o SendGrid para envio de lembretes de vacinação. Para configurar:

1. Crie uma conta gratuita no [SendGrid](https://sendgrid.com/)
2. Acesse [API Keys](https://app.sendgrid.com/settings/api_keys) e crie uma nova chave
3. Copie a chave gerada e cole em `spring.mail.password` (substituindo `[chaveAPI]`)
4. Configure um e-mail verificado no SendGrid e use-o em `petdoc.mail.sender` (substituindo `[email do remetente]`)

> **💡 Dica**: O plano gratuito do SendGrid permite enviar até 100 e-mails por dia, suficiente para desenvolvimento.

> **⚠️ Importante**: O arquivo `application-dev.properties` contém credenciais sensíveis (senha do banco e API key do SendGrid) e **não deve ser commitado** no Git. Ele já está incluído no `.gitignore`.

### 2. Executando a Aplicação

#### No Windows:

Execute o script automatizado a partir da **raiz do projeto**:

```bash
.\iniciar.bat
```

O script irá:
1. Verificar a instalação do Java
2. Verificar se o Docker está rodando
3. Iniciar o container do PostgreSQL
4. Executar a aplicação Spring Boot

#### No Linux ou macOS:

Execute os comandos manualmente:

```bash
# 1. Inicie o container do banco de dados PostgreSQL
docker-compose up -d

# 2. Inicie a aplicação Spring Boot
./mvnw spring-boot:run
```

### 3. Acessar a Aplicação

Após a inicialização, a aplicação estará disponível em:

**🌐 http://localhost:8080**

### 4. Parar a Aplicação

**Parar a aplicação Spring Boot:**
- Pressione `Ctrl + C` no terminal onde a aplicação está rodando

**Parar o container do banco de dados:**
```bash
docker-compose down
```

**Parar e remover volumes (limpa o banco de dados):**
```bash
docker-compose down -v
```

## 🔄 CI/CD Pipeline

A aplicação possui um **pipeline completo de CI/CD** implementado com GitHub Actions que automatiza build, testes e deploy na AWS.

### Arquitetura do Pipeline

O pipeline é composto por dois workflows que funcionam em sequência:

```mermaid
graph LR
    A[Push/PR para master] --> B[Workflow 1: Maven CI]
    B --> C{Build + Tests OK?}
    C -->|✅ Sucesso| D[Workflow 2: Deploy AWS]
    C -->|❌ Falha| E[Pipeline para]
    D --> F[Build Docker Image]
    F --> G[Push para AWS ECR]
    G --> H[Deploy completo]
```

### 1️⃣ Workflow: Java CI with Maven

**Arquivo**: `.github/workflows/maven.yml`

**Triggers**:
- Push para branch `master`
- Pull requests para branch `master`

**Etapas**:
1. **Checkout do código**: Clona o repositório
2. **Setup Java 21**: Configura JDK 21 (Temurin) com cache Maven
3. **PostgreSQL Service**: Inicia container PostgreSQL 15 para testes
    - Database: `petdoc_test`
    - Health checks automáticos antes de rodar testes
4. **Build com Maven**: Executa `./mvnw clean install`
    - Compila o código
    - Roda todos os testes unitários e de integração
    - Gera o arquivo JAR
5. **Dependency Graph**: Atualiza o grafo de dependências do GitHub

**Ambiente de Testes**:
```yaml
services:
  postgres:
    image: postgres:15
    env:
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: postgres
      POSTGRES_DB: petdoc_test
    ports:
      - 5432:5432
```

### 2️⃣ Workflow: Deploy to AWS ECR

**Arquivo**: `.github/workflows/deploy.yml`

**Triggers**:
- **Automático**: Executa APENAS quando o workflow "Java CI with Maven" é concluído com **sucesso**
- **Branch**: Somente na branch `master`

**Etapas**:
1. **Checkout do código**: Clona o repositório
2. **Login no AWS ECR**: Autentica usando credenciais AWS (secrets)
    - `AWS_ACCESS_KEY_ID`
    - `AWS_SECRET_ACCESS_KEY`
    - `AWS_REGION`
3. **Build da Imagem Docker**: Usa o `Dockerfile` multi-stage
4. **Tag da Imagem**: Marca com o SHA do commit (`github.event.workflow_run.head_sha`)
5. **Push para ECR**: Envia a imagem para o Amazon Elastic Container Registry

**Secrets Necessários** (configurados no GitHub):
- `AWS_ACCESS_KEY_ID`: Chave de acesso AWS IAM
- `AWS_SECRET_ACCESS_KEY`: Chave secreta AWS IAM
- `AWS_REGION`: Região AWS (ex: `us-east-1`)
- `ECR_REPOSITORY`: Nome do repositório ECR

### 🐳 Dockerfile Multi-Stage

O build da imagem Docker é otimizado em dois estágios:

**Stage 1 - Build**:
- Usa `maven:3.9-eclipse-temurin-21-jammy`
- Baixa dependências Maven
- Compila a aplicação
- Gera o JAR (`petdoc-app-0.0.1-SNAPSHOT.jar`)

**Stage 2 - Runtime**:
- Usa `eclipse-temurin:21-jre-jammy` (JRE apenas, mais leve)
- Cria usuário não-root (`appuser`) para segurança
- Copia apenas o JAR compilado
- Expõe porta 8080
- Executa a aplicação

**Benefícios**:
- ✅ Imagem final mais leve (apenas JRE + JAR)
- ✅ Segurança: executa como usuário não-root
- ✅ Cache de dependências Maven para builds mais rápidos

### 🚀 Fluxo Completo de Deploy

1. **Desenvolvedor** faz push ou merge para `master`
2. **GitHub Actions** detecta o push e inicia o pipeline
3. **Workflow Maven** roda automaticamente:
    - Sobe PostgreSQL em container
    - Compila o código
    - Roda todos os testes
4. **Se testes passarem** ✅:
    - **Workflow Deploy** é acionado automaticamente
    - Build da imagem Docker
    - Push para AWS ECR com tag do commit
5. **Deploy completo**: Imagem disponível no ECR pronta para uso

### 📊 Monitoramento

Você pode acompanhar o status dos workflows em:
- **Actions Tab**: `https://github.com/bmatox/petdoc-app/actions`
- **Badges**: Adicione badges no README para mostrar status do build
- **Logs**: Cada workflow gera logs detalhados de cada etapa

### 🔒 Segurança

- ✅ Secrets do AWS armazenados de forma segura no GitHub
- ✅ Imagem Docker roda com usuário não-root
- ✅ Pipeline só executa deploy após testes passarem
- ✅ Cada deploy é rastreável via commit SHA

### 💡 Boas Práticas Implementadas

1. **Separação de Responsabilidades**: CI (testes) e CD (deploy) em workflows distintos
2. **Fail Fast**: Deploy não acontece se os testes falharem
3. **Imutabilidade**: Cada imagem é taggeada com commit SHA único
4. **Reprodutibilidade**: Mesmo código sempre gera a mesma imagem
5. **Cache**: Maven cache para acelerar builds subsequentes

## 🎨 Interface Moderna

A aplicação possui uma **interface moderna e completa** implementada com Vue.js 3:

### Páginas Modernizadas (Vue.js + REST API)

#### Página de Login
**URL**: **`http://localhost:8080/login`**

**Características**:
- ✨ Design moderno e responsivo
- 🔄 Animações suaves e transições
- 🎠 Carrossel automático de imagens
- 👁️ Toggle para visualizar senha
- ✅ Validação em tempo real
- 📱 Totalmente responsivo (mobile-first)
- 🚀 Performance otimizada

#### Página de Cadastro
**URL**: **`http://localhost:8080/cadastro`**

**Características**:
- 📝 Formulário moderno de registro
- ✅ Validação em tempo real
- 🔒 Confirmação de senha
- 📱 Design responsivo

#### Dashboard
**URL**: **`http://localhost:8080/dashboard`** (após fazer login)

**Características**:
- 📊 KPIs visuais e interativos
- 🐾 Grid de pets com design card moderno
- 🔍 Busca e filtros em tempo real
- ➕ Modal interativo para adicionar/editar pets
- 🎨 Paleta de cores consistente (#006A71, #e0ffed)
- ✨ Animações e transições suaves
- 📱 Totalmente responsivo
- ⚡ Carregamento dinâmico via API REST
- 🔄 Atualizações sem reload de página

#### Perfil do Usuário
**URL**: **`http://localhost:8080/perfil`** (após fazer login)

**Características**:
- 👤 Gerenciamento de informações pessoais (nome, email)
- 🔐 Alteração segura de senha
- ✅ Validação em tempo real
- 💾 Salvamento via API REST
- 📱 Design responsivo e moderno
- 🎨 Interface consistente com o restante da aplicação

#### Detalhes do Pet
**URL**: **`http://localhost:8080/pets/{id}`** (após fazer login)

**Características**:
- 📋 Visualização completa dos dados do pet
- 💉 Histórico de vacinação
- ➕ Adicionar/editar vacinas
- 📅 Visualização de datas de reforço
- 🎨 Cards visuais e interativos
- 📱 Totalmente responsivo

### API REST Endpoints

A aplicação expõe os seguintes endpoints REST modernos:

#### Autenticação
- `POST /api/auth/login` - Login de usuário
- `POST /api/auth/registro` - Registro de novo usuário
- `GET /api/auth/status` - Verificar status de autenticação

#### Dashboard
- `GET /api/dashboard` - Obter dados do dashboard com pets e KPIs
- `POST /api/dashboard/pets` - Criar novo pet
- `PUT /api/dashboard/pets/{id}` - Atualizar pet
- `DELETE /api/dashboard/pets/{id}` - Excluir pet

#### Pets e Vacinas
- `GET /api/pets/{id}` - Obter detalhes de um pet
- `POST /api/pets/{petId}/vacinas` - Adicionar vacina
- `GET /api/pets/{petId}/vacinas/{vacinaId}` - Obter vacina específica
- `PUT /api/pets/{petId}/vacinas/{vacinaId}` - Atualizar vacina
- `DELETE /api/pets/{petId}/vacinas/{vacinaId}` - Excluir vacina

#### Perfil
- `GET /api/perfil` - Obter dados do perfil do usuário
- `PUT /api/perfil` - Atualizar informações do perfil
- `PUT /api/perfil/senha` - Alterar senha

#### Raças
- `GET /api/racas?especie={especie}` - Listar raças por espécie