# Configuração e deploy

### Variáveis de ambiente

| Variável | Padrão | Descrição |
| --- | --- | --- |
| `POSTGRES_DB` / `POSTGRES_USER` / `POSTGRES_PASSWORD` | `petdoc_db` / `petdoc_user` / — | Banco de dados |
| `DB_HOST` / `DB_PORT` ou `DB_URL` | `localhost` / `5432` | Onde está o Postgres |
| `SPRING_PROFILES_ACTIVE` | `dev` | `dev` ou `prod` |
| `APP_URL` | `http://localhost:4200` | URL pública (usada nos links dos e-mails) |
| `MAIL_HOST`, `MAIL_PORT`, `MAIL_USERNAME`, `MAIL_PASSWORD`, `MAIL_SENDER` | SendGrid | SMTP dos lembretes |
| `LEMBRETES_CRON` | `0 0 8 * * *` | Quando os lembretes rodam |
| `CORS_ALLOWED_ORIGINS` | `http://localhost:4200` | Origens liberadas no CORS |
| `DEMO_HABILITADA` / `DEMO_VALIDADE_HORAS` / `DEMO_MAX_CONTAS` / `DEMO_MAX_POR_IP_HORA` | `true` / `24` / `500` / `5` | Conta de demonstração: liga/desliga, quanto tempo dura, limite de contas ativas e de contas criadas por IP a cada hora |

## Deploy (Oracle Cloud)

O PetDoc roda numa VM **Ampere A1 (ARM) do Oracle Cloud Free Tier**, que fica sempre ligada, sem o "sono" de planos gratuitos de PaaS. A VM é compartilhada com outros projetos:

- um **Caddy de entrada** em `/opt/borda` atende as portas 80/443, separa os projetos pelo domínio e cuida do HTTPS;
- cada projeto fica em `/opt/<projeto>` com o próprio Docker Compose, ligado à rede externa `borda` e **sem publicar portas**;
- o backup diário inclui os bancos com o label `backup.postgres: "true"`.

O `docker-compose.prod.yml` sobe o Postgres (256 MB) e o app (768 MB), que entra na rede `borda` com o alias `petdoc-web`.

### Primeira subida (na VM, via SSH)

```bash
sudo mkdir -p /opt/petdoc && sudo chown ubuntu:ubuntu /opt/petdoc
git clone https://github.com/Joaomagh/petdoc.git /opt/petdoc
cd /opt/petdoc
cp .env.production.example .env.production
sed -i "s|^POSTGRES_PASSWORD=.*|POSTGRES_PASSWORD=$(openssl rand -hex 24)|" .env.production
chmod 600 .env.production      # revise DOMAIN e MAIL_* antes de subir
docker compose --env-file .env.production -f docker-compose.prod.yml up -d --build
```

Depois, cole o bloco de [`deploy/borda.Caddyfile`](../deploy/borda.Caddyfile) no fim de `/opt/borda/Caddyfile`, valide e recarregue a borda. O `reload` aplica a mudança sem derrubar os outros sites e recusa um Caddyfile com erro (troque `caddy` pelo nome do serviço no compose da borda, se for outro):

```bash
cd /opt/borda
docker compose exec caddy caddy validate --config /etc/caddy/Caddyfile
docker compose exec caddy caddy reload --config /etc/caddy/Caddyfile
```

O app responde em `https://<DOMAIN>` e a saúde em `https://<DOMAIN>/actuator/health`.

### Deploy automático

A cada merge na `main` com o CI verde, o workflow **Deploy** entra na VM por SSH, roda [`deploy/deploy.sh`](../deploy/deploy.sh) (atualiza o código em `/opt/petdoc`, reconstrói a imagem, recria os containers e limpa o cache de build antigo) e confere se `/actuator/health` responde `UP`. Também dá para disparar à mão pela aba *Actions*.

Configuração em *Settings → Secrets and variables → Actions*:

- secrets `OCI_HOST`, `OCI_USER` (`ubuntu`) e `OCI_SSH_KEY`;
- variables `DEPLOY_ENABLED=true` e `APP_URL=https://<DOMAIN>`.

A `OCI_SSH_KEY` é uma chave **só de deploy**, sem uso pessoal. Na VM ela fica travada em `authorized_keys` com `command="bash /opt/petdoc/deploy/deploy.sh",no-pty,...`: mesmo que vaze, só consegue rodar o deploy. Para atualizar à mão, rode o mesmo script na VM.

> A conta é Pay As You Go: os recursos Always Free continuam gratuitos, mas mantenha o alerta de orçamento (Billing → Budgets) e não crie máquinas além do limite grátis.
