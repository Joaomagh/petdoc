import { ChangeDetectionStrategy, Component, computed, inject, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import {
  LucideCake,
  LucideCalendarClock,
  LucideChevronRight,
  LucideCircleCheck,
  LucideClock,
  LucideInfo,
  LucidePawPrint,
  LucidePencil,
  LucidePlus,
  LucideSearch,
  LucideSparkles,
  LucideSyringe,
  LucideTrash,
  LucideTriangleExclamationPoint,
  LucideX,
} from '@lucide/angular';
import { AuthService } from '../../core/auth.service';
import { ConfirmService } from '../../core/confirm.service';
import { mensagemDeErro } from '../../core/errors';
import { Dashboard as DashboardData, PetResumo } from '../../core/models';
import { PetsService } from '../../core/pets.service';
import { ToastService } from '../../core/toast.service';
import { PetAvatar } from '../../shared/pet-avatar';
import { PetFormDialog } from '../../shared/pet-form-dialog';
import { VacinaFormDialog } from '../../shared/vacina-form-dialog';

type FiltroEspecie = '' | 'Cachorro' | 'Gato';

@Component({
  selector: 'app-dashboard',
  imports: [
    RouterLink, PetAvatar, PetFormDialog, VacinaFormDialog,
    LucidePlus, LucideSearch, LucidePawPrint, LucideSyringe, LucideTriangleExclamationPoint, LucideCalendarClock,
    LucidePencil, LucideTrash, LucideCake, LucideCircleCheck, LucideClock, LucideInfo, LucideChevronRight,
    LucideSparkles, LucideX,
  ],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './dashboard.html',
})
export class Dashboard {
  private readonly pets = inject(PetsService);
  private readonly toast = inject(ToastService);
  private readonly confirm = inject(ConfirmService);
  private readonly router = inject(Router);
  protected readonly auth = inject(AuthService);

  protected readonly dados = signal<DashboardData | null>(null);
  protected readonly carregando = signal(true);
  protected readonly falhou = signal(false);
  protected readonly busca = signal('');
  protected readonly especie = signal<FiltroEspecie>('');
  protected readonly onboarding = signal(inject(ActivatedRoute).snapshot.queryParamMap.get('onboarding') === 'primeiro-pet');

  protected readonly petFormAberto = signal(false);
  protected readonly petEmEdicao = signal<PetResumo | null>(null);
  protected readonly petParaVacina = signal<PetResumo | null>(null);

  protected readonly filtros: { valor: FiltroEspecie; label: string }[] = [
    { valor: '', label: 'Todos' },
    { valor: 'Cachorro', label: 'Cachorros' },
    { valor: 'Gato', label: 'Gatos' },
  ];

  protected readonly petsFiltrados = computed(() => {
    const termo = this.busca().trim().toLowerCase();
    const especie = this.especie();
    return (this.dados()?.pets ?? []).filter(
      (pet) =>
        (!especie || pet.especie === especie) &&
        (!termo || pet.nome.toLowerCase().includes(termo) || (pet.raca ?? '').toLowerCase().includes(termo)),
    );
  });

  protected readonly saudacao = computed(() => {
    const hora = new Date().getHours();
    return hora < 12 ? 'Bom dia' : hora < 18 ? 'Boa tarde' : 'Boa noite';
  });

  protected readonly primeiroNome = computed(
    () => this.dados()?.tutorNome?.split(' ')[0] || this.auth.primeiroNome() || 'tutor',
  );

  protected readonly resumo = computed(() => {
    const kpis = this.dados()?.kpis;
    if (!kpis || !kpis.totalPets) return 'Cadastre seu primeiro pet para começar a acompanhar as vacinas.';
    if (kpis.vacinasVencidas > 0) {
      return `Atenção: ${kpis.vacinasVencidas} ${kpis.vacinasVencidas === 1 ? 'reforço está atrasado' : 'reforços estão atrasados'}.`;
    }
    if (!kpis.vacinasDadas) return 'Agora registre as vacinas que seus pets já tomaram para acompanhar os reforços.';
    if (kpis.visitasMarcadas > 0) {
      return `Tudo certo por aqui. ${kpis.visitasMarcadas} ${kpis.visitasMarcadas === 1 ? 'reforço já está agendado' : 'reforços já estão agendados'}.`;
    }
    return 'Tudo em dia com a saúde dos seus pets. 🎉';
  });

  constructor() {
    this.carregar();
  }

  protected carregar(): void {
    this.carregando.set(true);
    this.falhou.set(false);
    this.pets.dashboard().subscribe({
      next: (dados) => {
        this.dados.set(dados);
        this.carregando.set(false);
        if (this.onboarding() && dados.pets.length === 0) this.novoPet();
      },
      error: () => {
        this.carregando.set(false);
        this.falhou.set(true);
      },
    });
  }

  protected novoPet(): void {
    this.petEmEdicao.set(null);
    this.petFormAberto.set(true);
  }

  protected editarPet(pet: PetResumo): void {
    this.petEmEdicao.set(pet);
    this.petFormAberto.set(true);
  }

  protected aoSalvarPet(): void {
    this.petFormAberto.set(false);
    this.fecharOnboarding();
    this.carregar();
  }

  protected aoSalvarVacina(): void {
    this.petParaVacina.set(null);
    this.carregar();
  }

  protected fecharOnboarding(): void {
    if (!this.onboarding()) return;
    this.onboarding.set(false);
    this.router.navigate([], { queryParams: {}, replaceUrl: true });
  }

  protected async excluirPet(pet: PetResumo): Promise<void> {
    const ok = await this.confirm.ask({
      titulo: `Excluir ${pet.nome}?`,
      mensagem: 'Todo o histórico de vacinas deste pet também será apagado. Essa ação não pode ser desfeita.',
      confirmar: 'Excluir pet',
      perigo: true,
    });
    if (!ok) return;
    this.pets.excluirPet(pet.id).subscribe({
      next: () => {
        this.toast.success(`${pet.nome} foi removido.`);
        this.carregar();
      },
      error: (erro) => this.toast.error(mensagemDeErro(erro, 'Não foi possível excluir o pet.')),
    });
  }

  protected plural(qtd: number, singular: string, plural: string): string {
    return `${qtd} ${qtd === 1 ? singular : plural}`;
  }
}
