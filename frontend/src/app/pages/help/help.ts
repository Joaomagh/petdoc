import { ChangeDetectionStrategy, Component, computed, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { LucideBellRing, LucideChevronDown, LucidePawPrint, LucideSearch, LucideSyringe, LucideUserRound } from '@lucide/angular';
import { GithubIcon } from '../../layout/github-icon';

interface Pergunta {
  categoria: string;
  pergunta: string;
  resposta: string;
}

const PERGUNTAS: Pergunta[] = [
  { categoria: 'conta', pergunta: 'Como altero minha senha?', resposta: 'Clique no seu nome no canto superior direito e escolha "Meu perfil". No card "Alterar senha", informe a senha atual, a nova senha e a confirmação.' },
  { categoria: 'conta', pergunta: 'Como atualizo meus dados pessoais?', resposta: 'Em "Meu perfil", no card "Dados pessoais", você pode alterar nome e e-mail. O novo e-mail passa a ser usado no login e nos lembretes.' },
  { categoria: 'conta', pergunta: 'Posso excluir minha conta?', resposta: 'Sim. Abra uma solicitação pelo GitHub do projeto e removeremos sua conta e todos os dados associados. A ação é irreversível.' },
  { categoria: 'pets', pergunta: 'Como cadastro um novo pet?', resposta: 'No painel, clique em "Adicionar pet" e informe nome, espécie (cachorro ou gato), raça e data de nascimento.' },
  { categoria: 'pets', pergunta: 'Como edito ou excluo um pet?', resposta: 'No card do pet, use os ícones de lápis (editar) ou lixeira (excluir). Ao excluir um pet, todo o histórico de vacinas dele também é apagado.' },
  { categoria: 'pets', pergunta: 'Onde vejo o histórico completo do pet?', resposta: 'Clique em "Histórico" no card do pet. Lá as vacinas aparecem agrupadas, com a última dose, o próximo reforço e as doses anteriores.' },
  { categoria: 'vacinas', pergunta: 'Como registro uma vacina?', resposta: 'Use o botão "Vacina" no card do pet ou "Adicionar vacina" no histórico. Escolha a vacina no catálogo (ou "Outra" para digitar o nome), a data de aplicação e, se houver, a data do próximo reforço.' },
  { categoria: 'vacinas', pergunta: 'Como registro o reforço de uma vacina?', resposta: 'Quando a data do reforço chegar, o botão "Registrar reforço" aparece no histórico. Ele cria a nova dose já ligada à vacina anterior e marca o reforço como concluído.' },
  { categoria: 'vacinas', pergunta: 'Qual a diferença entre vacinas essenciais e não essenciais?', resposta: 'Essenciais são recomendadas para todos os pets da espécie, como a antirrábica e a V10/V4. As não essenciais dependem do estilo de vida e da região, como a vacina contra giárdia.' },
  { categoria: 'vacinas', pergunta: 'O que significam os status das vacinas?', resposta: '"Reforço atrasado" (vermelho) indica reforço com data passada; "Reforço é hoje" (amarelo) é para registrar hoje; "Reforço agendado" (azul) mostra a próxima dose já marcada; "Em dia" (verde) significa que não há pendências.' },
  { categoria: 'lembretes', pergunta: 'Como funcionam os lembretes?', resposta: 'Todos os dias pela manhã o PetDoc verifica os reforços e envia um e-mail 15, 7 e 1 dia antes da data, além de um aviso no próprio dia.' },
  { categoria: 'lembretes', pergunta: 'Como gero a carteira digital?', resposta: 'No histórico do pet, clique em "Carteira em PDF". O arquivo traz os dados do pet e todas as vacinas, pronto para mostrar ao veterinário.' },
  { categoria: 'lembretes', pergunta: 'O PetDoc é gratuito?', resposta: 'Sim, 100% gratuito e de código aberto. Você pode cadastrar quantos pets quiser.' },
];

@Component({
  selector: 'app-help',
  imports: [RouterLink, GithubIcon, LucideSearch, LucideChevronDown, LucideUserRound, LucidePawPrint, LucideSyringe, LucideBellRing],
  changeDetection: ChangeDetectionStrategy.OnPush,
  template: `
    <section class="relative overflow-hidden bg-gradient-to-b from-brand-50 to-canvas">
      <div class="mx-auto max-w-3xl px-4 pt-14 pb-12 text-center sm:px-6">
        <h1 class="animate-fade-up text-3xl font-extrabold tracking-tight sm:text-4xl">Como podemos ajudar?</h1>
        <p class="mt-3 text-muted">Respostas rápidas sobre conta, pets, vacinas e lembretes.</p>
        <div class="relative mx-auto mt-8 max-w-xl">
          <svg lucideSearch [size]="20" class="pointer-events-none absolute top-1/2 left-4 -translate-y-1/2 text-slate-400"></svg>
          <input type="search" class="input py-3.5 pl-12 text-base shadow-soft" placeholder="Busque por uma dúvida..." [value]="busca()" (input)="busca.set($any($event.target).value)" aria-label="Buscar na ajuda" />
        </div>
      </div>
    </section>

    <div class="mx-auto max-w-5xl px-4 pb-16 sm:px-6">
      <div class="grid grid-cols-2 gap-3 lg:grid-cols-4">
        @for (cat of categorias; track cat.id) {
          <button type="button" class="card flex flex-col items-start gap-3 p-4 text-left transition hover:-translate-y-0.5 hover:shadow-lift"
            [class.!ring-2]="categoria() === cat.id" [class.!ring-brand-500]="categoria() === cat.id" (click)="alternarCategoria(cat.id)">
            <span class="grid size-10 place-items-center rounded-xl bg-brand-50 text-brand-600">
              @switch (cat.id) {
                @case ('conta') { <svg lucideUserRound [size]="20"></svg> }
                @case ('pets') { <svg lucidePawPrint [size]="20"></svg> }
                @case ('vacinas') { <svg lucideSyringe [size]="20"></svg> }
                @default { <svg lucideBellRing [size]="20"></svg> }
              }
            </span>
            <span><span class="block font-bold">{{ cat.titulo }}</span><span class="text-xs text-muted">{{ cat.descricao }}</span></span>
          </button>
        }
      </div>

      <div class="card mt-8 divide-y divide-slate-100">
        @for (item of filtradas(); track item.pergunta) {
          <div>
            <button type="button" class="flex w-full items-center justify-between gap-4 px-5 py-4 text-left font-semibold transition hover:bg-slate-50 sm:px-6"
              (click)="aberta.set(aberta() === item.pergunta ? null : item.pergunta)" [attr.aria-expanded]="aberta() === item.pergunta">
              {{ item.pergunta }}
              <svg lucideChevronDown [size]="18" class="shrink-0 text-muted transition" [class.rotate-180]="aberta() === item.pergunta"></svg>
            </button>
            @if (aberta() === item.pergunta) {
              <p class="animate-fade-up px-5 pb-5 text-sm leading-relaxed text-muted sm:px-6">{{ item.resposta }}</p>
            }
          </div>
        } @empty {
          <p class="px-6 py-12 text-center text-muted">Nenhuma pergunta encontrada para “{{ busca() }}”.</p>
        }
      </div>

      <div class="mt-8 flex flex-col items-center justify-between gap-4 rounded-2xl bg-ink p-6 text-white sm:flex-row sm:p-8">
        <div>
          <p class="text-lg font-bold">Não encontrou o que procurava?</p>
          <p class="text-sm text-white/70">Abra uma issue no GitHub do projeto — respondemos por lá.</p>
        </div>
        <a href="https://github.com/Joaomagh/petdoc/issues" target="_blank" rel="noopener" class="btn bg-white text-ink hover:bg-slate-100">
          <app-github-icon /> Falar com a gente
        </a>
      </div>
      <p class="mt-6 text-center text-sm text-muted"><a routerLink="/dashboard" class="link">Voltar para o painel</a></p>
    </div>
  `,
})
export class Help {
  protected readonly busca = signal('');
  protected readonly categoria = signal<string | null>(null);
  protected readonly aberta = signal<string | null>(null);

  protected readonly categorias = [
    { id: 'conta', titulo: 'Minha conta', descricao: 'Perfil e senha' },
    { id: 'pets', titulo: 'Meus pets', descricao: 'Cadastro e edição' },
    { id: 'vacinas', titulo: 'Vacinas', descricao: 'Doses e reforços' },
    { id: 'lembretes', titulo: 'Lembretes e PDF', descricao: 'E-mails e carteira' },
  ];

  protected readonly filtradas = computed(() => {
    const termo = this.busca().trim().toLowerCase();
    const categoria = this.categoria();
    return PERGUNTAS.filter(
      (p) =>
        (!categoria || p.categoria === categoria) &&
        (!termo || p.pergunta.toLowerCase().includes(termo) || p.resposta.toLowerCase().includes(termo)),
    );
  });

  protected alternarCategoria(id: string): void {
    this.categoria.update((atual) => (atual === id ? null : id));
  }
}
