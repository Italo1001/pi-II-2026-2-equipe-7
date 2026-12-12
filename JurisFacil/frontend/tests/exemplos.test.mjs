import test from 'node:test';
import assert from 'node:assert/strict';
import { listarExemplos } from '../src/api/api.js';

test('exemplos do termo vêm da rota pública e só com texto preenchido', async t => {
  let url;
  t.mock.method(globalThis, 'fetch', async (u, opcoes) => {
    url = u;
    assert.equal(opcoes.headers.Authorization, undefined);
    return new Response(JSON.stringify([{ id: 1, termoId: 7, texto: 'Exemplo um.' }, { id: 2, termoId: 7, texto: '  ' }]));
  });
  assert.deepEqual(await listarExemplos(7), [{ id: 1, termoId: 7, texto: 'Exemplo um.' }]);
  assert.equal(url, '/api/termos/7/exemplos');
});

test('resposta que não é lista é tratada como inválida', async t => {
  t.mock.method(globalThis, 'fetch', async () => new Response('{"x":1}'));
  await assert.rejects(listarExemplos(7), error => error.code === 'INVALID_RESPONSE');
});
