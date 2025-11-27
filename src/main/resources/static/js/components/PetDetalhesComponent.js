// Componente Vue.js para Detalhes do Pet
const PetDetalhesComponent = {
    name: 'PetDetalhesComponent',
    template: `
    <div>
      <!-- Header Reutilizável -->
      <header-component :tutor-nome="tutorNome"></header-component>
      
      <div class="pet-detalhes-container main-content">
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
            <li class="breadcrumb-item active" aria-current="page">
              <i class="fas fa-paw"></i> {{ pet.nome }}
            </li>
          </ol>
        </nav>

        <!-- Loading -->
        <div v-if="loading" class="loading">
          <div class="spinner"></div>
          <p>Carregando informações do pet...</p>
        </div>

        <!-- Conteúdo Principal -->
        <div v-else>
          <!-- Card de Informações do Pet -->
          <div class="pet-info-card">
            <div class="pet-header">
              <div class="pet-avatar">
                <i :class="getPetIcon(pet.especie)"></i>
              </div>
              <div class="pet-info">
                <h1 class="pet-name">{{ pet.nome }}</h1>
                <p class="pet-details">
                  <span class="detail-item">
                    <i class="fas fa-tag"></i>
                    {{ pet.especie }}
                  </span>
                  <span v-if="pet.raca" class="detail-item">
                    <i class="fas fa-paw"></i>
                    {{ pet.raca }}
                  </span>
                  <span v-if="pet.dataNascimento" class="detail-item">
                    <i class="fas fa-birthday-cake"></i>
                    {{ pet.idadeFormatada }}
                  </span>
                </p>
              </div>
              <div class="pet-actions">
                <button @click="gerarCarteiraDigital" class="btn-carteira" :disabled="gerandoCarteira">
                  <span v-if="!gerandoCarteira">
                    <i class="fas fa-id-card"></i>
                    Gerar Carteira Digital
                  </span>
                  <span v-else>
                    <i class="fas fa-spinner fa-spin"></i>
                    Gerando...
                  </span>
                </button>
              </div>
            </div>
          </div>

          <!-- Seção de Vacinas -->
          <div class="vaccines-section">
            <div class="section-header">
              <h2>
                <i class="fas fa-syringe"></i>
                Histórico de Vacinas
              </h2>
              <button @click="openAddVaccineModal" class="btn-primary">
                <i class="fas fa-plus"></i>
                Adicionar Vacina
              </button>
            </div>

            <!-- Empty State -->
            <div v-if="vacinas.length === 0" class="empty-state">
              <div class="empty-state-icon">
                <i class="fas fa-syringe"></i>
              </div>
              <h3>Nenhuma vacina cadastrada</h3>
              <p>Este pet ainda não possui vacinas no histórico.</p>
            </div>

            <!-- Lista de Vacinas -->
            <div v-else class="vaccines-grid">
              <div v-for="vacina in vacinas" :key="vacina.id" class="vaccine-card">
                <div class="vaccine-header">
                  <div class="vaccine-icon">
                    <i class="fas fa-syringe"></i>
                  </div>
                  <div class="vaccine-name">
                    <h3 :title="vacina.nomeVacina">{{ vacina.nomeVacina }}</h3>
                  </div>
                  <div class="vaccine-header-actions">
                    <button @click="openEditVaccineModal(vacina)" class="btn-icon-sm" title="Editar vacina">
                      <i class="fas fa-pencil-alt"></i>
                    </button>
                    <button @click="confirmDeleteVacina(vacina)" class="btn-icon-sm danger" title="Excluir vacina">
                      <i class="fas fa-trash-alt"></i>
                    </button>
                  </div>
                </div>
                <div class="vaccine-body">
                  <div class="vaccine-info">
                    <i class="fas fa-calendar-check"></i>
                    <div>
                      <span class="info-label">Data de Aplicação</span>
                      <span class="info-value">{{ formatDate(vacina.dataAplicacao) }}</span>
                    </div>
                  </div>
                  <div class="vaccine-info" v-if="vacina.dataReforco">
                    <i class="fas fa-calendar-alt"></i>
                    <div>
                      <span class="info-label">Próximo Reforço</span>
                      <span class="info-value" :class="{'reforco-vencido': isOverdue(vacina.dataReforco)}">
                        {{ formatDate(vacina.dataReforco) }}
                        <span v-if="isOverdue(vacina.dataReforco)" class="badge-vencido">
                          <i class="fas fa-exclamation-triangle"></i> Vencido
                        </span>
                        <span v-else-if="isUpcoming(vacina.dataReforco)" class="badge-proximo">
                          <i class="fas fa-clock"></i> Próximo
                        </span>
                      </span>
                    </div>
                  </div>
                  <div class="vaccine-info" v-else>
                    <i class="fas fa-calendar-times"></i>
                    <div>
                      <span class="info-label">Próximo Reforço</span>
                      <span class="info-value text-muted">Não agendado</span>
                    </div>
                  </div>
                  <div class="vaccine-info" v-if="vacina.lote">
                    <i class="fas fa-barcode"></i>
                    <div>
                      <span class="info-label">Lote</span>
                      <span class="info-value">{{ vacina.lote }}</span>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- Modal de Adicionar/Editar Vacina -->
      <transition name="fade">
        <div v-if="showVaccineModal" @click.self="closeVaccineModal" class="modal-overlay">
          <div class="modal">
            <div class="modal-header">
              <h3>
                <i class="fas fa-syringe"></i>
                {{ editingVaccine ? 'Editar Vacina' : 'Adicionar Nova Vacina' }}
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
                      {{ editingVaccine ? 'Atualizar Vacina' : 'Salvar Vacina' }}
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
      
      <!-- Footer Reutilizável -->
      <footer-component></footer-component>

      <confirm-modal ref="confirmDeleteVacina"></confirm-modal>
    </div>
    `,
    components: {
        'header-component': HeaderComponent,
        'footer-component': FooterComponent,
        'confirm-modal': window.ConfirmModal
    },
    data() {
        return {
            petId: null,
            pet: {
                nome: '',
                especie: '',
                raca: '',
                dataNascimento: null,
                idadeFormatada: ''
            },
            vacinas: [],
            vacinasModelo: [], // Lista de vacinas do catálogo
            tutorNome: '',
            loading: true,
            showVaccineModal: false,
            editingVaccine: null,
            vaccineForm: {
                vacinaModeloId: null,
                nomeCustomizado: '',
                dataAplicacao: '',
                dataReforco: '',
                lote: ''
            },
            vaccineErrors: {},
            savingVaccine: false,
            gerandoCarteira: false,
            today: new Date().toISOString().split('T')[0],
            alert: {
                show: false,
                type: '',
                message: '',
                icon: ''
            }
        };
    },
    mounted() {
        this.extractPetId();
        this.loadPetDetails();
        this.checkForSuccessMessage();
    },
    methods: {
        extractPetId() {
            const pathParts = window.location.pathname.split('/');
            this.petId = pathParts[pathParts.indexOf('pets') + 1];
        },

        async loadPetDetails() {
            try {
                const response = await fetch(`/api/pets/${this.petId}`, {
                    credentials: 'include'
                });

                if (!response.ok) {
                    throw new Error('Erro ao carregar detalhes do pet');
                }

                const data = await response.json();
                this.pet = data.pet;
                this.vacinas = data.vacinas || [];
                this.tutorNome = data.tutorNome || '';

                // Carregar catálogo de vacinas após obter os dados do pet
                await this.loadVacinasModelo();
            } catch (error) {
                console.error('Erro ao carregar pet:', error);
                this.showAlert('error', 'Erro ao carregar informações do pet', 'fas fa-exclamation-circle');
            } finally {
                this.loading = false;
            }
        },

        async loadVacinasModelo() {
            try {
                const response = await fetch(`/api/pets/${this.petId}/vacinas-modelo`, {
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

        confirmDeleteVacina(vacina) {
            this.$refs.confirmDeleteVacina.open({
                titulo: 'Excluir Vacina',
                mensagem: `Tem certeza que deseja excluir a vacina "${vacina.nomeVacina}"?`,
                confirmText: 'Excluir',
                cancelText: 'Cancelar',
                variant: 'danger',
                onConfirm: () => this.deleteVacina(vacina)
            });
        },

        async deleteVacina(vacina) {
            try {
                const response = await fetch(`/api/pets/${this.petId}/vacinas/${vacina.id}`, {
                    method: 'DELETE',
                    credentials: 'include'
                });

                if (response.ok) {
                    this.showAlert('success', 'Vacina excluída com sucesso!', 'fas fa-check-circle');
                    this.loadPetDetails();
                } else {
                    this.showAlert('error', 'Erro ao excluir vacina', 'fas fa-exclamation-circle');
                }
            } catch (error) {
                console.error('Erro ao excluir vacina:', error);
                this.showAlert('error', 'Erro ao conectar com o servidor', 'fas fa-exclamation-triangle');
            }
        },

        formatDate(dateString) {
            if (!dateString) return 'N/A';
            // Parse date as local date to avoid timezone issues
            const [year, month, day] = dateString.split('-');
            const date = new Date(year, month - 1, day);
            return date.toLocaleDateString('pt-BR');
        },

        isOverdue(dateString) {
            if (!dateString) return false;
            // Parse date as local date to avoid timezone issues
            const [year, month, day] = dateString.split('-');
            const date = new Date(year, month - 1, day);
            const today = new Date();
            today.setHours(0, 0, 0, 0);
            return date < today;
        },

        isUpcoming(dateString) {
            if (!dateString) return false;
            // Parse date as local date to avoid timezone issues
            const [year, month, day] = dateString.split('-');
            const date = new Date(year, month - 1, day);
            const today = new Date();
            today.setHours(0, 0, 0, 0);
            const thirtyDaysFromNow = new Date();
            thirtyDaysFromNow.setDate(today.getDate() + 30);
            thirtyDaysFromNow.setHours(0, 0, 0, 0);
            return date >= today && date <= thirtyDaysFromNow;
        },

        openAddVaccineModal() {
            this.editingVaccine = null;
            this.vaccineForm = {
                vacinaModeloId: null,
                nomeCustomizado: '',
                dataAplicacao: '',
                dataReforco: '',
                lote: ''
            };
            this.vaccineErrors = {};
            this.showVaccineModal = true;
        },

        openEditVaccineModal(vacina) {
            this.editingVaccine = vacina;
            this.vaccineForm = {
                vacinaModeloId: vacina.vacinaModeloId || (vacina.nomeCustomizado ? 'outra' : null),
                nomeCustomizado: vacina.nomeCustomizado || '',
                dataAplicacao: vacina.dataAplicacao,
                dataReforco: vacina.dataReforco || '',
                lote: vacina.lote || ''
            };
            this.vaccineErrors = {};
            this.showVaccineModal = true;
        },

        closeVaccineModal() {
            this.showVaccineModal = false;
            this.editingVaccine = null;
            this.vaccineForm = {
                vacinaModeloId: null,
                nomeCustomizado: '',
                dataAplicacao: '',
                dataReforco: '',
                lote: ''
            };
            this.vaccineErrors = {};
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
                const url = this.editingVaccine
                    ? `/api/pets/${this.petId}/vacinas/${this.editingVaccine.id}`
                    : `/api/pets/${this.petId}/vacinas`;
                const method = this.editingVaccine ? 'PUT' : 'POST';

                // Preparar payload
                const payload = {
                    vacinaModeloId: this.vaccineForm.vacinaModeloId === 'outra' ? null : this.vaccineForm.vacinaModeloId,
                    nomeCustomizado: this.vaccineForm.vacinaModeloId === 'outra' ? this.vaccineForm.nomeCustomizado : null,
                    dataAplicacao: this.vaccineForm.dataAplicacao,
                    dataReforco: this.vaccineForm.dataReforco || null,
                    lote: this.vaccineForm.lote || null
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
                    this.closeVaccineModal();
                    this.loadPetDetails(); // Recarregar para atualizar a lista
                } else {
                    this.showAlert('error', data.mensagem || 'Erro ao salvar vacina', 'fas fa-exclamation-circle');
                }
            } catch (error) {
                console.error('Erro ao salvar vacina:', error);
                this.showAlert('error', 'Erro ao conectar com o servidor', 'fas fa-exclamation-triangle');
            } finally {
                this.savingVaccine = false;
            }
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
                this.showAlert('success', decodeURIComponent(sucessoMsg), 'fas fa-check-circle');
            }
        },

        getVacinasPorTipo(tipoLabel) {
            const tipo = tipoLabel === 'Vacinas Essenciais' ? 'ESSENCIAL' : 'NAO_ESSENCIAL';
            return this.vacinasModelo.filter(v => v.tipo === tipo);
        },

        async gerarCarteiraDigital() {
            this.gerandoCarteira = true;
            try {
                const response = await fetch(`/api/pets/${this.petId}/carteira-digital`, {
                    credentials: 'include'
                });

                if (response.ok) {
                    const blob = await response.blob();
                    const url = window.URL.createObjectURL(blob);
                    const a = document.createElement('a');
                    a.href = url;
                    a.download = `carteira-${this.pet.nome.toLowerCase().replace(/[^a-z0-9]/g, '-')}.pdf`;
                    document.body.appendChild(a);
                    a.click();
                    document.body.removeChild(a);
                    window.URL.revokeObjectURL(url);

                    this.showAlert('success', 'Carteira digital gerada com sucesso!', 'fas fa-check-circle');
                } else {
                    this.showAlert('error', 'Erro ao gerar carteira digital', 'fas fa-exclamation-circle');
                }
            } catch (error) {
                console.error('Erro:', error);
                this.showAlert('error', 'Erro ao conectar com o servidor', 'fas fa-exclamation-triangle');
            } finally {
                this.gerandoCarteira = false;
            }
        }
    },
    computed: {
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
    }
};