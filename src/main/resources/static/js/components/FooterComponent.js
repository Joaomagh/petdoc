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
                    <li><a href="#"><i class="fas fa-question-circle"></i> Ajuda</a></li>
                </ul>
            </div>

            <!-- Contato e Redes Sociais -->
            <div class="footer-section">
                <h4 class="footer-title">Conecte-se</h4>
                <div class="social-links">
                    <a href="#" class="social-link" title="Instagram" aria-label="Instagram">
                        <i class="fab fa-instagram"></i>
                    </a>
                    <a href="#" class="social-link" title="Facebook" aria-label="Facebook">
                        <i class="fab fa-facebook-f"></i>
                    </a>
                    <a href="#" class="social-link" title="Twitter" aria-label="Twitter">
                        <i class="fab fa-twitter"></i>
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
            </p>
            <div class="footer-credits">
                Feito com <i class="fas fa-heart"></i> para você e seu pet
            </div>
        </div>
    </footer>
    `,
    data() {
        return {
            currentYear: new Date().getFullYear()
        };
    }
};