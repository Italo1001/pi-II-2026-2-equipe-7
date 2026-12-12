import test from 'node:test';
import assert from 'node:assert/strict';
import { limitePorLetra, agruparPorLetra, TERMOS_POR_CLIQUE } from '../src/utils/indice.js';

test('cada letra mostra no máximo 3 termos (2 ou 3), sem o mesmo número em todas', () => {
  const limites = 'ABCDEFGHIJKLMNOPQRSTUVWXYZ'.split('').map(limitePorLetra);
  assert.ok(limites.every(n => n >= 2 && n <= 3));
  assert.equal(new Set(limites).size, 2);
  assert.notEqual(limites[0], limites[1]);
  assert.equal(limitePorLetra('A'), limitePorLetra('A'));
});

test('agrupa por letra, mostra a amostra e informa quantos ficaram escondidos', () => {
  const termos = 'abcdefg'.split('').map((s, i) => ({ id: i, letter: 'A', term: 'A' + s }))
    .concat([{ id: 9, letter: 'B', term: 'Bx' }]);
  const grupos = agruparPorLetra(termos);
  assert.deepEqual(grupos.map(g => g.letter), ['A', 'B']);
  const a = grupos[0];
  assert.equal(a.visiveis.length, limitePorLetra('A'));
  assert.deepEqual(a.visiveis.map(t => t.term), termos.slice(0, a.visiveis.length).map(t => t.term));
  assert.equal(a.escondidos, 7 - a.visiveis.length);
  assert.equal(a.todos.length, 7);
  assert.equal(grupos[1].escondidos, 0);
});

test('cada "Ver mais" abre mais 5 termos da letra, sem passar do total', () => {
  const termos = Array.from({ length: 14 }, (_, i) => ({ id: i, letter: 'A', term: `A${String(i).padStart(2, '0')}` }));
  const base = limitePorLetra('A');
  const [umClique] = agruparPorLetra(termos, { A: 1 });
  assert.equal(umClique.visiveis.length, base + 5);
  assert.equal(umClique.escondidos, 14 - base - 5);
  const [muitosCliques] = agruparPorLetra(termos, { A: 9 });
  assert.equal(muitosCliques.visiveis.length, 14);
  assert.equal(muitosCliques.escondidos, 0);
  assert.equal(TERMOS_POR_CLIQUE, 5);
});

test('"Ver menos" só aparece quando a letra foi aberta até o fim', () => {
  const termos = Array.from({ length: 9 }, (_, i) => ({ id: i, letter: 'B', term: `B${i}` }));
  assert.equal(agruparPorLetra(termos)[0].podeRecolher, false);
  assert.equal(agruparPorLetra(termos, { B: 1 })[0].podeRecolher, false);
  const [aberta] = agruparPorLetra(termos, { B: 2 });
  assert.equal(aberta.escondidos, 0);
  assert.equal(aberta.podeRecolher, true);
  const [recolhida] = agruparPorLetra(termos, { B: 0 });
  assert.equal(recolhida.visiveis.length, limitePorLetra('B'));
  const poucos = [{ id: 1, letter: 'C', term: 'C1' }];
  assert.equal(agruparPorLetra(poucos, { C: 3 })[0].podeRecolher, false);
});
