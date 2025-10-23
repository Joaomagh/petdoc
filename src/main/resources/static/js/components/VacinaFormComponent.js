// Componente Vue.js para Formulário de Vacina
const VacinaFormComponent = {
    name: 'VacinaFormComponent',
    template: `
    <div>
      <!-- Header Reutilizável -->
      <header-component :tutor-nome="tutorNome"></header-component>
      
      <div class="vacina-form-container main-content">
        <!-- Alertas -->
        <transition name="slide-fade">
          <div v-if="alert.show" :class="['alert', alert.type]">
            <i :class="alert.icon"></i>
            <span>{{ alert.message }}</span>
          </div>
        </transition>

        <!-- Breadcrumb -->
        <nav class="breadcrumb-nav" aria-label="breadcrumb">
          <ol class="breadcrumb">
            <li class="breadcrumb-item">
              <a href="/dashboard">
                <i class="fas fa-home"></i> Dashboard
              </a>
            </li>
            <li class="breadcrumb-item">
              <a :href="'/pets/' + petId">
                <i class="fas fa-paw"></i> {{ pet.nome }}
              </a>
            </li>
            <li class="breadcrumb-item active" aria-current="page">
              <i class="fas fa-syringe"></i> {{ isEditMode ? 'Editar' : 'Adicionar' }} Vacina
            </li>
          </ol>
        </nav>

        <!-- Loading -->
        <div v-if="loading" class="loading">
          <div class="spinner"></div>
          <p>Carregando...</p>
        </div>

        <!-- Formulário -->
        <div v-else class="form-card">
          <div class="form-header">
            <div class="form-icon">
              <i class="fas fa-syringe"></i>
            </div>
            <div class="form-title">
              <h1>{{ isEditMode ? 'Editar Vacina' : 'Adicionar Nova Vacina' }}</h1>
              <p>Preencha os dados da vacina para o pet <strong>{{ pet.nome }}</strong></p>
            </div>
          </div>

          <form @submit.prevent="submitForm" class="form-body">
            <!-- Nome da Vacina -->
            <div class="form-group">
              <label for="nomeVacina" class="form-label">
                Nome da Vacina *
                <i class="fas fa-syringe"></i>
              </label>
              <input 
                type="text" 
                id="nomeVacina"
                v-model="form.nomeVacina"
                class="form-input"
                :class="{ 'input-error': errors.nomeVacina }"
                placeholder="Ex: V10, Antirrábica, Gripe Canina"
                @input="clearError('nomeVacina')"
              >
              <div v-if="errors.nomeVacina" class="error-message">
                <i class="fas fa-exclamation-circle"></i>
                {{ errors.nomeVacina }}
              </div>
            </div>

            <!-- Data de Aplicação e Próximo Reforço -->
            <div class="form-row">
              <div class="form-group">
                <label for="dataAplicacao" class="form-label">
                  Data de Aplicação *
                  <i class="fas fa-calendar-check"></i>
                </label>
                <input 
                  type="date" 
                  id="dataAplicacao"
                  v-model="form.dataAplicacao"
                  class="form-input"
                  :class="{ 'input-error': errors.dataAplicacao }"
                  :max="today"
                  @input="clearError('dataAplicacao')"
                >
                <div v-if="errors.dataAplicacao" class="error-message">
                  <i class="fas fa-exclamation-circle"></i>
                  {{ errors.dataAplicacao }}
                </div>
              </div>

              <div class="form-group">
                <label for="dataReforco" class="form-label">
                  Data do Próximo Reforço
                  <i class="fas fa-calendar-alt"></i>
                </label>
                <input 
                  type="date" 
                  id="dataReforco"
                  v-model="form.dataReforco"
                  class="form-input"
                  :class="{ 'input-error': errors.dataReforco }"
                  :min="form.dataAplicacao || today"
                  @input="clearError('dataReforco')"
                >
                <div v-if="errors.dataReforco" class="error-message">
                  <i class="fas fa-exclamation-circle"></i>
                  {{ errors.dataReforco }}
                </div>
                <small class="form-hint">
                  <i class="fas fa-info-circle"></i>
                  Opcional - Deixe em branco se não houver reforço agendado
                </small>
              </div>
            </div>

            <!-- Ações do Formulário -->
            <div class="form-actions">
              <a :href="'/pets/' + petId" class="btn-secondary">
                <i class="fas fa-times"></i>
                Cancelar
              </a>
              <button type="submit" class="btn-primary" :disabled="saving">
                <span v-if="!saving">
                  <i class="fas fa-save"></i>
                  {{ isEditMode ? 'Atualizar Vacina' : 'Salvar Vacina' }}
                </span>
                <span v-else>
                  <i class="fas fa-spinner fa-spin"></i>
                  Salvando...
                </span>
              </button>
            </div>
          </form>
        </div>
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
            petId: null,
            vacinaId: null,
            isEditMode: false,
            pet: {
                nome: ''
            },
            form: {
                nomeVacina: '',
                dataAplicacao: '',
                dataReforco: ''
            },
            errors: {},
            tutorNome: '',
            loading: true,
            saving: false,
            alert: {
                show: false,
                type: '',
                message: '',
                icon: ''
            }
        };
    },
    computed: {
        today() {
            return new Date().toISOString().split('T')[0];
        }
    },
    mounted() {
        this.extractIds();
        this.loadData();
    },
    methods: {
        extractIds() {
            const pathParts = window.location.pathname.split('/');
            this.petId = pathParts[pathParts.indexOf('pets') + 1];

            // Verifica se é modo de edição
            const editarIndex = pathParts.indexOf('editar');
            if (editarIndex > -1) {
                this.isEditMode = true;
                this.vacinaId = pathParts[editarIndex - 1];
            }
        },

        async loadData() {
            try {
                // Carrega dados do pet
                const petResponse = await fetch(`/api/pets/${this.petId}`, {
                    credentials: 'include'
                });

                if (!petResponse.ok) {
                    throw new Error('Erro ao carregar dados do pet');
                }

                const petData = await petResponse.json();
                this.pet = petData.pet;
                this.tutorNome = petData.tutorNome || '';

                // Se for modo de edição, carrega dados da vacina
                if (this.isEditMode && this.vacinaId) {
                    const vacinaResponse = await fetch(`/api/pets/${this.petId}/vacinas/${this.vacinaId}`, {
                        credentials: 'include'
                    });

                    if (!vacinaResponse.ok) {
                        throw new Error('Erro ao carregar dados da vacina');
                    }

                    const vacinaData = await vacinaResponse.json();
                    this.form = {
                        nomeVacina: vacinaData.nomeVacina,
                        dataAplicacao: vacinaData.dataAplicacao,
                        dataReforco: vacinaData.dataReforco || ''
                    };
                }
            } catch (error) {
                console.error('Erro ao carregar dados:', error);
                this.showAlert('error', 'Erro ao carregar dados', 'fas fa-exclamation-circle');
            } finally {
                this.loading = false;
            }
        },

        validateForm() {
            this.errors = {};
            let isValid = true;

            if (!this.form.nomeVacina.trim()) {
                this.errors.nomeVacina = 'Nome da vacina é obrigatório';
                isValid = false;
            }

            if (!this.form.dataAplicacao) {
                this.errors.dataAplicacao = 'Data de aplicação é obrigatória';
                isValid = false;
            }

            // Valida se a data de aplicação não é futura
            if (this.form.dataAplicacao) {
                const dataAplicacao = new Date(this.form.dataAplicacao);
                const hoje = new Date();
                hoje.setHours(0, 0, 0, 0);

                if (dataAplicacao > hoje) {
                    this.errors.dataAplicacao = 'Data de aplicação não pode ser futura';
                    isValid = false;
                }
            }

            // Valida se a data de reforço é posterior à data de aplicação
            if (this.form.dataReforco && this.form.dataAplicacao) {
                const dataAplicacao = new Date(this.form.dataAplicacao);
                const dataReforco = new Date(this.form.dataReforco);

                if (dataReforco <= dataAplicacao) {
                    this.errors.dataReforco = 'Data do reforço deve ser posterior à data de aplicação';
                    isValid = false;
                }
            }

            return isValid;
        },

        clearError(field) {
            if (this.errors[field]) {
                delete this.errors[field];
            }
        },

        async submitForm() {
            if (!this.validateForm()) {
                this.showAlert('error', 'Por favor, corrija os erros no formulário', 'fas fa-exclamation-triangle');
                return;
            }

            this.saving = true;

            try {
                const url = this.isEditMode
                    ? `/api/pets/${this.petId}/vacinas/${this.vacinaId}`
                    : `/api/pets/${this.petId}/vacinas`;

                const method = this.isEditMode ? 'PUT' : 'POST';

                const response = await fetch(url, {
                    method: method,
                    headers: {
                        'Content-Type': 'application/json'
                    },
                    credentials: 'include',
                    body: JSON.stringify(this.form)
                });

                const data = await response.json();

                if (response.ok && data.sucesso) {
                    // Redireciona para a página de detalhes do pet com mensagem de sucesso
                    window.location.href = `/pets/${this.petId}?sucesso=${encodeURIComponent(data.mensagem)}`;
                } else {
                    this.showAlert('error', data.mensagem || 'Erro ao salvar vacina', 'fas fa-exclamation-circle');
                }
            } catch (error) {
                console.error('Erro ao salvar vacina:', error);
                this.showAlert('error', 'Erro ao conectar com o servidor', 'fas fa-exclamation-triangle');
            } finally {
                this.saving = false;
            }
        },

        showAlert(type, message, icon) {
            this.alert = {
                show: true,
                type: type,
                message: message,
                icon: icon
            };

            setTimeout(() => {
                this.alert.show = false;
            }, 5000);
        }
    }
};