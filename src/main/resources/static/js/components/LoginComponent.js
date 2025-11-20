// Componente Vue.js para Login Moderno
const LoginComponent = {
    name: 'LoginComponent',
    template: `
    <div class="login-vue-container">
      <!-- Carrossel de imagens lateral -->
      <div class="login-carousel-section">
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

      <!-- Formulário de Login -->
      <div class="login-form-section">
        <div class="login-form-wrapper">
          <!-- Logo e Branding -->
          <div class="brand-header">
            <img src="/images/petdoc-logo.png" alt="Logo PetDoc" class="brand-logo">
            <h1 class="brand-name">PetDoc</h1>
            <p class="brand-tagline">A saúde do seu pet na palma da sua mão.</p>
          </div>

          <!-- Título -->
          <h2 class="form-title">Bem-vindo de volta!</h2>

          <!-- Alertas -->
          <transition name="slide-fade">
            <div v-if="alert.show" :class="['alert', alert.type]">
              <i :class="alert.icon"></i>
              <span>{{ alert.message }}</span>
            </div>
          </transition>

          <!-- Formulário -->
          <form @submit.prevent="handleLogin" class="login-form">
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
              >
              <span v-if="errors.email" class="error-message">{{ errors.email }}</span>
            </div>

            <div class="form-group">
              <label for="password" class="form-label">
                <i class="fas fa-lock"></i>
                Senha
              </label>
              <div class="password-input-wrapper">
                <input
                  id="password"
                  v-model="form.password"
                  :type="showPassword ? 'text' : 'password'"
                  class="form-input"
                  :class="{ 'input-error': errors.password }"
                  placeholder="Digite sua senha"
                  required
                  autocomplete="current-password"
                  :disabled="loading"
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
              <span v-if="errors.password" class="error-message">{{ errors.password }}</span>
            </div>

            <button type="submit" class="btn-submit" :disabled="loading">
              <span v-if="!loading">
                <i class="fas fa-sign-in-alt"></i>
                Entrar
              </span>
              <span v-else class="loading-spinner">
                <i class="fas fa-spinner fa-spin"></i>
                Entrando...
              </span>
            </button>

            <div class="form-footer">
              <a href="/cadastro" class="link-cadastro">
                Não tem uma conta? <strong>Cadastre-se</strong>
              </a>
              <div class="classic-version-link">
              </div>
            </div>
          </form>
        </div>
      </div>
    </div>
  `,
    data() {
        return {
            form: {
                email: '',
                password: ''
            },
            errors: {
                email: '',
                password: ''
            },
            alert: {
                show: false,
                type: 'success',
                message: '',
                icon: ''
            },
            loading: false,
            showPassword: false,
            images: [
                '/images/image1.jpg',
                '/images/image2.jpg',
                '/images/image3.jpg',
                '/images/image4.jpg'
            ],
            displayedIndex: 0, // Índice visível atual
            currentLayer: 'A', // Camada visível: 'A' ou 'B'
            lastLayer: '',     // Camada anterior (para manter no fundo)
            layerASrc: '/images/image1.jpg', // src fixo da camada A
            layerBSrc: '/images/image2.jpg', // src fixo da camada B
            carouselInterval: null,
            imageCache: new Map(),
            isPageVisible: true,
            transitionInProgress: false
        };
    },
    mounted() {
        this.preloadImage(this.images[0]); // Primeira imagem
        this.preloadNextImage();
        this.startCarousel();
        this.checkForSuccessMessage();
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

        checkForSuccessMessage() {
            const urlParams = new URLSearchParams(window.location.search);
            const sucessoMsg = urlParams.get('sucesso');
            if (sucessoMsg) {
                this.showAlert('success', sucessoMsg, 'fas fa-check-circle');
            }
        },
        validateForm() {
            let isValid = true;
            this.errors = { email: '', password: '' };

            // Validação de email
            if (!this.form.email) {
                this.errors.email = 'E-mail é obrigatório';
                isValid = false;
            } else if (!this.isValidEmail(this.form.email)) {
                this.errors.email = 'E-mail inválido';
                isValid = false;
            }

            // Validação de senha
            if (!this.form.password) {
                this.errors.password = 'Senha é obrigatória';
                isValid = false;
            } else if (this.form.password.length < 3) {
                this.errors.password = 'Senha muito curta';
                isValid = false;
            }

            return isValid;
        },
        isValidEmail(email) {
            const re = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
            return re.test(email);
        },
        async handleLogin() {
            if (!this.validateForm()) {
                return;
            }

            this.loading = true;
            this.alert.show = false;

            try {
                const response = await fetch('/api/auth/login', {
                    method: 'POST',
                    headers: {
                        'Content-Type': 'application/json',
                    },
                    credentials: 'include',
                    body: JSON.stringify({
                        email: this.form.email,
                        senha: this.form.password
                    })
                });

                const data = await response.json();

                if (response.ok && data.sucesso) {
                    this.showAlert('success', data.mensagem, 'fas fa-check-circle');

                    // Redireciona após 1 segundo
                    setTimeout(() => {
                        window.location.href = data.redirectUrl || '/dashboard';
                    }, 1000);
                } else {
                    const errorMessage = data.mensagem || 'E-mail ou senha inválidos';
                    this.showAlert('error', errorMessage, 'fas fa-exclamation-circle');
                    this.loading = false;
                }
            } catch (error) {
                console.error('Erro ao fazer login:', error);
                this.showAlert('error', 'Erro ao conectar com o servidor. Tente novamente.', 'fas fa-exclamation-triangle');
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

            // Auto-hide após 5 segundos
            setTimeout(() => {
                this.alert.show = false;
            }, 5000);
        }
    }
};