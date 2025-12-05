// Componente Vue.js para Footer Moderno e Reutilizável
const FooterComponent = {
    name: 'FooterComponent',
    template: `
    <footer class="app-footer">
        <div class="footer-container">
            <!-- Logo e Descrição -->
            <div class="footer-brand">
                <div class="footer-logo-wrapper">
                    <img src="/images/petdoc-logo.png" alt="PetDoc Logo" class="footer-logo">
                    <h3 class="footer-app-name">PetDoc</h3>
                </div>
                <p class="footer-description">
                    Centralize e gerencie o histórico de vacinação dos seus pets de forma digital e prática.
                </p>
            </div>

            <!-- Links Úteis -->
            <div class="footer-section">
                <h4 class="footer-title">Links Úteis</h4>
                <ul class="footer-links">
                    <li><a href="/dashboard"><i class="fas fa-home"></i> Dashboard</a></li>
                    <li><a href="/dashboard"><i class="fas fa-paw"></i> Meus Pets</a></li>
                    <li><a href="/ajuda"><i class="fas fa-question-circle"></i> Ajuda</a></li>
                </ul>
            </div>

            <!-- Contato e Redes Sociais -->
            <div class="footer-section">
                <h4 class="footer-title">Conecte-se</h4>
                <div class="social-links">
                    <a href="#" class="social-link" title="Instagram" aria-label="Instagram">
                        <i class="fab fa-instagram"></i>
                    </a>
                    <a href="#" class="social-link" title="X (Twitter)" aria-label="X (Twitter)">
                        <i class="fab fa-x-twitter"></i>
                    </a>
                    <a href="#" class="social-link" title="LinkedIn" aria-label="LinkedIn">
                        <i class="fab fa-linkedin-in"></i>
                    </a>
                </div>
                <p class="footer-contact">
                    <i class="fas fa-envelope"></i>
                    contato@petdoc.com
                </p>
            </div>
        </div>

        <!-- Copyright -->
        <div class="footer-bottom">
            <p class="footer-copyright">
                © {{ currentYear }} PetDoc. Todos os direitos reservados.
                <span v-if="appVersion" class="app-version">| MVP v{{ appVersion }}</span>
            </p>
        </div>
    </footer>
    `,
    data() {
        return {
            currentYear: new Date().getFullYear(),
            appVersion: null
        };
    },
    mounted() {
        this.fetchVersion();
    },
    methods: {
        async fetchVersion() {
            try {
                const response = await fetch('/api/version');
                if (response.ok) {
                    const data = await response.json();
                    this.appVersion = data.version;
                } else {
                    console.warn('Não foi possível carregar a versão da aplicação');
                    this.appVersion = '1.0.0'; // Fallback version
                }
            } catch (error) {
                console.error('Erro ao carregar versão da aplicação:', error);
                this.appVersion = '1.0.0'; // Fallback version
            }
        }
    }
};