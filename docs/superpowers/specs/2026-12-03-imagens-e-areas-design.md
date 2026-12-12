# Imagens do site e áreas editáveis pelo painel — design

## Intenção
Hoje a imagem de fundo da busca e as fotos e descrições dos cartões "Explore por área" estão fixas no código e
carregam de um site de terceiros (media.base44.com). O administrador passa a trocá-las pelo painel, enviando
arquivos do computador.

## Objetivos
- Imagem de fundo da busca (página inicial): enviar ou trocar pelo painel.
- Para cada área do Direito: enviar ou trocar a imagem do cartão e editar a descrição curta.
- O site público usa o que estiver cadastrado; sem cadastro, continua com as imagens e textos atuais.

## Fora do escopo
- Imagens de termos e de categorias; recorte ou edição da imagem dentro do painel; galeria de mídia.

## Abordagens consideradas (escolhida pelo usuário: 1)
1. Upload para o Supabase Storage (bucket público para leitura), feito pelo backend com a chave service role
   guardada no Render. Imagens servidas pela CDN do Supabase, rápidas mesmo com o backend dormindo.
2. Guardar os bytes no próprio banco e servir pelo backend: sem chave nova, mas lento quando o Render acorda.
3. Colar o link: o mais simples, mas o admin precisaria hospedar a imagem em outro lugar.

## Decisões
- Bucket `jurisfacil-imagens`, público só para leitura; gravação só pelo backend (service role). Variáveis novas
  no Render: `SUPABASE_URL` e `SUPABASE_SERVICE_ROLE_KEY` (a chave é copiada pelo usuário no painel do
  Supabase, direto no Render; nunca vai para o repositório nem para o chat).
- Arquivos aceitos: JPEG, PNG e WebP, até 5 MB, conferidos pelo tipo e pelos primeiros bytes do arquivo.
  Nome gerado aleatoriamente (UUID); o nome original é descartado.
- Banco: `area_direito` ganha `descricao VARCHAR(200)` e `imagem_url VARCHAR(500)`; tabela nova
  `configuracao_site (chave VARCHAR(50) PRIMARY KEY, valor VARCHAR(500))`, com a chave `hero_imagem_url`.
- Rotas: `GET /site` (pública, devolve `{ heroImagemUrl }`); `POST /site/imagem-hero`, `POST /areas/{id}/imagem`
  (multipart, ADMIN); `PUT /areas/{id}` aceita `{ nome, descricao }`.
- Sem as variáveis do Supabase, o envio responde 503 com a mensagem "Envio de imagens não configurado", e o resto
  do sistema funciona normalmente.
- CSP do site (Vercel e nginx) passa a liberar imagens de `https://buugowflhmrhwfjgakuz.supabase.co`.
- Painel: nova tela "Aparência do site" (imagem de fundo); a tela de Áreas ganha miniatura, "Trocar imagem" e
  campo de descrição.
