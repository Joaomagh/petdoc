// Componente Vue.js para Cadastro Moderno
const CadastroComponent = {
    name: 'CadastroComponent',
    template: `
    <div class="cadastro-vue-container">
      <!-- Carrossel de imagens lateral -->
      <div class="cadastro-carousel-section">
        <div class="carousel-wrapper">
          <transition name="fade" mode="out-in">
            <img :key="currentImageIndex" :src="images[currentImageIndex]" alt="Pet" class="carousel-image">
          </transition>
          <div class="carousel-indicators">
            <button 
              v-for="(img, index) in images" 
              :key="index"
              @click="currentImageIndex = index"
              :class="['indicator', { active: currentImageIndex === index }]"
              :aria-label="'Imagem ' + (index + 1)"
            ></button>
          </div>
        </div>
      </div>

      <!-- Formulário de Cadastro -->
      <div class="cadastro-form-section">
        <div class="cadastro-form-wrapper">
          <!-- Logo e Branding -->
          <div class="brand-header">
            <img src="/images/petdoc-logo.png" alt="Logo PetDoc" class="brand-logo">
            <h1 class="brand-name">PetDoc</h1>
            <p class="brand-tagline">A saúde do seu pet na palma da sua mão.</p>
          </div>

          <!-- Título -->
          <h2 class="form-title">Crie sua conta</h2>

          <!-- Alertas -->
          <transition name="slide-fade">
            <div v-if="alert.show" :class="['alert', alert.type]">
              <i :class="alert.icon"></i>
              <span>{{ alert.message }}</span>
            </div>
          </transition>

          <!-- Formulário -->
          <form @submit.prevent="handleRegistro" class="cadastro-form">
            <div class="form-group">
              <label for="nome" class="form-label">
                <i class="fas fa-user"></i>
                Nome Completo
              </label>
              <input
                id="nome"
                v-model="form.nome"
                type="text"
                class="form-input"
                :class="{ 'input-error': errors.nome }"
                placeholder="Digite seu nome completo"
                required
                autocomplete="name"
                :disabled="loading"
                @input="clearError('nome')"
              >
              <span v-if="errors.nome" class="error-message">{{ errors.nome }}</span>
            </div>

            <div class="form-group">
              <label for="email" class="form-label">
                <i class="fas fa-envelope"></i>
                E-mail
              </label>
              <input
                id="email"
                v-model="form.email"
                type="email"
                class="form-input"
                :class="{ 'input-error': errors.email }"
                placeholder="seu@email.com"
                required
                autocomplete="email"
                :disabled="loading"
                @input="validateEmail"
              >
              <span v-if="errors.email" class="error-message">{{ errors.email }}</span>
            </div>

            <div class="form-group">
              <label for="emailConfirmacao" class="form-label">
                <i class="fas fa-envelope-open-text"></i>
                Confirme seu E-mail
              </label>
              <input
                id="emailConfirmacao"
                v-model="form.emailConfirmacao"
                type="email"
                class="form-input"
                :class="{ 'input-error': errors.emailConfirmacao }"
                placeholder="Confirme seu e-mail"
                required
                autocomplete="email"
                :disabled="loading"
                @input="validateEmailConfirmacao"
              >
              <span v-if="errors.emailConfirmacao" class="error-message">{{ errors.emailConfirmacao }}</span>
              <span v-if="emailMatch && form.emailConfirmacao" class="success-message">
                <i class="fas fa-check-circle"></i> E-mails correspondem
              </span>
            </div>

            <div class="form-group">
              <label for="senha" class="form-label">
                <i class="fas fa-lock"></i>
                Senha
              </label>
              <div class="password-input-wrapper">
                <input
                  id="senha"
                  v-model="form.senha"
                  :type="showPassword ? 'text' : 'password'"
                  class="form-input"
                  :class="{ 'input-error': errors.senha }"
                  placeholder="Digite uma senha segura"
                  required
                  autocomplete="new-password"
                  :disabled="loading"
                  @input="validateSenha"
                >
                <button
                  type="button"
                  @click="showPassword = !showPassword"
                  class="password-toggle"
                  :aria-label="showPassword ? 'Ocultar senha' : 'Mostrar senha'"
                >
                  <i :class="showPassword ? 'fas fa-eye-slash' : 'fas fa-eye'"></i>
                </button>
              </div>
              <span v-if="errors.senha" class="error-message">{{ errors.senha }}</span>
              
              <!-- Indicador de força da senha -->
              <div v-if="form.senha" class="password-strength">
                <div class="strength-bar">
                  <div 
                    class="strength-fill" 
                    :class="passwordStrength.class"
                    :style="{ width: passwordStrength.percentage + '%' }"
                  ></div>
                </div>
                <p class="strength-text" :class="passwordStrength.class">
                  {{ passwordStrength.text }}
                </p>
              </div>

              <!-- Dicas de senha segura -->
              <div class="password-requirements">
                <p class="requirements-title">
                  <i class="fas fa-info-circle"></i>
                  Sua senha deve conter:
                </p>
                <ul class="requirements-list">
                  <li :class="{ 'met': senhaRequirements.length }">
                    <i :class="senhaRequirements.length ? 'fas fa-check' : 'fas fa-times'"></i>
                    Mínimo de 8 caracteres
                  </li>
                  <li :class="{ 'met': senhaRequirements.uppercase }">
                    <i :class="senhaRequirements.uppercase ? 'fas fa-check' : 'fas fa-times'"></i>
                    Uma letra maiúscula
                  </li>
                  <li :class="{ 'met': senhaRequirements.lowercase }">
                    <i :class="senhaRequirements.lowercase ? 'fas fa-check' : 'fas fa-times'"></i>
                    Uma letra minúscula
                  </li>
                  <li :class="{ 'met': senhaRequirements.number }">
                    <i :class="senhaRequirements.number ? 'fas fa-check' : 'fas fa-times'"></i>
                    Um número
                  </li>
                  <li :class="{ 'met': senhaRequirements.special }">
                    <i :class="senhaRequirements.special ? 'fas fa-check' : 'fas fa-times'"></i>
                    Um caractere especial (@$!%*?&)
                  </li>
                </ul>
              </div>
            </div>

            <button type="submit" class="btn-submit" :disabled="loading || !formValid">
              <span v-if="!loading">
                <i class="fas fa-user-plus"></i>
                Criar Conta
              </span>
              <span v-else class="loading-spinner">
                <i class="fas fa-spinner fa-spin"></i>
                Cadastrando...
              </span>
            </button>
          </form>

          <!-- Footer do formulário -->
          <div class="form-footer">
            <a href="/login-vue" class="link-login">
              Já tem uma conta? <strong>Faça Login</strong>
            </a>
          </div>
        </div>
      </div>
    </div>
    `,
    data() {
        return {
            images: [
                '/images/image1.jpg',
                '/images/image2.jpg',
                '/images/image3.jpg'
            ],
            currentImageIndex: 0,
            form: {
                nome: '',
                email: '',
                emailConfirmacao: '',
                senha: ''
            },
            errors: {},
            loading: false,
            showPassword: false,
            alert: {
                show: false,
                type: '',
                message: '',
                icon: ''
            }
        };
    },
    computed: {
        emailMatch() {
            if (!this.form.email || !this.form.emailConfirmacao) return false;
            return this.form.email === this.form.emailConfirmacao;
        },
        senhaRequirements() {
            const senha = this.form.senha;
            return {
                length: senha.length >= 8,
                uppercase: /[A-Z]/.test(senha),
                lowercase: /[a-z]/.test(senha),
                number: /[0-9]/.test(senha),
                special: /[@$!%*?&]/.test(senha)
            };
        },
        passwordStrength() {
            const senha = this.form.senha;
            if (!senha) return { percentage: 0, text: '', class: '' };

            let strength = 0;
            const req = this.senhaRequirements;

            if (req.length) strength += 20;
            if (req.uppercase) strength += 20;
            if (req.lowercase) strength += 20;
            if (req.number) strength += 20;
            if (req.special) strength += 20;

            if (strength <= 40) {
                return { percentage: strength, text: 'Fraca', class: 'weak' };
            } else if (strength <= 60) {
                return { percentage: strength, text: 'Razoável', class: 'fair' };
            } else if (strength <= 80) {
                return { percentage: strength, text: 'Boa', class: 'good' };
            } else {
                return { percentage: strength, text: 'Excelente', class: 'excellent' };
            }
        },
        formValid() {
            return this.form.nome.trim() !== '' &&
                this.form.email.trim() !== '' &&
                this.emailMatch &&
                this.form.senha.length >= 8 &&
                Object.keys(this.errors).length === 0;
        }
    },
    mounted() {
        this.startCarousel();
    },
    beforeUnmount() {
        if (this.carouselInterval) {
            clearInterval(this.carouselInterval);
        }
    },
    methods: {
        startCarousel() {
            this.carouselInterval = setInterval(() => {
                this.currentImageIndex = (this.currentImageIndex + 1) % this.images.length;
            }, 5000);
        },

        clearError(field) {
            if (this.errors[field]) {
                delete this.errors[field];
            }
        },

        validateEmail() {
            this.clearError('email');
            const email = this.form.email.trim();

            if (!email) {
                this.errors.email = 'E-mail é obrigatório';
                return false;
            }

            const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
            if (!emailRegex.test(email)) {
                this.errors.email = 'Formato de e-mail inválido';
                return false;
            }

            // Se o email de confirmação já foi preenchido, valida novamente
            if (this.form.emailConfirmacao) {
                this.validateEmailConfirmacao();
            }

            return true;
        },

        validateEmailConfirmacao() {
            this.clearError('emailConfirmacao');

            if (!this.form.emailConfirmacao) {
                this.errors.emailConfirmacao = 'Confirmação de e-mail é obrigatória';
                return false;
            }

            if (this.form.email !== this.form.emailConfirmacao) {
                this.errors.emailConfirmacao = 'Os e-mails não correspondem';
                return false;
            }

            return true;
        },

        validateSenha() {
            this.clearError('senha');
            const senha = this.form.senha;

            if (!senha) {
                this.errors.senha = 'Senha é obrigatória';
                return false;
            }

            if (senha.length < 8) {
                this.errors.senha = 'A senha deve ter no mínimo 8 caracteres';
                return false;
            }

            return true;
        },

        async handleRegistro() {
            // Limpa erros anteriores
            this.errors = {};

            // Valida todos os campos
            const nomeValid = this.form.nome.trim() !== '';
            const emailValid = this.validateEmail();
            const emailConfirmacaoValid = this.validateEmailConfirmacao();
            const senhaValid = this.validateSenha();

            if (!nomeValid) {
                this.errors.nome = 'Nome é obrigatório';
            }

            if (!nomeValid || !emailValid || !emailConfirmacaoValid || !senhaValid) {
                this.showAlert('error', 'Por favor, corrija os erros no formulário', 'fas fa-exclamation-circle');
                return;
            }

            this.loading = true;

            try {
                const response = await fetch('/api/auth/registro', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json'
                    },
                    credentials: 'include',
                    body: JSON.stringify({
                        nome: this.form.nome,
                        email: this.form.email,
                        senha: this.form.senha
                    })
                });

                const data = await response.json();

                if (response.ok && data.sucesso) {
                    this.showAlert('success', data.mensagem, 'fas fa-check-circle');

                    // Redireciona após 2 segundos
                    setTimeout(() => {
                        window.location.href = data.redirectUrl || '/login-vue';
                    }, 2000);
                } else {
                    this.showAlert('error', data.mensagem || 'Erro ao criar conta', 'fas fa-exclamation-circle');
                }
            } catch (error) {
                console.error('Erro ao cadastrar:', error);
                this.showAlert('error', 'Erro ao conectar com o servidor. Tente novamente.', 'fas fa-exclamation-triangle');
            } finally {
                this.loading = false;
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