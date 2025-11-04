# Pet Doc - Sua Carteira de Vacinação PET

[![Status](https://img.shields.io/badge/status-em%20desenvolvimento-yellow)](https://github.com/bmatox/petdoc-app)

O Pet Doc é uma plataforma digital para centralizar e gerenciar o histórico de vacinação de animais de estimação, substituindo a caderneta de papel e automatizando lembretes de doses futuras.

## ✨ Funcionalidades (MVP)

-   [x] **Cadastro de Tutores e Pets:** Gerenciamento centralizado das informações dos animais.
-   [x] **Carteira de Vacinação Digital:** Registro completo do histórico de vacinas.
-   [x] **Lembretes Automáticos:** Notificações por e-mail sobre as próximas doses.
-   [x] **Autenticação Segura:** Acesso protegido por login e senha com controle de sessão.
-   [x] **Gerenciamento de Perfil:** Atualização de dados pessoais e alteração de senha.

## 🏛️ Arquitetura do Projeto

A aplicação está em processo de **modernização** e atualmente utiliza uma **Arquitetura Híbrida**:

### Arquitetura Original (Monolítica SSR)

A base da aplicação é construída sobre uma **Arquitetura Monolítica com Renderização no Servidor (Server-Side Rendering)**, utilizando o padrão **MVC (Model-View-Controller)**.

O Spring Boot é responsável por todo o fluxo: ele recebe a requisição do navegador, processa a lógica de negócio, acessa o banco de dados e, por fim, utiliza o Thymeleaf como *template engine* para gerar e enviar uma página HTML completa de volta para o usuário.

### Arquitetura Moderna (Híbrida - Vue.js + API REST)

Novas funcionalidades e páginas modernizadas utilizam:
- **Frontend**: Vue.js 3 para interfaces reativas e modernas
- **Backend**: API REST (Spring Boot) para comunicação com o frontend
- **Autenticação**: Sessões Spring Security compartilhadas entre ambas arquiteturas

```mermaid
graph TD
    A["Navegador do Usuário"] -- Requisição --> B{"Spring Boot"};
    
    subgraph "Fluxo Tradicional (Thymeleaf)"
    B -- Página Clássica --> C[Controller MVC];
    C --> D[Service];
    D --> E[Repository];
    E --> F[(Banco de Dados)];
    F --> E;
    E --> D;
    D --> C;
    C --> G[Thymeleaf Template];
    G --> H[HTML Renderizado];
    end
    
    subgraph "Fluxo Moderno (Vue.js)"
    B -- Página Vue --> I[Template HTML + Vue.js];
    I -- API Request --> J[REST Controller];
    J --> D;
    D --> J;
    J -- JSON --> I;
    end
    
    H --> A;
    I --> A;
```

### Camadas da Aplicação

A aplicação é organizada em uma **Arquitetura em Camadas** para garantir a separação de responsabilidades:

-   **`Controller` (Camada de Apresentação):**
    - **MVC Controllers**: Recebem requisições HTTP, interagem com services e retornam views Thymeleaf
    - **REST Controllers** (`/api/**`): Expõem endpoints REST que retornam JSON para o frontend Vue.js
-   **`Service` (Camada de Negócio):** Orquestra a lógica de negócio da aplicação, validando regras e garantindo a integridade dos processos (compartilhada entre MVC e REST).
-   **`Repository` (Camada de Acesso a Dados):** Interface responsável pela comunicação com o banco de dados, utilizando o Spring Data JPA (compartilhada entre MVC e REST).
-   **`Model` (Camada de Domínio):** Contém as entidades JPA (`@Entity`) que mapeiam o modelo de dados relacional (compartilhada entre MVC e REST).
-   **`DTO` (Data Transfer Objects):** Objetos específicos para transferência de dados na API REST.

### Componentes Frontend

-   **Thymeleaf Templates** (`src/main/resources/templates/`): Templates HTML tradicionais renderizados no servidor
-   **Componentes Vue.js** (`src/main/resources/static/js/components/`): Componentes JavaScript modernos para interfaces reativas
-   **Estilos** (`src/main/resources/static/css/`): Folhas de estilo CSS para ambas as versões

## 🛠️ Tecnologias Utilizadas

### Backend
| Ferramenta | Versão/Tecnologia | Descrição |
| ------------------- | ----------------- | -------------------------------------------------- |
| **Linguagem** | Java | Versão 21+ |
| **Framework** | Spring Boot 3 | Framework para desenvolvimento da aplicação web |
| **View Layer** | Thymeleaf 3+ | Template Engine para renderização no servidor (SSR) |
| **API REST** | Spring Web | Endpoints REST para comunicação com frontend moderno |
| **Banco de Dados** | PostgreSQL | Gerenciado via **Docker** e com migrações **Flyway** |
| **Gerenciador** | Maven | Gerenciador de dependências e build do projeto |
| **Autenticação** | Spring Security | Autenticação e autorização baseada em Sessão |

### Frontend Moderno
| Ferramenta | Versão/Tecnologia | Descrição |
| ------------------- | ----------------- | -------------------------------------------------- |
| **Framework** | Vue.js 3 | Framework JavaScript progressivo para UIs reativas |
| **Estilização** | CSS3 | Estilos modernos com animações e transições |
| **Ícones** | Font Awesome 6 | Biblioteca de ícones |

> **Nota**: O projeto está em transição de Thymeleaf puro para uma arquitetura híbrida com Vue.js.

## 🚀 Como Executar o Projeto

Este guia irá te ajudar a configurar e executar o ambiente de desenvolvimento localmente. Após a configuração inicial, a aplicação pode ser iniciada com um único comando.

### Pré-requisitos

Antes de começar, garanta que você tenha as seguintes ferramentas instaladas em sua máquina:

-   **Java JDK 21+** ([Download](https://www.oracle.com/java/technologies/downloads/))
-   **Docker** e **Docker Compose** ([Download Docker Desktop](https://www.docker.com/products/docker-desktop/))

O Maven será gerenciado pelo wrapper (`mvnw`) incluído no projeto.

### 1. Configuração Inicial (Apenas na primeira vez)

Estes passos são necessários apenas na primeira vez que você configurar o projeto.

```bash
# 1. Clone o repositório para sua máquina local
git clone [https://github.com/bmatox/petdoc-app.git](https://github.com/bmatox/petdoc-app.git)

# 2. Navegue para a pasta do projeto
cd petdoc-app
```

**Configuração do Banco de Dados:**

A aplicação precisa de um arquivo `application.properties` com as credenciais do banco.

1.  Navegue até a pasta `backend/src/main/resources/`.
2.  Crie uma cópia do arquivo `application.properties.example` (se ele existir) e renomeie a cópia para `application.properties`.
3.  Garanta que as credenciais no `application.properties` batem com as definidas no arquivo `.env` ou `docker-compose.yml`.

### 2. Executando com o Script Automatizado

Com a configuração inicial feita, para iniciar todo o ambiente (banco de dados + aplicação), basta executar o script correspondente ao seu sistema operacional a partir da **raiz do projeto**.

-   **No Windows:**
    ```bash
    .\iniciar.bat
    ```

-   **No Linux ou macOS:**
    ```bash
    # Dê permissão de execução ao script (apenas na primeira vez)
    chmod +x iniciar.sh

    # Execute o script
    ./iniciar.sh
    ```


O script irá automaticamente verificar suas dependências, iniciar o container do banco de dados e rodar a aplicação Spring Boot. A aplicação web estará acessível em **`http://localhost:8080`**.

## 🎨 Interface Moderna

A aplicação agora possui uma **interface moderna** implementada com Vue.js 3:

### Páginas Modernizadas (Vue.js)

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