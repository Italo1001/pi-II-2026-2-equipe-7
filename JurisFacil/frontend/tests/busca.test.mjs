import test from 'node:test';
import assert from 'node:assert/strict';
import { sugestoesDisponiveis } from '../src/utils/search.js';

const termos = [{ term: 'Habeas Corpus' }, { term: 'Dano moral' }, { term: 'Preclusão' }];

test('só sugere termos que existem no dicionário, até 3', () => {
  assert.deepEqual(
    sugestoesDisponiveis(termos, ['Liminar', 'Habeas corpus', 'Jurisprudência', 'Dano moral', 'Preclusao', 'Usucapião']),
    ['Habeas Corpus', 'Dano moral', 'Preclusão'],
  );
});

test('sem termos, nenhuma sugestão', () => {
  assert.deepEqual(sugestoesDisponiveis([], ['Habeas corpus']), []);
});
