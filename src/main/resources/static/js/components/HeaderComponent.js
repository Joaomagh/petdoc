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
    template: `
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
                <button @click="logout" class="btn-logout" title="Sair">
                    <i class="fas fa-sign-out-alt"></i>
                    <span class="logout-text">Sair</span>
                </button>
            </div>
        </div>
    </header>
    `,
    computed: {
        primeiroNome() {
            if (!this.tutorNome) return 'Usuário';
            return this.tutorNome.split(' ')[0];
        }
    },
    methods: {
        logout() {
            if (confirm('Tem certeza que deseja sair?')) {
                // Criar um formulário para fazer logout via POST
                const form = document.createElement('form');
                form.method = 'POST';
                form.action = '/logout';
                document.body.appendChild(form);
                form.submit();
            }
        }
    }
};