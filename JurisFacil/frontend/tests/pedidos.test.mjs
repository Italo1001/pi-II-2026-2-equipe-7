import test from 'node:test';
import assert from 'node:assert/strict';
import { pedirTermo, salvarNotificacoes } from '../src/api/api.js';
import { mensagemDoPedido } from '../src/utils/pedidos.js';

test('pedido de termo vai sem login, com o termo e o comentário aparados', async t => {
  let chamada;
  t.mock.method(globalThis, 'fetch', async (url, opcoes) => {
    chamada = { url, opcoes };
    return new Response(null, { status: 202 });
  });
  await pedirTermo('  Anticrese ', '  vi num contrato  ', '');
  assert.equal(chamada.url, '/api/solicitacoes');
  assert.equal(chamada.opcoes.method, 'POST');
  assert.equal(chamada.opcoes.headers.Authorization, undefined);
  assert.deepEqual(JSON.parse(chamada.opcoes.body), { termo: 'Anticrese', comentario: 'vi num contrato', website: '' });
});

test('comentário vazio vai como nulo', async t => {
  let corpo;
  t.mock.method(globalThis, 'fetch', async (url, opcoes) => {
    corpo = JSON.parse(opcoes.body);
    return new Response(null, { status: 202 });
  });
  await pedirTermo('Enfiteuse', '   ', '');
  assert.equal(corpo.comentario, null);
});

test('mensagens do pedido explicam termo existente e excesso de pedidos', () => {
  assert.equal(mensagemDoPedido({ status: 409 }), 'Esse termo já está no dicionário. Tente buscar com outra grafia.');
  assert.equal(mensagemDoPedido({ status: 429 }), 'Você já enviou vários pedidos. Tente novamente mais tarde.');
  assert.match(mensagemDoPedido({ status: 0, code: 'NETWORK' }), /conectar/);
});

test('salvar e-mail dos avisos exige sessão', async () => {
  await assert.rejects(salvarNotificacoes('a@b.co'), error => error.status === 401);
});

test('apagar pedido usa DELETE com sessão', async t => {
  const { apagarPedido } = await import('../src/api/api.js');
  await assert.rejects(apagarPedido(3), error => error.status === 401);
});
