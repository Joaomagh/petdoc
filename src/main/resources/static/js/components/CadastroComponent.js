// Componente Vue.js para Cadastro Moderno
const CadastroComponent = {
    name: 'CadastroComponent',
    template: `
    <div class="cadastro-vue-container">
      <!-- Carrossel de imagens lateral -->
      <div class="cadastro-carousel-section">
        <div class="carousel-wrapper">
          <img 
            ref="imgA"
            :src="layerASrc" 
            alt="Pet" 
            class="carousel-image carousel-image-a"
            :class="{ 'active': currentLayer === 'A', 'previous': lastLayer === 'A' }"
            decoding="async"
          >
          <img 
            ref="imgB"
            :src="layerBSrc" 
            alt="Pet" 
            class="carousel-image carousel-image-b"
            :class="{ 'active': currentLayer === 'B', 'previous': lastLayer === 'B' }"
            decoding="async"
          >
          <div class="carousel-indicators">
            <button 
              v-for="(img, index) in images" 
              :key="index"
              @click="goToSlide(index)"
              :class="['indicator', { active: displayedIndex === index }]"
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
            displayedIndex: 0,
            currentLayer: 'A',
            lastLayer: '',
            layerASrc: '/images/image1.jpg',
            layerBSrc: '/images/image2.jpg',
            carouselInterval: null,
            imageCache: new Map(),
            isPageVisible: true,
            transitionInProgress: false,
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
        this.preloadImage(this.images[0]);
        this.preloadNextImage();
        this.startCarousel();
        this.setupVisibilityListener();
    },
    beforeUnmount() {
        this.stopCarousel();
        this.removeVisibilityListener();
    },
    methods: {
        async preloadImage(url) {
            if (this.imageCache.has(url)) {
                return this.imageCache.get(url);
            }

            const cacheEntry = { status: 'loading', image: null };
            this.imageCache.set(url, cacheEntry);

            const img = new Image();
            img.src = url;

            try {
                await new Promise((resolve, reject) => {
                    img.onload = resolve;
                    img.onerror = reject;
                });

                if (img.decode) {
                    await img.decode();
                }

                cacheEntry.status = 'ready';
                cacheEntry.image = img;
            } catch (error) {
                console.warn('Erro ao carregar imagem:', url, error);
                cacheEntry.status = 'error';
            }

            return cacheEntry;
        },

        preloadNextImage() {
            const nextIndex = (this.displayedIndex + 1) % this.images.length;
            const nextUrl = this.images[nextIndex];
            
            if (window.requestIdleCallback) {
                window.requestIdleCallback(() => {
                    this.preloadImage(nextUrl);
                });
            } else {
                setTimeout(() => this.preloadImage(nextUrl), 100);
            }
        },

        async waitForNextImageReady(maxWaitMs = 1000) {
            const nextIndex = (this.displayedIndex + 1) % this.images.length;
            const nextUrl = this.images[nextIndex];
            
            const startTime = Date.now();
            
            while (Date.now() - startTime < maxWaitMs) {
                const cached = this.imageCache.get(nextUrl);
                if (cached && cached.status === 'ready') {
                    return true;
                }
                if (cached && cached.status === 'error') {
                    return false;
                }
                await new Promise(resolve => setTimeout(resolve, 50));
            }
            
            return false;
        },

        async transitionToNext() {
            if (this.transitionInProgress || !this.isPageVisible) {
                return;
            }

            const nextIndex = (this.displayedIndex + 1) % this.images.length;
            if (window.DEBUG_CAROUSEL) console.log(`[Carousel] Iniciando transição para índice ${nextIndex}`);
            
            const isReady = await this.waitForNextImageReady(1000);

            if (!isReady) {
                if (window.DEBUG_CAROUSEL) console.log('[Carousel] Próxima imagem ainda não está pronta, aguardando...');
                return;
            }

            this.transitionInProgress = true;

            const nextUrl = this.images[nextIndex];
            const nextLayer = this.currentLayer === 'A' ? 'B' : 'A';

            if (window.DEBUG_CAROUSEL) console.log(`[Carousel] Preparando camada ${nextLayer} com src: ${nextUrl}`);
            
            // 1. Limpa a camada de destino (remove 'previous' se existir) para garantir opacidade 0
            this.lastLayer = ''; 
            
            // 2. Define o src da próxima camada
            if (nextLayer === 'A') {
                this.layerASrc = nextUrl;
            } else {
                this.layerBSrc = nextUrl;
            }

            // 3. Aguarda renderização e carregamento
            await new Promise(resolve => setTimeout(resolve, 50));

            if (window.DEBUG_CAROUSEL) console.log(`[Carousel] Ativando camada ${nextLayer} sobre ${this.currentLayer}`);
            
            // 4. Troca os papéis: Atual vira Previous (fundo), Nova vira Active (frente)
            this.lastLayer = this.currentLayer;
            this.currentLayer = nextLayer;

            // 5. Aguarda a transição visual (800ms definidos no CSS)
            await new Promise(resolve => setTimeout(resolve, 850));

            this.displayedIndex = nextIndex;
            if (window.DEBUG_CAROUSEL) console.log(`[Carousel] Transição concluída. Novo índice: ${this.displayedIndex}`);

            this.preloadNextImage();

            this.transitionInProgress = false;
        },

        startCarousel() {
            this.carouselInterval = setInterval(() => {
                this.transitionToNext();
            }, 5000);
        },

        stopCarousel() {
            if (this.carouselInterval) {
                clearInterval(this.carouselInterval);
                this.carouselInterval = null;
            }
        },

        goToSlide(index) {
            if (index === this.displayedIndex || this.transitionInProgress) {
                return;
            }

            this.stopCarousel();
            if (window.DEBUG_CAROUSEL) console.log(`[Carousel] Indo manualmente para slide ${index}`);
            
            this.preloadImage(this.images[index]).then(async () => {
                this.transitionInProgress = true;

                const nextUrl = this.images[index];
                const nextLayer = this.currentLayer === 'A' ? 'B' : 'A';

                // 1. Limpa a camada de destino
                this.lastLayer = '';

                // 2. Define src
                if (nextLayer === 'A') {
                    this.layerASrc = nextUrl;
                } else {
                    this.layerBSrc = nextUrl;
                }

                // 3. Aguarda renderização
                await new Promise(resolve => setTimeout(resolve, 50));

                // 4. Troca
                this.lastLayer = this.currentLayer;
                this.currentLayer = nextLayer;
                
                // 5. Aguarda transição
                await new Promise(resolve => setTimeout(resolve, 850));

                this.displayedIndex = index;
                this.preloadNextImage();
                this.transitionInProgress = false;
                this.startCarousel();
            });
        },

        setupVisibilityListener() {
            this.handleVisibilityChange = () => {
                this.isPageVisible = !document.hidden;
                
                if (this.isPageVisible) {
                    this.preloadNextImage();
                    if (!this.carouselInterval) {
                        this.startCarousel();
                    }
                } else {
                    this.stopCarousel();
                }
            };
            
            document.addEventListener('visibilitychange', this.handleVisibilityChange);
        },

        removeVisibilityListener() {
            if (this.handleVisibilityChange) {
                document.removeEventListener('visibilitychange', this.handleVisibilityChange);
            }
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