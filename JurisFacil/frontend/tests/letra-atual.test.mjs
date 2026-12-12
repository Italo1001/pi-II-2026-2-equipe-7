import test from 'node:test';
import assert from 'node:assert/strict';
import { letraAtual } from '../src/utils/letraAtual.js';

const secoes = [{ letra: 'A', topo: 100 }, { letra: 'B', topo: 600 }, { letra: 'D', topo: 1100 }];

test('antes do índice nenhuma letra fica ativa', () => {
  assert.equal(letraAtual(secoes, 50), null);
});

test('a letra ativa é a última seção que já passou da linha de leitura', () => {
  assert.equal(letraAtual(secoes, 100), 'A');
  assert.equal(letraAtual(secoes, 599), 'A');
  assert.equal(letraAtual(secoes, 600), 'B');
  assert.equal(letraAtual(secoes, 5000), 'D');
});

test('sem seções não há letra ativa', () => {
  assert.equal(letraAtual([], 300), null);
});
