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
            <p v-if="vacinas.length > 1" class="section-helper">
              Agrupado por vacina. Cada bloco destaca a próxima ação e deixa o histórico anterior mais leve.
            </p>

            <!-- Empty State -->
            <div v-if="vacinas.length === 0" class="empty-state">
              <div class="empty-state-icon">
                <i class="fas fa-syringe"></i>
              </div>
              <h3>Nenhuma vacina cadastrada</h3>
              <p>Este pet ainda não possui vacinas no histórico.</p>
            </div>

            <!-- Lista de Vacinas -->
            <div v-else class="vaccine-groups">
              <details
                v-for="grupo in vacinaGroups"
                :key="grupo.key"
                class="vaccine-group"
                :open="!!grupo.proximaDose"
              >
                <summary class="vaccine-group-summary">
                  <div class="group-summary-main">
                    <div class="vaccine-icon">
                      <i class="fas fa-syringe"></i>
                    </div>
                    <div class="group-summary-text">
                      <h3>{{ grupo.nomeVacina }}</h3>
                      <div class="group-summary-meta">
                        <span class="group-chip">{{ grupo.totalDoses }} dose{{ grupo.totalDoses > 1 ? 's' : '' }}</span>
                        <span class="group-chip" v-if="grupo.proximaDose">
                          Reforço em {{ formatDate(grupo.proximaDose.dataReforco) }}
                        </span>
                        <span class="group-chip muted" v-else>
                          Carteira desta vacina em dia
                        </span>
                      </div>
                    </div>
                  </div>
                  <div class="group-summary-side">
                    <span :class="['vaccine-status-badge', getGroupStatusMeta(grupo).className]">
                      {{ getGroupStatusMeta(grupo).label }}
                    </span>
                    <i class="fas fa-chevron-down group-summary-arrow"></i>
                  </div>
                </summary>

                <div class="vaccine-group-body">
                  <div :class="['group-next-dose', { 'is-actionable': grupo.proximaDose && grupo.proximaDose.podeConcluirReforco }]">
                    <div class="group-panel-header">
                      <h4>{{ grupo.proximaDose ? 'Próxima ação' : 'Resumo desta vacina' }}</h4>
                      <div class="dose-row-side">
                        <span v-if="grupo.proximaDose" :class="['vaccine-status-badge', getGroupStatusMeta(grupo).className]">
                          {{ getGroupStatusMeta(grupo).label }}
                        </span>
                        <div v-if="grupo.proximaDose" class="dose-row-actions">
                          <button @click="openEditVaccineModal(grupo.proximaDose)" class="btn-icon-sm" title="Editar vacina">
                            <i class="fas fa-pencil-alt"></i>
                          </button>
                          <button @click="confirmDeleteVacina(grupo.proximaDose)" class="btn-icon-sm danger" title="Excluir vacina">
                            <i class="fas fa-trash-alt"></i>
                          </button>
                        </div>
                      </div>
                    </div>

                    <div v-if="grupo.proximaDose" class="group-next-dose-content">
                      <div class="vaccine-info">
                        <i class="fas fa-calendar-check"></i>
                        <div>
                          <span class="info-label">Dose base</span>
                          <span class="info-value">{{ formatDate(grupo.proximaDose.dataAplicacao) }}</span>
                        </div>
                      </div>
                      <div class="vaccine-info">
                        <i class="fas fa-calendar-alt"></i>
                        <div>
                          <span class="info-label">Reforço previsto</span>
                          <span class="info-value" :class="{'reforco-vencido': isOverdue(grupo.proximaDose.dataReforco)}">
                            {{ formatDate(grupo.proximaDose.dataReforco) }}
                            <span v-if="isOverdue(grupo.proximaDose.dataReforco)" class="badge-vencido">
                              <i class="fas fa-exclamation-triangle"></i> Vencido
                            </span>
                            <span v-else-if="isUpcoming(grupo.proximaDose.dataReforco)" class="badge-proximo">
                              <i class="fas fa-clock"></i> Próximo
                            </span>
                          </span>
                        </div>
                      </div>
                      <span v-if="grupo.proximaDose.podeConcluirReforco" class="reforco-helper helper-success">
                        <i class="fas fa-check-circle"></i>
                        Essa é a dose pronta para registrar agora.
                      </span>
                      <span v-else class="reforco-helper helper-muted">
                        <i class="fas fa-calendar-day"></i>
                        Disponível para registro a partir de {{ formatDate(grupo.proximaDose.dataReforco) }}
                      </span>
                      <button
                        v-if="grupo.proximaDose.podeConcluirReforco"
                        @click="openConcluirReforcoModal(grupo.proximaDose)"
                        type="button"
                        class="btn-primary btn-next-action"
                      >
                        <i class="fas fa-check-circle"></i>
                        Registrar reforço aplicado
                      </button>
                    </div>

                    <div v-else class="group-empty-state">
                      <i class="fas fa-check-circle"></i>
                      <span>Nenhum reforço pendente agora. Use o histórico ao lado para consultar as doses registradas.</span>
                    </div>
                  </div>

                  <div class="group-history">
                    <div class="group-panel-header">
                      <h4>{{ grupo.proximaDose ? 'Doses anteriores' : 'Histórico desta vacina' }}</h4>
                      <span v-if="getHistoricoExibidoTotal(grupo) > 0" class="group-history-count">
                        {{ getHistoricoExibidoTotal(grupo) }} registro{{ getHistoricoExibidoTotal(grupo) > 1 ? 's' : '' }}
                      </span>
                    </div>

                    <div v-if="getHistoricoExibido(grupo).length > 0" class="dose-list">
                      <div v-for="vacina in getHistoricoExibido(grupo)" :key="vacina.id" class="dose-row">
                        <div class="dose-row-main">
                          <div class="dose-row-title">
                            Dose aplicada em {{ formatDate(vacina.dataAplicacao) }}
                          </div>
                          <div class="dose-row-meta">
                            <span v-if="vacina.dataReforco">
                              Reforço previsto: {{ formatDate(vacina.dataReforco) }}
                            </span>
                            <span v-else>
                              Sem reforço agendado
                            </span>
                            <span v-if="vacina.statusReforco === 'CONCLUIDO'">
                              Reforço registrado em {{ formatDate(vacina.dataConclusaoReforco) }}
                            </span>
                            <span v-if="vacina.lote">
                              Lote: {{ vacina.lote }}
                            </span>
                          </div>
                        </div>
                        <div class="dose-row-side">
                          <span v-if="shouldShowHistoryBadge(vacina)" :class="['vaccine-status-badge', getStatusMeta(vacina).className]">
                            {{ getStatusMeta(vacina).label }}
                          </span>
                          <div class="dose-row-actions">
                            <button @click="openEditVaccineModal(vacina)" class="btn-icon-sm" title="Editar vacina">
                              <i class="fas fa-pencil-alt"></i>
                            </button>
                            <button @click="confirmDeleteVacina(vacina)" class="btn-icon-sm danger" title="Excluir vacina">
                              <i class="fas fa-trash-alt"></i>
                            </button>
                          </div>
                        </div>
                      </div>
                    </div>
                    <button
                      v-if="shouldShowHistoryToggle(grupo)"
                      type="button"
                      class="btn-history-toggle"
                      @click="toggleHistoryGroup(grupo.key)"
                    >
                      {{ isHistoryExpanded(grupo.key)
                        ? 'Mostrar menos'
                        : getHistoryToggleLabel(grupo) }}
                    </button>
                    <div v-if="getHistoricoExibido(grupo).length === 0" class="dose-list-empty">
                      <i class="fas fa-syringe"></i>
                      <span>Esta é a primeira dose registrada desta vacina.</span>
                    </div>
                  </div>
                </div>
              </details>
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
                {{ editingVaccine ? 'Editar Vacina' : completionSourceVaccine ? 'Registrar Reforço desta Dose' : 'Adicionar Nova Vacina' }}
              </h3>
              <button @click="closeVaccineModal" class="btn-close">
                <i class="fas fa-times"></i>
              </button>
            </div>
            <div class="modal-body">
              <form @submit.prevent="saveVaccine">
                <div v-if="completionSourceVaccine && !editingVaccine" class="completion-banner">
                  <i class="fas fa-info-circle"></i>
                  <span>
                    Você está registrando o reforço da dose de <strong>{{ completionSourceVaccine.nomeVacina }}</strong>
                    aplicada em {{ formatDate(completionSourceVaccine.dataAplicacao) }}. Isso criará uma nova dose no histórico.
                  </span>
                </div>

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
                      {{ editingVaccine ? 'Atualizar Vacina' : completionSourceVaccine ? 'Salvar Reforço desta Dose' : 'Salvar Vacina' }}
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
            vacinaGroups: [],
            vacinasModelo: [], // Lista de vacinas do catálogo
            tutorNome: '',
            loading: true,
            showVaccineModal: false,
            editingVaccine: null,
            completionSourceVaccine: null,
            historyPreviewLimit: 2,
            expandedHistoryGroups: {},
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
            today: '',
            alert: {
                show: false,
                type: '',
                message: '',
                icon: ''
            }
        };
    },
    mounted() {
        this.today = this.getTodayLocalDate();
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
                this.vacinaGroups = data.vacinaGroups || [];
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

        getHistoricoExibido(grupo) {
            const historico = this.getHistoricoExibidoCompleto(grupo);

            if (historico.length <= this.historyPreviewLimit || this.isHistoryExpanded(grupo?.key)) {
                return historico;
            }

            return historico.slice(0, this.historyPreviewLimit);
        },

        getHistoricoExibidoCompleto(grupo) {
            if (!grupo || !Array.isArray(grupo.doses)) {
                return [];
            }

            if (!grupo.proximaDose) {
                return grupo.doses;
            }

            return grupo.doses.filter((vacina) => vacina.id !== grupo.proximaDose.id);
        },

        getHistoricoExibidoTotal(grupo) {
            return this.getHistoricoExibidoCompleto(grupo).length;
        },

        shouldShowHistoryToggle(grupo) {
            return this.getHistoricoExibidoTotal(grupo) > this.historyPreviewLimit;
        },

        getHistoryToggleLabel(grupo) {
            const hiddenCount = this.getHistoricoExibidoTotal(grupo) - this.historyPreviewLimit;
            return `Ver mais ${hiddenCount} dose${hiddenCount > 1 ? 's' : ''}`;
        },

        isHistoryExpanded(groupKey) {
            return !!this.expandedHistoryGroups[groupKey];
        },

        toggleHistoryGroup(groupKey) {
            this.expandedHistoryGroups = {
                ...this.expandedHistoryGroups,
                [groupKey]: !this.expandedHistoryGroups[groupKey]
            };
        },

        shouldShowHistoryBadge(vacina) {
            return vacina?.statusReforco === 'CONCLUIDO';
        },

        getGroupStatusMeta(grupo) {
            switch (grupo?.statusGrupo) {
                case 'REFORCO_ATRASADO':
                    return { label: 'Reforço pendente', className: 'status-pendente' };
                case 'REGISTRAR_HOJE':
                    return { label: 'Registrar hoje', className: 'status-hoje' };
                case 'REFORCO_AGENDADO':
                    return { label: 'Reforço agendado', className: 'status-agendado' };
                case 'HISTORICO_EM_DIA':
                    return { label: 'Histórico em dia', className: 'status-concluido' };
                default:
                    return { label: 'Sem pendências', className: 'status-sem-reforco' };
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

        parseLocalDate(dateString) {
            if (!dateString) return null;
            const [year, month, day] = dateString.split('-');
            return new Date(year, month - 1, day);
        },

        getTodayLocalDate() {
            const today = new Date();
            const timezoneOffsetInMs = today.getTimezoneOffset() * 60 * 1000;
            return new Date(today.getTime() - timezoneOffsetInMs).toISOString().split('T')[0];
        },

        formatDate(dateString) {
            const date = this.parseLocalDate(dateString);
            if (!date) return 'N/A';
            return date.toLocaleDateString('pt-BR');
        },

        isOverdue(dateString) {
            const date = this.parseLocalDate(dateString);
            if (!date) return false;
            const today = new Date();
            today.setHours(0, 0, 0, 0);
            return date < today;
        },

        isUpcoming(dateString) {
            const date = this.parseLocalDate(dateString);
            if (!date) return false;
            const today = new Date();
            today.setHours(0, 0, 0, 0);
            const thirtyDaysFromNow = new Date();
            thirtyDaysFromNow.setDate(today.getDate() + 30);
            thirtyDaysFromNow.setHours(0, 0, 0, 0);
            return date >= today && date <= thirtyDaysFromNow;
        },

        isFuture(dateString) {
            const date = this.parseLocalDate(dateString);
            if (!date) return false;
            const today = new Date();
            today.setHours(0, 0, 0, 0);
            return date > today;
        },

        getStatusMeta(vacina) {
            if (!vacina) {
                return { label: 'Sem dados', className: 'status-sem-reforco' };
            }

            if (vacina.statusReforco === 'CONCLUIDO') {
                return { label: 'Reforço concluído', className: 'status-concluido' };
            }

            if (vacina.statusReforco === 'PENDENTE' && vacina.podeConcluirReforco) {
                return this.isOverdue(vacina.dataReforco)
                    ? { label: 'Reforço pendente', className: 'status-pendente' }
                    : { label: 'Registrar hoje', className: 'status-hoje' };
            }

            if (vacina.statusReforco === 'PENDENTE' && this.isFuture(vacina.dataReforco)) {
                return { label: 'Reforço agendado', className: 'status-agendado' };
            }

            return { label: 'Sem reforço', className: 'status-sem-reforco' };
        },

        openAddVaccineModal() {
            this.editingVaccine = null;
            this.completionSourceVaccine = null;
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

        openConcluirReforcoModal(vacina) {
            this.editingVaccine = null;
            this.completionSourceVaccine = vacina;
            this.vaccineForm = {
                vacinaModeloId: vacina.vacinaModeloId || (vacina.nomeCustomizado ? 'outra' : null),
                nomeCustomizado: vacina.nomeCustomizado || '',
                dataAplicacao: this.today,
                dataReforco: '',
                lote: ''
            };
            this.vaccineErrors = {};
            this.showVaccineModal = true;
        },

        openEditVaccineModal(vacina) {
            this.editingVaccine = vacina;
            this.completionSourceVaccine = null;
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
            this.completionSourceVaccine = null;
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
            const isConfirmingReforco = !!this.completionSourceVaccine && !this.editingVaccine;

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
            } else if (this.parseLocalDate(this.vaccineForm.dataAplicacao) > this.parseLocalDate(this.today)) {
                this.vaccineErrors.dataAplicacao = 'Data de aplicação não pode ser no futuro';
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
                    const mensagemSucesso = isConfirmingReforco
                        ? 'Reforço registrado com sucesso! A dose anterior foi concluída no histórico.'
                        : data.mensagem;
                    this.showAlert('success', mensagemSucesso, 'fas fa-check-circle');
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
