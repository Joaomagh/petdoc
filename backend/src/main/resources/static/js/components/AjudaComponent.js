// Componente Vue.js para Central de Ajuda
const AjudaComponent = {
    name: 'AjudaComponent',
    template: `
    <div>
      <!-- Header Reutilizável -->
      <header-component :tutor-nome="tutorNome"></header-component>
      
      <div class="ajuda-container main-content">
        <!-- Hero Section - Área de Pesquisa -->
        <div class="ajuda-hero">
          <div class="hero-content">
            <h1 class="hero-title">
              <i class="fas fa-question-circle"></i>
              Central de Ajuda
            </h1>
            <p class="hero-subtitle">
              Encontre respostas rápidas ou entre em contato com nossa equipe de suporte.
            </p>
            
            <!-- Campo de Busca -->
            <div class="search-container">
              <div class="search-input-wrapper">
                <i class="fas fa-search search-icon"></i>
                <input 
                  type="text" 
                  v-model="searchQuery"
                  @keyup.enter="handleSearch"
                  class="search-input" 
                  placeholder="Pesquisar dúvida..."
                >
                <button @click="handleSearch" class="btn-search">
                  <i class="fas fa-arrow-right"></i>
                  Buscar
                </button>
              </div>
            </div>
          </div>
        </div>

        <!-- Categorias de Ajuda -->
        <section class="categorias-section">
          <h2 class="section-title">
            <i class="fas fa-th-large"></i>
            Como podemos ajudar?
          </h2>
          
          <div class="categorias-grid">
            <!-- Card: Minha Conta -->
            <div class="categoria-card" @click="selectCategory('conta')">
              <div class="categoria-icon conta">
                <i class="fas fa-user-circle"></i>
              </div>
              <div class="categoria-content">
                <h3>Minha Conta</h3>
                <p>Aprenda a gerenciar suas informações, senha e perfil.</p>
              </div>
              <div class="categoria-arrow">
                <i class="fas fa-chevron-right"></i>
              </div>
            </div>

            <!-- Card: Meus Pets -->
            <div class="categoria-card" @click="selectCategory('pets')">
              <div class="categoria-icon pets">
                <i class="fas fa-paw"></i>
              </div>
              <div class="categoria-content">
                <h3>Meus Pets</h3>
                <p>Como cadastrar, editar e acompanhar o histórico de saúde dos seus pets.</p>
              </div>
              <div class="categoria-arrow">
                <i class="fas fa-chevron-right"></i>
              </div>
            </div>

            <!-- Card: Planos e Pagamentos -->
            <div class="categoria-card" @click="selectCategory('planos')">
              <div class="categoria-icon planos">
                <i class="fas fa-credit-card"></i>
              </div>
              <div class="categoria-content">
                <h3>Planos e Pagamentos</h3>
                <p>Tudo sobre nossos planos, cobranças e formas de pagamento.</p>
              </div>
              <div class="categoria-arrow">
                <i class="fas fa-chevron-right"></i>
              </div>
            </div>

            <!-- Card: Vacinas e Consultas -->
            <div class="categoria-card" @click="selectCategory('vacinas')">
              <div class="categoria-icon vacinas">
                <i class="fas fa-syringe"></i>
              </div>
              <div class="categoria-content">
                <h3>Vacinas e Consultas</h3>
                <p>Entenda como registrar vacinas, consultas e lembretes.</p>
              </div>
              <div class="categoria-arrow">
                <i class="fas fa-chevron-right"></i>
              </div>
            </div>
          </div>
        </section>

        <!-- Seção de Perguntas Frequentes -->
        <section class="faq-section" v-if="selectedCategory">
          <h2 class="section-title">
            <i class="fas fa-question"></i>
            Perguntas Frequentes - {{ getCategoryTitle(selectedCategory) }}
          </h2>
          
          <div class="faq-list">
            <div 
              v-for="(faq, index) in filteredFaqs" 
              :key="index" 
              class="faq-item"
              :class="{ 'expanded': expandedFaq === index }"
            >
              <div class="faq-question" @click="toggleFaq(index)">
                <span>{{ faq.pergunta }}</span>
                <i :class="expandedFaq === index ? 'fas fa-minus' : 'fas fa-plus'"></i>
              </div>
              <transition name="faq-expand">
                <div v-if="expandedFaq === index" class="faq-answer">
                  <p>{{ faq.resposta }}</p>
                </div>
              </transition>
            </div>
          </div>
          
          <button @click="selectedCategory = null" class="btn-voltar">
            <i class="fas fa-arrow-left"></i>
            Ver todas as categorias
          </button>
        </section>

        <!-- Área de Contato -->
        <section class="contato-section">
          <div class="contato-card">
            <div class="contato-icon">
              <i class="fas fa-headset"></i>
            </div>
            <div class="contato-content">
              <h2>Precisa de mais ajuda?</h2>
              <p>Nossa equipe de suporte está pronta para atender você de segunda a sexta, das 8h às 18h.</p>
              <a href="mailto:contato@petdoc.com" class="btn-suporte">
                <i class="fas fa-envelope"></i>
                Falar com o Suporte
              </a>
            </div>
          </div>
        </section>
      </div>
      
      <!-- Footer Reutilizável -->
      <footer-component></footer-component>
    </div>
    `,
    components: {
        'header-component': HeaderComponent,
        'footer-component': FooterComponent
    },
    data() {
        return {
            tutorNome: '',
            searchQuery: '',
            selectedCategory: null,
            expandedFaq: null,
            faqs: {
                conta: [
                    {
                        pergunta: 'Como altero minha senha?',
                        resposta: 'Para alterar sua senha, acesse seu perfil clicando em "Minha Conta" no menu superior, depois clique em "Editar Perfil". Na seção "Alterar Senha", digite sua senha atual, a nova senha e confirme. Clique em "Alterar Senha" para salvar as mudanças.'
                    },
                    {
                        pergunta: 'Como atualizo meus dados pessoais?',
                        resposta: 'Acesse "Minha Conta" > "Editar Perfil". Na seção "Dados Pessoais", você pode alterar seu nome e e-mail. Após fazer as alterações, clique em "Salvar Dados".'
                    },
                    {
                        pergunta: 'Posso excluir minha conta?',
                        resposta: 'Sim, você pode solicitar a exclusão da sua conta entrando em contato com nosso suporte através do e-mail contato@petdoc.com. Lembramos que esta ação é irreversível e todos os dados serão permanentemente excluídos.'
                    }
                ],
                pets: [
                    {
                        pergunta: 'Como cadastro um novo pet?',
                        resposta: 'No Dashboard, clique no botão "Adicionar Pet". Preencha os dados do seu pet: nome, espécie (cachorro ou gato), raça e data de nascimento. Clique em "Salvar Pet" para concluir o cadastro.'
                    },
                    {
                        pergunta: 'Como edito as informações do meu pet?',
                        resposta: 'No card do pet no Dashboard, clique no ícone de lápis (editar). Altere as informações desejadas e clique em "Salvar Pet".'
                    },
                    {
                        pergunta: 'Como excluo um pet cadastrado?',
                        resposta: 'No card do pet, clique no ícone de lixeira (excluir). Confirme a exclusão na janela de confirmação. Atenção: esta ação excluirá também todo o histórico de vacinas do pet.'
                    },
                    {
                        pergunta: 'Como vejo o histórico completo do meu pet?',
                        resposta: 'Clique no botão "Ver Histórico" no card do pet. Você será direcionado para uma página com todas as vacinas cadastradas, datas de aplicação e próximos reforços.'
                    }
                ],
                planos: [
                    {
                        pergunta: 'O PetDoc é gratuito?',
                        resposta: 'Sim! O PetDoc é atualmente 100% gratuito. Você pode cadastrar seus pets e gerenciar todas as vacinas sem nenhum custo.'
                    },
                    {
                        pergunta: 'Vocês pretendem lançar planos pagos?',
                        resposta: 'Estamos desenvolvendo funcionalidades premium como lembretes por SMS, integração com clínicas veterinárias e relatórios avançados. Quando disponíveis, os usuários gratuitos manterão acesso às funcionalidades básicas.'
                    },
                    {
                        pergunta: 'Como funciona o sistema de lembretes?',
                        resposta: 'Atualmente, enviamos lembretes por e-mail quando há vacinas com reforço próximo (7 dias antes e no dia). Você receberá automaticamente no e-mail cadastrado.'
                    }
                ],
                vacinas: [
                    {
                        pergunta: 'Como registro uma nova vacina?',
                        resposta: 'No Dashboard, clique em "Adicionar Vacina" no card do pet desejado. Selecione a vacina da lista ou escolha "Outra" para uma vacina personalizada. Preencha a data de aplicação e, opcionalmente, a data do próximo reforço e o lote.'
                    },
                    {
                        pergunta: 'Qual a diferença entre vacinas essenciais e não essenciais?',
                        resposta: 'Vacinas essenciais são aquelas recomendadas para todos os pets da espécie, como a antirrábica. Vacinas não essenciais são recomendadas dependendo do estilo de vida e região, como a vacina contra giárdia.'
                    },
                    {
                        pergunta: 'Como sei quando meu pet precisa de reforço?',
                        resposta: 'No Dashboard, você verá badges indicando vacinas "vencidas" (em vermelho) e "próximas" (em amarelo). Na página de histórico do pet, cada vacina mostra claramente a data do próximo reforço.'
                    },
                    {
                        pergunta: 'Posso editar ou excluir uma vacina cadastrada?',
                        resposta: 'Sim! Na página de histórico do pet, cada vacina tem botões de editar e excluir. Você pode corrigir datas, atualizar o lote ou remover registros incorretos.'
                    },
                    {
                        pergunta: 'O que significa "Não agendado" no reforço?',
                        resposta: 'Significa que você não informou uma data de reforço para aquela vacina. Algumas vacinas podem não precisar de reforço, ou você pode adicionar a data posteriormente editando a vacina.'
                    }
                ]
            }
        };
    },
    computed: {
        filteredFaqs() {
            if (!this.selectedCategory) return [];

            let faqs = this.faqs[this.selectedCategory] || [];

            if (this.searchQuery.trim()) {
                const query = this.searchQuery.toLowerCase();
                faqs = faqs.filter(faq =>
                    faq.pergunta.toLowerCase().includes(query) ||
                    faq.resposta.toLowerCase().includes(query)
                );
            }

            return faqs;
        }
    },
    mounted() {
        this.loadUserInfo();
    },
    methods: {
        async loadUserInfo() {
            try {
                const response = await fetch('/api/perfil', {
                    credentials: 'include'
                });

                if (response.ok) {
                    const data = await response.json();
                    if (data.sucesso && data.dados) {
                        this.tutorNome = data.dados.nome;
                    }
                }
            } catch (error) {
                console.error('Erro ao carregar informações do usuário:', error);
            }
        },

        handleSearch() {
            if (this.searchQuery.trim()) {
                // Buscar em todas as categorias
                for (const category of ['conta', 'pets', 'planos', 'vacinas']) {
                    const query = this.searchQuery.toLowerCase();
                    const found = this.faqs[category].some(faq =>
                        faq.pergunta.toLowerCase().includes(query) ||
                        faq.resposta.toLowerCase().includes(query)
                    );
                    if (found) {
                        this.selectedCategory = category;
                        this.expandedFaq = null;
                        return;
                    }
                }
            }
        },

        selectCategory(category) {
            this.selectedCategory = category;
            this.expandedFaq = null;
            this.searchQuery = '';
        },

        toggleFaq(index) {
            this.expandedFaq = this.expandedFaq === index ? null : index;
        },

        getCategoryTitle(category) {
            const titles = {
                conta: 'Minha Conta',
                pets: 'Meus Pets',
                planos: 'Planos e Pagamentos',
                vacinas: 'Vacinas e Consultas'
            };
            return titles[category] || '';
        }
    }
};