// Componente Vue.js para Dashboard Moderno
const DashboardComponent = {
    name: 'DashboardComponent',
    template: `
    <div>
      <!-- Header Reutilizável -->
      <header-component :tutor-nome="dashboard.tutorNome"></header-component>
      
      <div class="dashboard-container main-content">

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
        <div class="kpi-icon success"> <i class="fas fa-syringe"></i> </div>
        <div class="kpi-content">
          <h3>Vacinas Dadas</h3>
          <div class="kpi-value">{{ dashboard.kpis.vacinasDadas }}</div>
        </div>
      </div>
      <div class="kpi-card">
        <div class="kpi-icon danger"> <i class="fas fa-exclamation-triangle"></i> </div>
        <div class="kpi-content">
          <h3>Vacinas Vencidas</h3>
          <div class="kpi-value">{{ dashboard.kpis.vacinasVencidas }}</div>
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
            <div class="vaccine-summary">
              <p class="vaccine-info">
                <i class="fas fa-syringe"></i>
                <span>{{ pet.totalVacinas || 0 }} {{ (pet.totalVacinas || 0) === 1 ? 'vacina' : 'vacinas' }}</span>
              </p>
              <div class="vaccine-badges">
                <span v-if="pet.vacinasVencidas > 0" class="badge badge-danger">
                  <i class="fas fa-exclamation-triangle"></i>
                  {{ pet.vacinasVencidas }} vencida{{ pet.vacinasVencidas > 1 ? 's' : '' }}
                </span>
                <span v-if="pet.vacinasProximas > 0" class="badge badge-warning">
                  <i class="fas fa-clock"></i>
                  {{ pet.vacinasProximas }} próxima{{ pet.vacinasProximas > 1 ? 's' : '' }}
                </span>
                <span v-if="pet.vacinasVencidas === 0 && pet.vacinasProximas === 0 && (pet.totalVacinas || 0) === 0" class="badge badge-neutral">
                  <i class="fas fa-info-circle"></i>
                  Nenhuma registrada
                </span>
                <span v-else-if="pet.vacinasVencidas === 0 && pet.vacinasProximas === 0 && (pet.totalVacinas || 0) > 0" class="badge badge-success">
                  <i class="fas fa-check-circle"></i>
                  Em dia
                </span>
              </div>
            </div>
          </div>
          <div class="pet-card-footer">
            <button @click="viewPetDetails(pet)" class="btn-secondary">
              <i class="fas fa-heartbeat"></i>
              Ver Histórico
            </button>
            <button @click="openAddVaccineModal(pet)" class="btn-primary-small">
              <i class="fas fa-plus"></i>
              Adicionar Vacina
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
                    <option v-if="petForm.especie && !loadingRacas" value="outro">Outro</option>
                  </select>
                </div>

                <div v-if="petForm.raca === 'outro'" class="form-group">
                  <label for="racaCustomizada" class="form-label required">Raça Personalizada</label>
                  <input
                    id="racaCustomizada"
                    v-model="petForm.racaCustomizada"
                    type="text"
                    class="form-input"
                    :class="{ 'input-error': formErrors.racaCustomizada }"
                    placeholder="Digite a raça do seu pet"
                    required
                  >
                  <span v-if="formErrors.racaCustomizada" class="error-message">{{ formErrors.racaCustomizada }}</span>
                </div>

                <div class="form-group">
                  <label for="dataNascimento" class="form-label required">Data de Nascimento</label>
                  <input
                    id="dataNascimento"
                    v-model="petForm.dataNascimento"
                    type="date"
                    class="form-input"
                    :class="{ 'input-error': formErrors.dataNascimento }"
                    :max="today"
                    required
                  >
                  <span v-if="formErrors.dataNascimento" class="error-message">{{ formErrors.dataNascimento }}</span>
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

      <!-- Modal de Adicionar Vacina -->
      <transition name="fade">
        <div v-if="showVaccineModal" @click.self="closeVaccineModal" class="modal-overlay">
          <div class="modal">
            <div class="modal-header">
              <h3>
                <i class="fas fa-syringe"></i>
                Adicionar Vacina - {{ selectedPet ? selectedPet.nome : '' }}
              </h3>
              <button @click="closeVaccineModal" class="btn-close">
                <i class="fas fa-times"></i>
              </button>
            </div>
            <div class="modal-body">
              <form @submit.prevent="saveVaccine">
                <div class="form-group">
                  <label for="vaccineModelo" class="form-label required">Selecione a Vacina</label>
                  <select
                    id="vaccineModelo"
                    v-model="vaccineForm.vacinaModeloId"
                    class="form-input"
                    :class="{ 'input-error': vaccineErrors.vacinaModeloId }"
                    @change="onVacinaModeloChange"
                    required
                  >
                    <option :value="null" disabled>Selecione uma vacina...</option>
                    <optgroup v-for="tipo in vacinasTipos" :key="tipo" :label="tipo">
                      <option 
                        v-for="vacina in getVacinasPorTipo(tipo)" 
                        :key="vacina.id" 
                        :value="vacina.id"
                        :title="vacina.descricao"
                      >
                        {{ vacina.nome }}
                      </option>
                    </optgroup>
                    <option value="outra">Outra...</option>
                  </select>
                  <span v-if="vaccineErrors.vacinaModeloId" class="error-message">{{ vaccineErrors.vacinaModeloId }}</span>
                </div>

                <div v-if="isOutraVacina" class="form-group">
                  <label for="vaccineNomeCustomizado" class="form-label required">Nome da Vacina (Customizado)</label>
                  <input
                    id="vaccineNomeCustomizado"
                    v-model="vaccineForm.nomeCustomizado"
                    type="text"
                    class="form-input"
                    :class="{ 'input-error': vaccineErrors.nomeCustomizado }"
                    placeholder="Digite o nome da vacina"
                    :required="isOutraVacina"
                  >
                  <span v-if="vaccineErrors.nomeCustomizado" class="error-message">{{ vaccineErrors.nomeCustomizado }}</span>
                </div>

                <div class="form-group">
                  <label for="vaccineLote" class="form-label">Lote da Vacina (Opcional)</label>
                  <input
                    id="vaccineLote"
                    v-model="vaccineForm.lote"
                    type="text"
                    class="form-input"
                    placeholder="Ex: L12345-2024"
                  >
                  <small class="form-hint">
                    <i class="fas fa-info-circle"></i>
                    Número do lote da vacina, se disponível
                  </small>
                </div>

                <div class="form-row">
                  <div class="form-group">
                    <label for="vaccineDataAplicacao" class="form-label required">Data de Aplicação</label>
                    <input
                      id="vaccineDataAplicacao"
                      v-model="vaccineForm.dataAplicacao"
                      type="date"
                      class="form-input"
                      :class="{ 'input-error': vaccineErrors.dataAplicacao }"
                      :max="today"
                      required
                    >
                    <span v-if="vaccineErrors.dataAplicacao" class="error-message">{{ vaccineErrors.dataAplicacao }}</span>
                  </div>

                  <div class="form-group">
                    <label for="vaccineDataReforco" class="form-label">Data do Reforço (Opcional)</label>
                    <input
                      id="vaccineDataReforco"
                      v-model="vaccineForm.dataReforco"
                      type="date"
                      class="form-input"
                      :class="{ 'input-error': vaccineErrors.dataReforco }"
                      :min="vaccineForm.dataAplicacao || today"
                    >
                    <span v-if="vaccineErrors.dataReforco" class="error-message">{{ vaccineErrors.dataReforco }}</span>
                    <small class="form-hint">
                      <i class="fas fa-info-circle"></i>
                      Deixe em branco se não houver reforço agendado
                    </small>
                  </div>
                </div>

                <div class="modal-footer">
                  <button type="button" @click="closeVaccineModal" class="btn-cancel">
                    Cancelar
                  </button>
                  <button type="submit" class="btn-primary" :disabled="savingVaccine">
                    <span v-if="!savingVaccine">
                      <i class="fas fa-save"></i>
                      Salvar Vacina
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
      
      <!-- Footer Reutilizável -->
      <footer-component></footer-component>

      <confirm-modal ref="confirmDeletePet"></confirm-modal>
    </div>
  `,
    components: {
        'header-component': HeaderComponent,
        'footer-component': FooterComponent,
        'confirm-modal': window.ConfirmModal
    },
    data() {
        return {
            dashboard: {
                pets: [],
                kpis: {
                    totalPets: 0,
                    vacinasDadas: 0,
                    vacinasVencidas: 0,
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
                racaCustomizada: '',
                dataNascimento: ''
            },
            formErrors: {},
            racas: [],
            loadingRacas: false,
            savingPet: false,
            showVaccineModal: false,
            selectedPet: null,
            vaccineForm: {
                vacinaModeloId: null,
                nomeCustomizado: '',
                dataAplicacao: '',
                dataReforco: '',
                lote: ''
            },
            vacinasModelo: [], // Lista de vacinas do catálogo
            vaccineErrors: {},
            savingVaccine: false,
            today: new Date().toISOString().split('T')[0],
            onboardingPrimeiroPetProcessado: false,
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
        },
        isOutraVacina() {
            return this.vaccineForm.vacinaModeloId === 'outra';
        },
        vacinasTipos() {
            // Obter tipos únicos das vacinas (ESSENCIAL e NAO_ESSENCIAL)
            const tipos = [...new Set(this.vacinasModelo.map(v => v.tipo))];
            // Ordenar para mostrar ESSENCIAL primeiro
            return tipos.sort((a, b) => {
                if (a === 'ESSENCIAL') return -1;
                if (b === 'ESSENCIAL') return 1;
                return 0;
            }).map(tipo => {
                return tipo === 'ESSENCIAL' ? 'Vacinas Essenciais' : 'Vacinas Não Essenciais';
            });
        }
    },
    mounted() {
        this.checkForSuccessMessage();
        this.loadDashboard();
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
                this.handlePrimeiroPetOnboarding();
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
                racaCustomizada: '',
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
                racaCustomizada: '',
                dataNascimento: pet.dataNascimento || ''
            };
            this.formErrors = {};
            this.showModal = true;

            // Carregar raças se já houver espécie selecionada
            if (pet.especie) {
                this.loadRacasForEdit(pet.raca);
            }
        },

        closeModal() {
            this.showModal = false;
            this.editingPet = null;
            this.petForm = {
                nome: '',
                especie: '',
                raca: '',
                racaCustomizada: '',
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
                    // Se não estiver editando um pet e o campo raça estiver vazio,
                    // define "Vira-lata (SRD)" como default se existir na lista
                    if (!this.editingPet && !this.petForm.raca) {
                        const viraLata = this.racas.find(r => r.name === 'Vira-lata (SRD)');
                        if (viraLata) {
                            this.petForm.raca = viraLata.name;
                        }
                    }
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

        async loadRacasForEdit(originalRaca) {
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
                    // Verifica se a raça original do pet está na lista de raças conhecidas
                    if (originalRaca) {
                        const isKnown = this.racas.some(r => r.name === originalRaca);
                        if (!isKnown) {
                            // Raça personalizada - define como "outro" e preenche o campo customizado
                            this.petForm.raca = 'outro';
                            this.petForm.racaCustomizada = originalRaca;
                        }
                    }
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

        isKnownRaca(raca, especie) {
            // Verifica se a raça está na lista de raças carregadas
            return this.racas.some(r => r.name === raca);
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

            // Valida raça customizada quando "outro" é selecionado
            if (this.petForm.raca === 'outro' && (!this.petForm.racaCustomizada || this.petForm.racaCustomizada.trim() === '')) {
                this.formErrors.racaCustomizada = 'Informe a raça do seu pet';
                isValid = false;
            }

            // Valida data de nascimento
            if (!this.petForm.dataNascimento) {
                this.formErrors.dataNascimento = 'Data de nascimento é obrigatória';
                isValid = false;
            } else {
                const dataNascimento = new Date(this.petForm.dataNascimento);
                const hoje = new Date();
                hoje.setHours(0, 0, 0, 0);
                if (dataNascimento > hoje) {
                    this.formErrors.dataNascimento = 'A data de nascimento não pode ser no futuro';
                    isValid = false;
                }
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

                // Prepara o payload com a raça correta
                const payload = {
                    nome: this.petForm.nome,
                    especie: this.petForm.especie,
                    raca: this.petForm.raca === 'outro' ? this.petForm.racaCustomizada : this.petForm.raca,
                    dataNascimento: this.petForm.dataNascimento
                };

                const response = await fetch(url, {
                    method: method,
                    headers: {
                        'Content-Type': 'application/json'
                    },
                    credentials: 'include',
                    body: JSON.stringify(payload)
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
            this.$refs.confirmDeletePet.open({
                titulo: 'Excluir Pet',
                mensagem: `Tem certeza que deseja excluir ${pet.nome}?`,
                confirmText: 'Excluir',
                cancelText: 'Cancelar',
                variant: 'danger',
                onConfirm: () => this.deletePet(pet)
            });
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

        openAddVaccineModal(pet) {
            this.selectedPet = pet;
            this.vaccineForm = {
                vacinaModeloId: null,
                nomeCustomizado: '',
                dataAplicacao: '',
                dataReforco: '',
                lote: ''
            };
            this.vaccineErrors = {};
            this.showVaccineModal = true;
            // Carregar catálogo de vacinas para o pet
            this.loadVacinasModelo(pet.id);
        },

        closeVaccineModal() {
            this.showVaccineModal = false;
            this.selectedPet = null;
            this.vaccineForm = {
                vacinaModeloId: null,
                nomeCustomizado: '',
                dataAplicacao: '',
                dataReforco: '',
                lote: ''
            };
            this.vaccineErrors = {};
        },

        async loadVacinasModelo(petId) {
            try {
                const response = await fetch(`/api/pets/${petId}/vacinas-modelo`, {
                    credentials: 'include'
                });

                if (!response.ok) {
                    throw new Error('Erro ao carregar catálogo de vacinas');
                }

                this.vacinasModelo = await response.json();
            } catch (error) {
                console.error('Erro ao carregar catálogo de vacinas:', error);
                // Não mostrar alerta, pois é uma funcionalidade secundária
            }
        },

        onVacinaModeloChange() {
            // Limpar nome customizado quando selecionar uma vacina do catálogo
            if (this.vaccineForm.vacinaModeloId !== 'outra') {
                this.vaccineForm.nomeCustomizado = '';
            }
        },

        async saveVaccine() {
            // Validação
            this.vaccineErrors = {};
            let hasError = false;

            if (!this.vaccineForm.vacinaModeloId) {
                this.vaccineErrors.vacinaModeloId = 'Selecione uma vacina';
                hasError = true;
            }

            if (this.vaccineForm.vacinaModeloId === 'outra') {
                if (!this.vaccineForm.nomeCustomizado || this.vaccineForm.nomeCustomizado.trim() === '') {
                    this.vaccineErrors.nomeCustomizado = 'Nome da vacina é obrigatório';
                    hasError = true;
                }
            }

            if (!this.vaccineForm.dataAplicacao) {
                this.vaccineErrors.dataAplicacao = 'Data de aplicação é obrigatória';
                hasError = true;
            }

            if (this.vaccineForm.dataReforco && this.vaccineForm.dataAplicacao) {
                if (new Date(this.vaccineForm.dataReforco) <= new Date(this.vaccineForm.dataAplicacao)) {
                    this.vaccineErrors.dataReforco = 'Data de reforço deve ser posterior à data de aplicação';
                    hasError = true;
                }
            }

            if (hasError) {
                return;
            }

            this.savingVaccine = true;

            try {
                // Preparar payload
                const payload = {
                    vacinaModeloId: this.vaccineForm.vacinaModeloId === 'outra' ? null : this.vaccineForm.vacinaModeloId,
                    nomeCustomizado: this.vaccineForm.vacinaModeloId === 'outra' ? this.vaccineForm.nomeCustomizado : null,
                    dataAplicacao: this.vaccineForm.dataAplicacao,
                    dataReforco: this.vaccineForm.dataReforco || null,
                    lote: this.vaccineForm.lote || null
                };

                const response = await fetch(`/api/pets/${this.selectedPet.id}/vacinas`, {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json'
                    },
                    credentials: 'include',
                    body: JSON.stringify(payload)
                });

                const data = await response.json();

                if (response.ok && data.sucesso) {
                    this.showAlert('success', data.mensagem, 'fas fa-check-circle');
                    this.closeVaccineModal();
                    this.loadDashboard(); // Recarregar para atualizar as estatísticas
                } else {
                    this.showAlert('error', data.mensagem || 'Erro ao cadastrar vacina', 'fas fa-exclamation-circle');
                }
            } catch (error) {
                console.error('Erro ao salvar vacina:', error);
                this.showAlert('error', 'Erro ao conectar com o servidor', 'fas fa-exclamation-triangle');
            } finally {
                this.savingVaccine = false;
            }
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
        },

        handlePrimeiroPetOnboarding() {
            if (this.onboardingPrimeiroPetProcessado || !this.isPrimeiroPetOnboarding()) {
                return;
            }

            this.onboardingPrimeiroPetProcessado = true;

            if (this.dashboard.kpis.totalPets === 0) {
                this.openAddModal();
                this.showAlert('info', 'Vamos comecar cadastrando o seu primeiro pet.', 'fas fa-paw');
            }

            this.clearOnboardingParam();
        },

        isPrimeiroPetOnboarding() {
            const urlParams = new URLSearchParams(window.location.search);
            return urlParams.get('onboarding') === 'primeiro-pet';
        },

        clearOnboardingParam() {
            const currentUrl = new URL(window.location.href);
            currentUrl.searchParams.delete('onboarding');
            const nextUrl = `${currentUrl.pathname}${currentUrl.search}${currentUrl.hash}`;
            window.history.replaceState({}, document.title, nextUrl || currentUrl.pathname);
        },

        getVacinasPorTipo(tipoLabel) {
            const tipo = tipoLabel === 'Vacinas Essenciais' ? 'ESSENCIAL' : 'NAO_ESSENCIAL';
            return this.vacinasModelo.filter(v => v.tipo === tipo);
        }
    }
};
