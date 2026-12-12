import test from 'node:test';
import assert from 'node:assert/strict';
import { startSession, endSession } from '../src/auth/session.js';
import { listarTermos, pesquisarTermo } from '../src/api/api.js';
import { canRetry, getRequestMessage, requestMessages } from '../src/utils/requestMessages.js';

test('preserva status HTTP e apresenta mensagens adequadas sem confundir 401 com sessão expirada', async t => {
  for (const [status, message, retry] of [
    [401, requestMessages.unauthorized, false],
    [403, requestMessages.forbidden, false],
    [404, requestMessages.notFound, false],
    [503, requestMessages.unavailable, true],
  ]) {
    t.mock.method(globalThis, 'fetch', async () => new Response('{}', { status }));
    await assert.rejects(listarTermos(), error => {
      assert.equal(error.status, status);
      assert.equal(getRequestMessage(error), message);
      assert.equal(canRetry(error), retry);
      return true;
    });
    t.mock.restoreAll();
  }
});

test('lista vazia é sucesso, não falha de conexão', async t => {
  t.mock.method(globalThis, 'fetch', async () => new Response('[]'));
  assert.deepEqual(await listarTermos(), []);
});

test('falha de rede permite nova tentativa', async t => {
  t.mock.method(globalThis, 'fetch', async () => { throw new TypeError('Failed to fetch'); });
  await assert.rejects(listarTermos(), error => {
    assert.equal(getRequestMessage(error), requestMessages.network);
    assert.equal(canRetry(error), true);
    return true;
  });
});

test('HTML recebido no lugar de JSON é erro de resposta', async t => {
  t.mock.method(globalThis, 'fetch', async () => new Response('<html></html>'));
  await assert.rejects(listarTermos(), error => error.code === 'INVALID_RESPONSE');
});

test('busca codifica o texto e repassa o sinal de cancelamento', async t => {
  const controller = new AbortController();
  t.mock.method(globalThis, 'fetch', async (url, options) => {
    assert.equal(new URL(url, 'http://localhost').searchParams.get('q'), 'Dano & ação');
    assert.equal(options.signal, controller.signal);
    throw new DOMException('Aborted', 'AbortError');
  });
  await assert.rejects(pesquisarTermo('Dano & ação', { signal: controller.signal }), error => error.name === 'AbortError');
});

test('preserva listagem de áreas e cadastro/edição com IDs e token da sessão', async t => {
  const token = 'header.' + Buffer.from(JSON.stringify({ exp: Math.floor(Date.now() / 1000) + 60, roles: ['ADMIN'] })).toString('base64url') + '.signature';
  startSession({ token, administrador: { id: 1, nome: 'Teste' } });
  t.after(() => endSession());
  const { listarAreas, cadastrarTermo, editarTermo } = await import('../src/api/api.js');
  const calls = [];
  t.mock.method(globalThis, 'fetch', async (url, options) => {
    calls.push({ url, ...options });
    return new Response(JSON.stringify(url === '/api/areas' ? [{ id: 7, nome: 'Civil' }] : { id: 9 }));
  });
  assert.equal((await listarAreas())[0].id, 7);
  const payload = { termo: 'Teste', significado: 'Texto', categoriaId: 3, areaId: 7 };
  await cadastrarTermo(payload);
  await editarTermo(9, payload);
  assert.equal(calls[1].method, 'POST');
  assert.deepEqual(JSON.parse(calls[1].body), payload);
  assert.equal(calls[0].headers.Authorization, undefined);
  assert.equal(calls[1].headers.Authorization, `Bearer ${token}`);
  assert.equal(calls[2].url, '/api/termos/9');
  assert.equal(calls[2].method, 'PUT');
  assert.equal(calls[2].headers.Authorization, `Bearer ${token}`);
});

test('uma lista malformada não é apresentada como banco vazio', async t => {
  t.mock.method(globalThis, 'fetch', async () => new Response('{"items":[]}'));
  await assert.rejects(listarTermos(), error => error.code === 'INVALID_RESPONSE');
});

test('bloqueio por excesso de tentativas de login tem mensagem própria e não oferece repetir na hora', () => {
  const error = { status: 429 };
  assert.equal(getRequestMessage(error), requestMessages.tooManyAttempts);
  assert.equal(canRetry(error), false);
});

test('rotas administrativas de termos usam o token e os métodos certos', async t => {
  const token = 'header.' + Buffer.from(JSON.stringify({ exp: Math.floor(Date.now() / 1000) + 60, roles: ['ADMIN'] })).toString('base64url') + '.signature';
  startSession({ token, administrador: { id: 1, nome: 'Teste' } });
  t.after(() => endSession());
  const { listarTermosAdmin, buscarTermoAdmin, alterarAtivoTermo } = await import('../src/api/api.js');
  const calls = [];
  t.mock.method(globalThis, 'fetch', async (url, options) => {
    calls.push({ url, ...options });
    return new Response(JSON.stringify(url === '/api/admin/termos' ? [{ id: 1, nome: 'Furto', ativo: false }] : { id: 1, nome: 'Furto', ativo: false }));
  });
  assert.equal((await listarTermosAdmin())[0].ativo, false);
  await buscarTermoAdmin(1);
  await alterarAtivoTermo(1, false);
  assert.equal(calls[0].url, '/api/admin/termos');
  assert.equal(calls[0].headers.Authorization, `Bearer ${token}`);
  assert.equal(calls[1].url, '/api/admin/termos/1');
  assert.equal(calls[2].url, '/api/termos/1/ativo');
  assert.equal(calls[2].method, 'PATCH');
  assert.deepEqual(JSON.parse(calls[2].body), { ativo: false });
});

test('áreas e categorias: criar, renomear e excluir com token', async t => {
  const token = 'header.' + Buffer.from(JSON.stringify({ exp: Math.floor(Date.now() / 1000) + 60, roles: ['ADMIN'] })).toString('base64url') + '.signature';
  startSession({ token, administrador: { id: 1, nome: 'Teste' } });
  t.after(() => endSession());
  const api = await import('../src/api/api.js');
  const calls = [];
  t.mock.method(globalThis, 'fetch', async (url, options) => {
    calls.push({ url, ...options });
    return options.method === 'DELETE' ? new Response(null, { status: 204 }) : new Response(JSON.stringify({ id: 5, nome: 'Novo' }));
  });
  await api.criarArea('  Direito Digital ');
  await api.renomearCategoria(5, 'Outra');
  await api.excluirArea(5);
  assert.deepEqual([calls[0].url, calls[0].method, JSON.parse(calls[0].body)], ['/api/areas', 'POST', { nome: 'Direito Digital' }]);
  assert.deepEqual([calls[1].url, calls[1].method], ['/api/categorias/5', 'PUT']);
  assert.deepEqual([calls[2].url, calls[2].method], ['/api/areas/5', 'DELETE']);
  assert.ok(calls.every(call => call.headers.Authorization === `Bearer ${token}`));
});

test('exclusão recusada por vínculo (409) tem mensagem própria', () => {
  assert.equal(getRequestMessage({ status: 409 }), requestMessages.inUse);
  assert.equal(canRetry({ status: 409 }), false);
});

test('envio de imagem usa FormData com token e sem Content-Type JSON', async t => {
  const token = 'header.' + Buffer.from(JSON.stringify({ exp: Math.floor(Date.now() / 1000) + 60, roles: ['ADMIN'] })).toString('base64url') + '.signature';
  startSession({ token, administrador: { id: 1, nome: 'Teste' } });
  t.after(() => endSession());
  const { enviarImagemArea, enviarImagemHero, obterSite, renomearArea } = await import('../src/api/api.js');
  const calls = [];
  t.mock.method(globalThis, 'fetch', async (url, options) => {
    calls.push({ url, ...options });
    return new Response(JSON.stringify({ id: 3, nome: 'Civil', heroImagemUrl: null }));
  });
  const arquivo = new Blob([new Uint8Array([0x89, 0x50])], { type: 'image/png' });
  await enviarImagemArea(3, arquivo);
  await enviarImagemHero(arquivo);
  await obterSite();
  await renomearArea(3, ' Civil ', ' Contratos. ');
  assert.equal(calls[0].url, '/api/areas/3/imagem');
  assert.equal(calls[0].method, 'POST');
  assert.ok(calls[0].body instanceof FormData);
  assert.ok(calls[0].body.get('arquivo'));
  assert.equal(calls[0].headers['Content-Type'], undefined);
  assert.equal(calls[0].headers.Authorization, `Bearer ${token}`);
  assert.equal(calls[1].url, '/api/site/imagem-hero');
  assert.equal(calls[2].url, '/api/site');
  assert.equal(calls[2].headers.Authorization, undefined);
  assert.deepEqual(JSON.parse(calls[3].body), { nome: 'Civil', descricao: 'Contratos.' });
});

test('mensagens de envio de imagem: 400, 413 e 503, sem mudar o 503 geral', async () => {
  const { getUploadMessage } = await import('../src/utils/requestMessages.js');
  assert.equal(getUploadMessage({ status: 400 }), requestMessages.invalidImage);
  assert.equal(getUploadMessage({ status: 413 }), requestMessages.imageTooLarge);
  assert.equal(getUploadMessage({ status: 503 }), requestMessages.uploadUnavailable);
  assert.equal(getRequestMessage({ status: 503 }), requestMessages.unavailable);
});

test('validação de imagem no navegador recusa arquivo vazio, tipo errado e acima de 5 MB', async () => {
  const { validarImagem } = await import('../src/utils/images.js');
  assert.match(validarImagem({ type: 'image/png', size: 0 }), /vazio/);
  assert.match(validarImagem({ type: 'image/svg+xml', size: 10 }), /JPEG, PNG ou WebP/);
  assert.match(validarImagem({ type: 'image/jpeg', size: 5 * 1024 * 1024 + 1 }), /5 MB/);
  assert.equal(validarImagem({ type: 'image/webp', size: 1000 }), '');
});

test('usuários e senha: rotas, métodos e mensagem do servidor no erro', async t => {
  const token = 'header.' + Buffer.from(JSON.stringify({ exp: Math.floor(Date.now() / 1000) + 60, roles: ['ADMIN'] })).toString('base64url') + '.signature';
  startSession({ token, administrador: { id: 1, nome: 'Teste' } });
  t.after(() => endSession());
  const api = await import('../src/api/api.js');
  const calls = [];
  t.mock.method(globalThis, 'fetch', async (url, options) => {
    calls.push({ url, ...options });
    if (url.endsWith('/admin/usuarios') && options.method === 'POST') {
      return new Response(JSON.stringify({ status: 409, mensagem: 'Já existe um usuário com esse e-mail.' }), { status: 409 });
    }
    return options.method === 'DELETE' ? new Response(null, { status: 204 }) : new Response(JSON.stringify([{ id: 2, nome: 'B', email: 'b@x' }]));
  });
  await api.listarUsuarios();
  await assert.rejects(api.criarUsuario({ nome: 'B', email: 'b@x', senhaProvisoria: 'x' }), error => {
    assert.equal(error.status, 409);
    assert.equal(error.serverMessage, 'Já existe um usuário com esse e-mail.');
    return true;
  });
  await api.redefinirSenhaUsuario(2, 'nova-provisoria-123');
  await api.removerUsuario(2);
  await api.trocarSenha('atual-123456789', 'nova-senha-1234');
  assert.deepEqual(calls.map(c => [c.url, c.method]), [
    ['/api/admin/usuarios', 'GET'], ['/api/admin/usuarios', 'POST'], ['/api/admin/usuarios/2/senha', 'POST'],
    ['/api/admin/usuarios/2', 'DELETE'], ['/api/auth/senha', 'PUT'],
  ]);
  assert.deepEqual(JSON.parse(calls[4].body), { senhaAtual: 'atual-123456789', novaSenha: 'nova-senha-1234' });
  assert.ok(calls.every(c => c.headers.Authorization === `Bearer ${token}`));
});

test('senhas: provisória aleatória e validação da nova senha', async () => {
  const { gerarSenhaProvisoria, validarNovaSenha } = await import('../src/utils/passwords.js');
  const a = gerarSenhaProvisoria();
  assert.equal(a.length, 14);
  assert.notEqual(a, gerarSenhaProvisoria());
  assert.equal(validarNovaSenha(a, a), '');
  assert.match(validarNovaSenha('curta', 'curta'), /12 caracteres/);
  assert.match(validarNovaSenha('uma-senha-longa', 'outra-senha-xx'), /confirmação/);
});
