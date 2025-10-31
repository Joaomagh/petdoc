// Componente Vue.js para Edição de Perfil Moderno
const ProfileComponent = {
    name: 'ProfileComponent',
    template: `
    <div>
      <!-- Header Reutilizável -->
      <header-component :tutor-nome="profile.nome"></header-component>
      
      <div class="profile-container main-content">
        <!-- Título da Página -->
        <div class="page-header">
          <h1>
            <i class="fas fa-user-edit"></i>
            Editar Perfil
          </h1>
          <p class="page-subtitle">Gerencie suas informações pessoais e segurança</p>
        </div>

        <!-- Alertas -->
        <transition name="slide-fade">
          <div v-if="alert.show" :class="['alert', alert.type]">
            <i :class="alert.icon"></i>
            <span>{{ alert.message }}</span>
          </div>
        </transition>

        <!-- Grid de Cards -->
        <div class="profile-grid">
          <!-- Card: Dados Pessoais -->
          <div class="profile-card">
            <div class="card-header">
              <div class="card-title">
                <i class="fas fa-user"></i>
                <h2>Dados Pessoais</h2>
              </div>
            </div>
            <div class="card-body">
              <form @submit.prevent="atualizarDados">
                <div class="form-group">
                  <label for="nome" class="form-label">
                    <i class="fas fa-signature"></i>
                    Nome Completo
                  </label>
                  <input
                    id="nome"
                    v-model="dadosForm.nome"
                    type="text"
                    class="form-input"
                    :class="{ 'input-error': dadosErrors.nome }"
                    placeholder="Digite seu nome completo"
                    required
                    :disabled="loadingDados"
                  >
                  <span v-if="dadosErrors.nome" class="error-message">{{ dadosErrors.nome }}</span>
                </div>

                <div class="form-group">
                  <label for="email" class="form-label">
                    <i class="fas fa-envelope"></i>
                    E-mail
                  </label>
                  <input
                    id="email"
                    v-model="dadosForm.email"
                    type="email"
                    class="form-input"
                    :class="{ 'input-error': dadosErrors.email }"
                    placeholder="seu@email.com"
                    required
                    :disabled="loadingDados"
                  >
                  <span v-if="dadosErrors.email" class="error-message">{{ dadosErrors.email }}</span>
                </div>

                <button type="submit" class="btn-primary" :disabled="loadingDados">
                  <span v-if="!loadingDados">
                    <i class="fas fa-save"></i>
                    Salvar Dados
                  </span>
                  <span v-else>
                    <i class="fas fa-spinner fa-spin"></i>
                    Salvando...
                  </span>
                </button>
              </form>
            </div>
          </div>

          <!-- Card: Alterar Senha -->
          <div class="profile-card">
            <div class="card-header">
              <div class="card-title">
                <i class="fas fa-lock"></i>
                <h2>Alterar Senha</h2>
              </div>
            </div>
            <div class="card-body">
              <form @submit.prevent="alterarSenha">
                <div class="form-group">
                  <label for="senhaAtual" class="form-label">
                    <i class="fas fa-key"></i>
                    Senha Atual
                  </label>
                  <div class="password-input-wrapper">
                    <input
                      id="senhaAtual"
                      v-model="senhaForm.senhaAtual"
                      :type="showCurrentPassword ? 'text' : 'password'"
                      class="form-input"
                      :class="{ 'input-error': senhaErrors.senhaAtual }"
                      placeholder="Digite sua senha atual"
                      required
                      :disabled="loadingSenha"
                    >
                    <button
                      type="button"
                      @click="showCurrentPassword = !showCurrentPassword"
                      class="password-toggle"
                      :aria-label="showCurrentPassword ? 'Ocultar senha' : 'Mostrar senha'"
                    >
                      <i :class="showCurrentPassword ? 'fas fa-eye-slash' : 'fas fa-eye'"></i>
                    </button>
                  </div>
                  <span v-if="senhaErrors.senhaAtual" class="error-message">{{ senhaErrors.senhaAtual }}</span>
                </div>

                <div class="form-group">
                  <label for="novaSenha" class="form-label">
                    <i class="fas fa-lock"></i>
                    Nova Senha
                  </label>
                  <div class="password-input-wrapper">
                    <input
                      id="novaSenha"
                      v-model="senhaForm.novaSenha"
                      :type="showNewPassword ? 'text' : 'password'"
                      class="form-input"
                      :class="{ 'input-error': senhaErrors.novaSenha }"
                      placeholder="Digite sua nova senha"
                      required
                      :disabled="loadingSenha"
                    >
                    <button
                      type="button"
                      @click="showNewPassword = !showNewPassword"
                      class="password-toggle"
                      :aria-label="showNewPassword ? 'Ocultar senha' : 'Mostrar senha'"
                    >
                      <i :class="showNewPassword ? 'fas fa-eye-slash' : 'fas fa-eye'"></i>
                    </button>
                  </div>
                  <span v-if="senhaErrors.novaSenha" class="error-message">{{ senhaErrors.novaSenha }}</span>
                  <small class="form-hint">
                    <i class="fas fa-info-circle"></i>
                    A senha deve ter no mínimo 3 caracteres
                  </small>
                </div>

                <div class="form-group">
                  <label for="confirmarSenha" class="form-label">
                    <i class="fas fa-check-circle"></i>
                    Confirmar Nova Senha
                  </label>
                  <div class="password-input-wrapper">
                    <input
                      id="confirmarSenha"
                      v-model="senhaForm.confirmarSenha"
                      :type="showConfirmPassword ? 'text' : 'password'"
                      class="form-input"
                      :class="{ 'input-error': senhaErrors.confirmarSenha }"
                      placeholder="Digite novamente a nova senha"
                      required
                      :disabled="loadingSenha"
                    >
                    <button
                      type="button"
                      @click="showConfirmPassword = !showConfirmPassword"
                      class="password-toggle"
                      :aria-label="showConfirmPassword ? 'Ocultar senha' : 'Mostrar senha'"
                    >
                      <i :class="showConfirmPassword ? 'fas fa-eye-slash' : 'fas fa-eye'"></i>
                    </button>
                  </div>
                  <span v-if="senhaErrors.confirmarSenha" class="error-message">{{ senhaErrors.confirmarSenha }}</span>
                </div>

                <button type="submit" class="btn-primary" :disabled="loadingSenha">
                  <span v-if="!loadingSenha">
                    <i class="fas fa-shield-alt"></i>
                    Alterar Senha
                  </span>
                  <span v-else>
                    <i class="fas fa-spinner fa-spin"></i>
                    Alterando...
                  </span>
                </button>
              </form>
            </div>
          </div>
        </div>

        <!-- Botão Voltar -->
        <div class="back-button-container">
          <a href="/dashboard" class="btn-back">
            <i class="fas fa-arrow-left"></i>
            Voltar ao Dashboard
          </a>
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
            profile: {
                nome: '',
                email: ''
            },
            dadosForm: {
                nome: '',
                email: ''
            },
            dadosErrors: {},
            loadingDados: false,
            senhaForm: {
                senhaAtual: '',
                novaSenha: '',
                confirmarSenha: ''
            },
            senhaErrors: {},
            loadingSenha: false,
            showCurrentPassword: false,
            showNewPassword: false,
            showConfirmPassword: false,
            alert: {
                show: false,
                type: 'success',
                message: '',
                icon: ''
            }
        };
    },
    mounted() {
        this.carregarPerfil();
    },
    methods: {
        async carregarPerfil() {
            try {
                const response = await fetch('/api/perfil', {
                    credentials: 'include'
                });

                if (!response.ok) {
                    throw new Error('Erro ao carregar perfil');
                }

                const data = await response.json();

                if (data.sucesso && data.dados) {
                    this.profile = {
                        nome: data.dados.nome,
                        email: data.dados.email
                    };
                    this.dadosForm = {
                        nome: data.dados.nome,
                        email: data.dados.email
                    };
                }
            } catch (error) {
                console.error('Erro ao carregar perfil:', error);
                this.showAlert('error', 'Erro ao carregar dados do perfil', 'fas fa-exclamation-circle');
            }
        },

        validateDadosForm() {
            this.dadosErrors = {};
            let isValid = true;

            if (!this.dadosForm.nome || this.dadosForm.nome.trim() === '') {
                this.dadosErrors.nome = 'Nome é obrigatório';
                isValid = false;
            }

            if (!this.dadosForm.email || this.dadosForm.email.trim() === '') {
                this.dadosErrors.email = 'E-mail é obrigatório';
                isValid = false;
            } else if (!this.isValidEmail(this.dadosForm.email)) {
                this.dadosErrors.email = 'E-mail inválido';
                isValid = false;
            }

            return isValid;
        },

        isValidEmail(email) {
            const re = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
            return re.test(email);
        },

        async atualizarDados() {
            if (!this.validateDadosForm()) {
                return;
            }

            this.loadingDados = true;
            this.alert.show = false;

            try {
                const response = await fetch('/api/perfil/dados', {
                    method: 'PUT',
                    headers: {
                        'Content-Type': 'application/json',
                    },
                    credentials: 'include',
                    body: JSON.stringify({
                        nome: this.dadosForm.nome,
                        email: this.dadosForm.email
                    })
                });

                const data = await response.json();

                if (response.ok && data.sucesso) {
                    this.profile = {
                        nome: data.dados.nome,
                        email: data.dados.email
                    };
                    this.showAlert('success', data.mensagem || 'Dados atualizados com sucesso!', 'fas fa-check-circle');
                } else {
                    const errorMessage = data.mensagem || 'Erro ao atualizar dados';
                    this.showAlert('error', errorMessage, 'fas fa-exclamation-circle');
                }
            } catch (error) {
                console.error('Erro ao atualizar dados:', error);
                this.showAlert('error', 'Erro ao conectar com o servidor. Tente novamente.', 'fas fa-exclamation-triangle');
            } finally {
                this.loadingDados = false;
            }
        },

        validateSenhaForm() {
            this.senhaErrors = {};
            let isValid = true;

            if (!this.senhaForm.senhaAtual || this.senhaForm.senhaAtual.trim() === '') {
                this.senhaErrors.senhaAtual = 'Senha atual é obrigatória';
                isValid = false;
            }

            if (!this.senhaForm.novaSenha || this.senhaForm.novaSenha.trim() === '') {
                this.senhaErrors.novaSenha = 'Nova senha é obrigatória';
                isValid = false;
            } else if (this.senhaForm.novaSenha.length < 3) {
                this.senhaErrors.novaSenha = 'A senha deve ter no mínimo 3 caracteres';
                isValid = false;
            }

            if (!this.senhaForm.confirmarSenha || this.senhaForm.confirmarSenha.trim() === '') {
                this.senhaErrors.confirmarSenha = 'Confirmação de senha é obrigatória';
                isValid = false;
            } else if (this.senhaForm.novaSenha !== this.senhaForm.confirmarSenha) {
                this.senhaErrors.confirmarSenha = 'As senhas não coincidem';
                isValid = false;
            }

            return isValid;
        },

        async alterarSenha() {
            if (!this.validateSenhaForm()) {
                return;
            }

            this.loadingSenha = true;
            this.alert.show = false;

            try {
                const response = await fetch('/api/perfil/senha', {
                    method: 'PUT',
                    headers: {
                        'Content-Type': 'application/json',
                    },
                    credentials: 'include',
                    body: JSON.stringify({
                        senhaAtual: this.senhaForm.senhaAtual,
                        novaSenha: this.senhaForm.novaSenha
                    })
                });

                const data = await response.json();

                if (response.ok && data.sucesso) {
                    this.showAlert('success', data.mensagem || 'Senha alterada com sucesso!', 'fas fa-check-circle');
                    // Limpar o formulário
                    this.senhaForm = {
                        senhaAtual: '',
                        novaSenha: '',
                        confirmarSenha: ''
                    };
                    this.showCurrentPassword = false;
                    this.showNewPassword = false;
                    this.showConfirmPassword = false;
                } else {
                    const errorMessage = data.mensagem || 'Erro ao alterar senha';
                    this.showAlert('error', errorMessage, 'fas fa-exclamation-circle');
                }
            } catch (error) {
                console.error('Erro ao alterar senha:', error);
                this.showAlert('error', 'Erro ao conectar com o servidor. Tente novamente.', 'fas fa-exclamation-triangle');
            } finally {
                this.loadingSenha = false;
            }
        },

        showAlert(type, message, icon) {
            this.alert = {
                show: true,
                type: type,
                message: message,
                icon: icon
            };

            // Auto-hide após 5 segundos
            setTimeout(() => {
                this.alert.show = false;
            }, 5000);
        }
    }
};