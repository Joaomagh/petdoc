import { ChangeDetectionStrategy, Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import {
  LucideArrowRight,
  LucideBellRing,
  LucideCalendarClock,
  LucideCircleCheck,
  LucideDog,
  LucideFileDown,
  LucideLayers,
  LucideShieldCheck,
  LucideSyringe,
} from '@lucide/angular';
import { AuthService } from '../../core/auth.service';
import { Brand } from '../../layout/brand';
import { GithubIcon } from '../../layout/github-icon';
import { DemoButton } from '../../shared/demo-button';

@Component({
  selector: 'app-landing',
  imports: [
    RouterLink, Brand, GithubIcon, DemoButton,
    LucideArrowRight, LucideBellRing, LucideCalendarClock, LucideCircleCheck, LucideDog,
    LucideFileDown, LucideLayers, LucideShieldCheck, LucideSyringe,
  ],
  changeDetection: ChangeDetectionStrategy.OnPush,
  templateUrl: './landing.html',
})
export class Landing {
  protected readonly auth = inject(AuthService);
  protected readonly ano = new Date().getFullYear();

  constructor() {
    // Descobre se já existe sessão para trocar os botões por "Ir para o painel".
    this.auth.verificarSessao().subscribe();
  }

  protected readonly recursos = [
    { icone: 'syringe', titulo: 'Histórico por vacina', texto: 'Cada vacina agrupa suas doses, mostra o próximo reforço e o que já foi concluído.' },
    { icone: 'bell', titulo: 'Lembretes por e-mail', texto: 'Avisos automáticos 15, 7 e 1 dia antes do reforço — e no próprio dia.' },
    { icone: 'file', titulo: 'Carteira digital em PDF', texto: 'Gere a carteirinha completa do pet para levar ao veterinário ou ao hotelzinho.' },
    { icone: 'layers', titulo: 'Catálogo de vacinas', texto: 'Vacinas essenciais e opcionais para cães e gatos já cadastradas, ou digite a sua.' },
    { icone: 'calendar', titulo: 'Painel com alertas', texto: 'Veja de relance quais pets estão em dia, com reforço próximo ou atrasado.' },
    { icone: 'shield', titulo: 'Seus dados protegidos', texto: 'Autenticação com Spring Security e cada tutor enxerga apenas os próprios pets.' },
  ];

  protected readonly tecnologia = [
    { area: 'Backend', titulo: 'Java 21 · Spring Boot 3', texto: 'API REST com Spring Security (autenticação por sessão), validação e documentação OpenAPI.' },
    { area: 'Dados', titulo: 'PostgreSQL · JPA · Flyway', texto: 'Esquema versionado em migrações e regras de reforço calculadas no servidor.' },
    { area: 'Rotinas', titulo: 'Lembretes agendados', texto: 'Tarefa agendada que encontra reforços próximos e envia e-mails aos tutores.' },
    { area: 'Documentos', titulo: 'PDF gerado no servidor', texto: 'A carteira digital é montada em HTML e convertida para PDF com OpenHTMLtoPDF.' },
    { area: 'Frontend', titulo: 'Angular · Tailwind CSS', texto: 'Componentes standalone com signals, sem zone.js, e interface responsiva.' },
    { area: 'Entrega', titulo: 'Testes, CI e deploy contínuo', texto: 'Testes unitários e E2E com Playwright no GitHub Actions; cada merge sobe sozinho para a Oracle Cloud em Docker.' },
  ];

  protected readonly passos = [
    { titulo: 'Crie sua conta', texto: 'Leva menos de um minuto e é gratuito.' },
    { titulo: 'Cadastre seus pets', texto: 'Nome, espécie, raça e data de nascimento.' },
    { titulo: 'Registre as vacinas', texto: 'Informe a dose aplicada e a data do reforço. Pronto!' },
  ];
}
