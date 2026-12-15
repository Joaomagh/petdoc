// Modal de confirmação reutilizável
const ConfirmModal = {
    name: 'ConfirmModal',
    template: `
        <transition name="confirm-fade">
            <div
                v-if="isOpen"
                class="confirm-modal-backdrop"
                @click="handleBackdropClick"
            >
                <div
                    class="confirm-modal-card"
                    @click.stop
                    role="dialog"
                    :aria-modal="true"
                    :aria-labelledby="titleId"
                >
                    <div class="confirm-modal-icon" :class="'confirm-modal-icon-' + variant">
                        <i :class="iconClass"></i>
                    </div>

                    <h2 :id="titleId" class="confirm-modal-title">{{ titulo }}</h2>
                    <p class="confirm-modal-message">{{ mensagem }}</p>

                    <div class="confirm-modal-actions">
                        <button
                            class="confirm-modal-btn confirm-modal-btn-cancel"
                            type="button"
                            @click="cancelar"
                            ref="cancelBtn"
                        >
                            {{ cancelText }}
                        </button>
                        <button
                            class="confirm-modal-btn confirm-modal-btn-confirm"
                            :class="'confirm-modal-btn-' + variant"
                            type="button"
                            @click="confirmar"
                            ref="confirmBtn"
                        >
                            {{ confirmText }}
                        </button>
                    </div>
                </div>
            </div>
        </transition>
    `,
    data() {
        return {
            isOpen: false,
            titulo: 'Confirmar',
            mensagem: 'Tem certeza?',
            confirmText: 'Confirmar',
            cancelText: 'Cancelar',
            variant: 'default',
            onConfirmCallback: null,
            onCancelCallback: null,
            iconClass: 'fas fa-question-circle',
            titleId: 'confirm-modal-title-' + Math.random().toString(36).slice(2)
        };
    },
    methods: {
        open(config = {}) {
            const {
                titulo = 'Confirmar',
                mensagem = 'Tem certeza?',
                confirmText = 'Confirmar',
                cancelText = 'Cancelar',
                variant = 'default',
                onConfirm = null,
                onCancel = null,
                onOpen = null,
                focus = 'confirm'
            } = config;

            this.titulo = titulo;
            this.mensagem = mensagem;
            this.confirmText = confirmText;
            this.cancelText = cancelText;
            this.variant = variant;
            this.onConfirmCallback = typeof onConfirm === 'function' ? onConfirm : null;
            this.onCancelCallback = typeof onCancel === 'function' ? onCancel : null;
            this.iconClass = this.getIconClass(variant);

            this.isOpen = true;

            this.$nextTick(() => {
                if (focus === 'cancel' && this.$refs.cancelBtn) {
                    this.$refs.cancelBtn.focus();
                } else if (this.$refs.confirmBtn) {
                    this.$refs.confirmBtn.focus();
                }
            });

            if (typeof onOpen === 'function') {
                onOpen();
            }
        },
        close() {
            this.isOpen = false;
            this.onConfirmCallback = null;
            this.onCancelCallback = null;
        },
        confirmar() {
            if (this.onConfirmCallback) {
                this.onConfirmCallback();
            }
            this.$emit('confirmar');
            this.close();
        },
        cancelar() {
            if (this.onCancelCallback) {
                this.onCancelCallback();
            }
            this.$emit('fechar');
            this.close();
        },
        handleBackdropClick() {
            this.cancelar();
        },
        getIconClass(variant) {
            if (variant === 'danger') {
                return 'fas fa-exclamation-circle';
            }
            if (variant === 'warning') {
                return 'fas fa-exclamation-triangle';
            }
            return 'fas fa-question-circle';
        },
        handleKeydown(event) {
            if (!this.isOpen) {
                return;
            }

            if (event.key === 'Escape') {
                event.preventDefault();
                this.cancelar();
            }

            if (event.key === 'Enter' && document.activeElement === this.$refs.confirmBtn) {
                event.preventDefault();
                this.confirmar();
            }
        }
    },
    mounted() {
        document.addEventListener('keydown', this.handleKeydown);
    },
    beforeUnmount() {
        document.removeEventListener('keydown', this.handleKeydown);
    }
};

window.ConfirmModal = ConfirmModal;
