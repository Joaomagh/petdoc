// Componente Vue.js para Header Moderno e Reutilizável
const HeaderComponent = {
    name: 'HeaderComponent',
    props: {
        tutorNome: {
            type: String,
            default: ''
        },
        showUserMenu: {
            type: Boolean,
            default: true
        }
    },
    components: {
        'confirm-modal': window.ConfirmModal
    },
    template: `
    <div>
      <header class="app-header">
        <div class="header-container">
            <div class="header-brand">
                <a href="/dashboard" class="brand-link">
                    <img src="/images/petdoc-logo.png" alt="PetDoc Logo" class="app-logo">
                    <div class="brand-text">
                        <h1 class="app-name">PetDoc</h1>
                        <p class="app-tagline">Sua Carteira de Vacinação PET</p>
                    </div>
                </a>
            </div>

            <!-- Menu do Usuário -->
            <div v-if="showUserMenu" class="header-user-menu">
                <div class="user-info">
                    <i class="fas fa-user-circle user-icon"></i>
                    <span class="user-greeting">
                        Olá, <strong>{{ primeiroNome }}</strong>!
                    </span>
                </div>
                <div class="dropdown-menu-container" ref="dropdownContainer">
                    <button @click="toggleDropdown" class="btn-account" title="Minha Conta">
                        <i class="fas fa-cog"></i>
                        <span class="account-text">Minha Conta</span>
                        <i class="fas fa-chevron-down dropdown-icon" :class="{ 'rotate': showDropdown }"></i>
                    </button>
                    <transition name="dropdown-fade">
                        <div v-if="showDropdown" class="dropdown-menu" @click.stop>
                            <a href="/perfil" class="dropdown-item">
                                <i class="fas fa-user-edit"></i>
                                <span>Editar Perfil</span>
                            </a>
                            <button @click="logout" class="dropdown-item">
                                <i class="fas fa-sign-out-alt"></i>
                                <span>Sair</span>
                            </button>
                        </div>
                    </transition>
                </div>
            </div>
        </div>
      </header>

      <confirm-modal ref="confirmSair"></confirm-modal>
    </div>
    `,
    data() {
        return {
            showDropdown: false
        };
    },
    computed: {
        primeiroNome() {
            if (!this.tutorNome) return 'Usuário';
            return this.tutorNome.split(' ')[0];
        }
    },
    mounted() {
        // Fechar dropdown quando clicar fora
        document.addEventListener('click', this.closeDropdown);
    },
    beforeUnmount() {
        document.removeEventListener('click', this.closeDropdown);
    },
    methods: {
        toggleDropdown() {
            this.showDropdown = !this.showDropdown;
        },
        closeDropdown(event) {
            if (!this.showDropdown) {
                return;
            }
            if (this.$refs.dropdownContainer && this.$refs.dropdownContainer.contains(event.target)) {
                return;
            }
            this.showDropdown = false;
        },
        logout() {
            this.showDropdown = false;
            this.$refs.confirmSair.open({
                titulo: 'Sair',
                mensagem: 'Tem certeza que deseja sair da sua conta?',
                confirmText: 'Sair',
                cancelText: 'Cancelar',
                variant: 'danger',
                onConfirm: () => {
                    const form = document.createElement('form');
                    form.method = 'POST';
                    form.action = '/logout';
                    document.body.appendChild(form);
                    form.submit();
                }
            });
        }
    }
};