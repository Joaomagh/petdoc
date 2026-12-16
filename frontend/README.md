# PetDoc — Frontend (Angular)

SPA em Angular 22 (standalone, signals, zoneless) + Tailwind CSS 4 + ícones [Lucide](https://lucide.dev).

```bash
npm ci
npm start          # http://localhost:4200 (proxy de /api para o backend em :8080)
npm test           # testes unitários (Vitest)
npm run build      # gera dist/petdoc/browser (empacotado dentro do backend no Docker)
```

Estrutura:

- `src/app/core` — serviços da API, autenticação, guards, interceptor, utilitários
- `src/app/shared` — componentes reutilizáveis (modal, toasts, formulários de pet e vacina)
- `src/app/layout` — moldura da área logada (cabeçalho, rodapé)
- `src/app/pages` — telas (landing, login, cadastro, painel, histórico do pet, perfil, ajuda)

Veja o [README principal](../README.md) para rodar o projeto completo.
