// Componente Vue.js para Dashboard Moderno
const DashboardComponent = {
    name: 'DashboardComponent',
    template: `
    <div class="dashboard-container">
      <!-- Header do Dashboard -->
      <header class="dashboard-header">
        <div class="dashboard-title">
          <div>
            <h1>Meus Pets</h1>
            <p class="user-greeting">Olá, <strong>{{ dashboard.tutorNome }}</strong>! Gerencie seus pets aqui.</p>
          </div>
        </div>
        <div class="header-actions">
          <button @click="logout" class="btn-logout">
            <i class="fas fa-sign-out-alt"></i>
            Sair
          </button>
        </div>
      </header>

      <!-- Alertas -->
      <transition name="slide-fade">
        <div v-if="alert.show" :class="['alert', alert.type]">
          <i :class="alert.icon"></i>
          <span>{{ alert.message }}</span>
        </div>
      </transition>

      <!-- KPIs -->
      <div class="kpis-container">
        <div class="kpi-card">
          <div class="kpi-icon primary">
            <i class="fas fa-paw"></i>
          </div>
          <div class="kpi-content">
            <h3>Total de Pets</h3>
            <div class="kpi-value">{{ dashboard.kpis.totalPets }}</div>
          </div>
        </div>
        <div class="kpi-card">
          <div class="kpi-icon danger">
            <i class="fas fa-syringe"></i>
          </div>
          <div class="kpi-content">
            <h3>Vacinas Dadas</h3>
            <div class="kpi-value">{{ dashboard.kpis.vacinasDadas }}</div>
          </div>
        </div>
        <div class="kpi-card">
          <div class="kpi-icon success">
            <i class="fas fa-heartbeat"></i>
          </div>
          <div class="kpi-content">
            <h3>Registros de Saúde</h3>
            <div class="kpi-value">{{ dashboard.kpis.registrosSaude }}</div>
          </div>
        </div>
        <div class="kpi-card">
          <div class="kpi-icon warning">
            <i class="fas fa-calendar-alt"></i>
          </div>
          <div class="kpi-content">
            <h3>Visitas Marcadas</h3>
            <div class="kpi-value">{{ dashboard.kpis.visitasMarcadas }}</div>
          </div>
        </div>
      </div>

      <!-- Seção de Filtros e Ações -->
      <div class="pets-section-header">
        <div class="section-title-row">
          <h2>Seus Pets</h2>
          <button @click="openAddModal" class="btn-primary">
            <i class="fas fa-plus"></i>
            Adicionar Pet
          </button>
        </div>
        <div class="filters-container">
          <input 
            v-model="filters.busca" 
            @input="applyFilters"
            type="text" 
            class="form-input" 
            placeholder="Buscar pets..."
          >
          <select v-model="filters.especie" @change="applyFilters" class="form-select">
            <option value="">Todas as Espécies</option>
            <option value="Cachorro">Cachorro</option>
            <option value="Gato">Gato</option>
            <option value="Ave">Ave</option>
          </select>
        </div>
      </div>

      <!-- Loading -->
      <div v-if="loading" class="loading">
        <div class="spinner"></div>
      </div>

      <!-- Empty State -->
      <div v-else-if="!filteredPets.length && !loading" class="empty-state">
        <div class="empty-state-icon">
          <i class="fas fa-paw"></i>
        </div>
        <h2>{{ filters.busca || filters.especie ? 'Nenhum pet encontrado' : 'Você ainda não cadastrou nenhum pet' }}</h2>
        <p>{{ filters.busca || filters.especie ? 'Tente ajustar os filtros de busca' : 'Que tal começar agora?' }}</p>
        <button v-if="!filters.busca && !filters.especie" @click="openAddModal" class="btn-primary">
          <i class="fas fa-plus"></i>
          Cadastrar meu primeiro pet
        </button>
      </div>

      <!-- Grid de Pets -->
      <div v-else class="pets-grid">
        <div v-for="pet in filteredPets" :key="pet.id" class="pet-card">
          <div class="pet-card-header">
            <div class="pet-icon">
              <i :class="getPetIcon(pet.especie)"></i>
            </div>
            <div class="pet-actions">
              <button @click="openEditModal(pet)" class="btn-icon" title="Editar Pet">
                <i class="fas fa-pencil-alt"></i>
              </button>
              <button @click="confirmDelete(pet)" class="btn-icon danger" title="Excluir Pet">
                <i class="fas fa-trash-alt"></i>
              </button>
            </div>
          </div>
          <div class="pet-card-body">
            <h3>{{ pet.nome }}</h3>
            <p class="pet-info">
              <i class="fas fa-tag"></i>
              {{ pet.especie }}{{ pet.raca ? ' • ' + pet.raca : '' }}
            </p>
            <p v-if="pet.dataNascimento" class="pet-info">
              <i class="fas fa-birthday-cake"></i>
              {{ pet.idadeFormatada }}
            </p>
          </div>
          <div class="pet-card-footer">
            <button @click="viewPetDetails(pet)" class="btn-secondary">
              <i class="fas fa-syringe"></i>
              Vacinas
            </button>
            <button @click="viewPetDetails(pet)" class="btn-secondary">
              <i class="fas fa-user"></i>
              Perfil
            </button>
          </div>
        </div>
      </div>

      <!-- Modal de Adicionar/Editar Pet -->
      <transition name="fade">
        <div v-if="showModal" @click.self="closeModal" class="modal-overlay">
          <div class="modal">
            <div class="modal-header">
              <h3>{{ editingPet ? 'Editar dados de ' + editingPet.nome : 'Cadastrar Novo Pet' }}</h3>
              <button @click="closeModal" class="btn-close">
                <i class="fas fa-times"></i>
              </button>
            </div>
            <div class="modal-body">
              <form @submit.prevent="savePet">
                <div class="form-group">
                  <label for="nome" class="form-label required">Nome do Pet</label>
                  <input
                    id="nome"
                    v-model="petForm.nome"
                    type="text"
                    class="form-input"
                    :class="{ 'input-error': formErrors.nome }"
                    placeholder="Digite o nome do pet"
                    required
                  >
                  <span v-if="formErrors.nome" class="error-message">{{ formErrors.nome }}</span>
                </div>

                <div class="form-group">
                  <label for="especie" class="form-label required">Espécie</label>
                  <select
                    id="especie"
                    v-model="petForm.especie"
                    @change="loadRacas"
                    class="form-select"
                    :class="{ 'input-error': formErrors.especie }"
                    required
                  >
                    <option value="">Selecione...</option>
                    <option value="Cachorro">Cachorro</option>
                    <option value="Gato">Gato</option>
                  </select>
                  <span v-if="formErrors.especie" class="error-message">{{ formErrors.especie }}</span>
                </div>

                <div class="form-group">
                  <label for="raca" class="form-label">Raça</label>
                  <select
                    id="raca"
                    v-model="petForm.raca"
                    class="form-select"
                    :disabled="!petForm.especie || loadingRacas"
                  >
                    <option value="">{{ loadingRacas ? 'Carregando...' : petForm.especie ? 'Selecione a raça' : 'Selecione uma espécie primeiro' }}</option>
                    <option v-for="raca in racas" :key="raca.name" :value="raca.name">
                      {{ raca.name }}
                    </option>
                  </select>
                </div>

                <div class="form-group">
                  <label for="dataNascimento" class="form-label">Data de Nascimento</label>
                  <input
                    id="dataNascimento"
                    v-model="petForm.dataNascimento"
                    type="date"
                    class="form-input"
                  >
                </div>

                <div class="modal-footer">
                  <button type="button" @click="closeModal" class="btn-cancel">
                    Cancelar
                  </button>
                  <button type="submit" class="btn-primary" :disabled="savingPet">
                    <span v-if="!savingPet">
                      <i class="fas fa-save"></i>
                      Salvar Pet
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
        </div>
      </transition>
    </div>
  `,
    data() {
        return {
            dashboard: {
                pets: [],
                kpis: {
                    totalPets: 0,
                    vacinasDadas: 0,
                    registrosSaude: 0,
                    visitasMarcadas: 0
                },
                tutorNome: ''
            },
            filters: {
                busca: '',
                especie: ''
            },
            loading: true,
            showModal: false,
            editingPet: null,
            petForm: {
                nome: '',
                especie: '',
                raca: '',
                dataNascimento: ''
            },
            formErrors: {},
            racas: [],
            loadingRacas: false,
            savingPet: false,
            alert: {
                show: false,
                type: 'success',
                message: '',
                icon: ''
            }
        };
    },
    computed: {
        filteredPets() {
            return this.dashboard.pets;
        }
    },
    mounted() {
        this.loadDashboard();
        this.checkForSuccessMessage();
    },
    methods: {
        async loadDashboard() {
            this.loading = true;
            try {
                const url = `/api/dashboard?especie=${this.filters.especie}&busca=${this.filters.busca}`;
                const response = await fetch(url, {
                    credentials: 'include'
                });

                if (!response.ok) {
                    throw new Error('Erro ao carregar dashboard');
                }

                this.dashboard = await response.json();
            } catch (error) {
                console.error('Erro ao carregar dashboard:', error);
                this.showAlert('error', 'Erro ao carregar dados do dashboard', 'fas fa-exclamation-circle');
            } finally {
                this.loading = false;
            }
        },

        applyFilters() {
            this.loadDashboard();
        },

        openAddModal() {
            this.editingPet = null;
            this.petForm = {
                nome: '',
                especie: '',
                raca: '',
                dataNascimento: ''
            };
            this.formErrors = {};
            this.racas = [];
            this.showModal = true;
        },

        openEditModal(pet) {
            this.editingPet = pet;
            this.petForm = {
                nome: pet.nome,
                especie: pet.especie,
                raca: pet.raca || '',
                dataNascimento: pet.dataNascimento || ''
            };
            this.formErrors = {};
            this.showModal = true;

            // Carregar raças se já houver espécie selecionada
            if (pet.especie) {
                this.loadRacas();
            }
        },

        closeModal() {
            this.showModal = false;
            this.editingPet = null;
            this.petForm = {
                nome: '',
                especie: '',
                raca: '',
                dataNascimento: ''
            };
            this.formErrors = {};
        },

        async loadRacas() {
            if (!this.petForm.especie) {
                this.racas = [];
                return;
            }

            this.loadingRacas = true;
            try {
                const response = await fetch(`/api/racas?especie=${this.petForm.especie}`, {
                    credentials: 'include'
                });

                if (response.ok) {
                    this.racas = await response.json();
                } else {
                    this.racas = [];
                }
            } catch (error) {
                console.error('Erro ao carregar raças:', error);
                this.racas = [];
            } finally {
                this.loadingRacas = false;
            }
        },

        validateForm() {
            this.formErrors = {};
            let isValid = true;

            if (!this.petForm.nome || this.petForm.nome.trim() === '') {
                this.formErrors.nome = 'Nome do pet é obrigatório';
                isValid = false;
            }

            if (!this.petForm.especie) {
                this.formErrors.especie = 'Espécie é obrigatória';
                isValid = false;
            }

            return isValid;
        },

        async savePet() {
            if (!this.validateForm()) {
                return;
            }

            this.savingPet = true;

            try {
                const url = this.editingPet
                    ? `/api/dashboard/pets/${this.editingPet.id}`
                    : '/api/dashboard/pets';

                const method = this.editingPet ? 'PUT' : 'POST';

                const response = await fetch(url, {
                    method: method,
                    headers: {
                        'Content-Type': 'application/json'
                    },
                    credentials: 'include',
                    body: JSON.stringify(this.petForm)
                });

                const data = await response.json();

                if (response.ok && data.sucesso) {
                    this.showAlert('success', data.mensagem, 'fas fa-check-circle');
                    this.closeModal();
                    this.loadDashboard();
                } else {
                    this.showAlert('error', data.mensagem || 'Erro ao salvar pet', 'fas fa-exclamation-circle');
                }
            } catch (error) {
                console.error('Erro ao salvar pet:', error);
                this.showAlert('error', 'Erro ao conectar com o servidor', 'fas fa-exclamation-triangle');
            } finally {
                this.savingPet = false;
            }
        },

        confirmDelete(pet) {
            if (confirm(`Tem certeza que deseja excluir ${pet.nome}?`)) {
                this.deletePet(pet);
            }
        },

        async deletePet(pet) {
            try {
                const response = await fetch(`/api/dashboard/pets/${pet.id}`, {
                    method: 'DELETE',
                    credentials: 'include'
                });

                const data = await response.json();

                if (response.ok && data.sucesso) {
                    this.showAlert('success', data.mensagem, 'fas fa-check-circle');
                    this.loadDashboard();
                } else {
                    this.showAlert('error', data.mensagem || 'Erro ao excluir pet', 'fas fa-exclamation-circle');
                }
            } catch (error) {
                console.error('Erro ao excluir pet:', error);
                this.showAlert('error', 'Erro ao conectar com o servidor', 'fas fa-exclamation-triangle');
            }
        },

        viewPetDetails(pet) {
            // Redireciona para a página de detalhes do pet
            window.location.href = `/pets/${pet.id}`;
        },

        logout() {
            // Criar formulário e submeter para logout
            const form = document.createElement('form');
            form.method = 'POST';
            form.action = '/logout';
            document.body.appendChild(form);
            form.submit();
        },

        getPetIcon(especie) {
            const icons = {
                'Cachorro': 'fas fa-dog',
                'Gato': 'fas fa-cat',
                'Ave': 'fas fa-dove'
            };
            return icons[especie] || 'fas fa-paw';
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
        },

        checkForSuccessMessage() {
            const urlParams = new URLSearchParams(window.location.search);
            const sucessoMsg = urlParams.get('sucesso');
            if (sucessoMsg) {
                this.showAlert('success', sucessoMsg, 'fas fa-check-circle');
            }
        }
    }
};