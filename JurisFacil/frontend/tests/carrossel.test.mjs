import test from 'node:test';
import assert from 'node:assert/strict';
import { proximaPosicao } from '../src/utils/carrossel.js';

test('avança um cartão por vez', () => {
  assert.equal(proximaPosicao(0, 400, 1200, 1), 400);
  assert.equal(proximaPosicao(400, 400, 1200, 1), 800);
});

test('depois do último cartão volta ao começo, e antes do primeiro vai ao fim', () => {
  assert.equal(proximaPosicao(1200, 400, 1200, 1), 0);
  assert.equal(proximaPosicao(1199, 400, 1200, 1), 0);
  assert.equal(proximaPosicao(0, 400, 1200, -1), 1200);
  assert.equal(proximaPosicao(1, 400, 1200, -1), 1200);
});

test('perto do fim vai direto ao fim, sem passar', () => {
  assert.equal(proximaPosicao(1000, 400, 1200, 1), 1200);
  assert.equal(proximaPosicao(300, 400, 1200, -1), 0);
});

test('sem espaço para rolar não sai do lugar', () => {
  assert.equal(proximaPosicao(0, 400, 0, 1), 0);
});
