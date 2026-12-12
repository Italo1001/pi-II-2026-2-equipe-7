// Quantos termos cada letra mostra de início: no máximo 3, variando entre 2 e 3 sem sequência
// óbvia, para o índice não ficar com todas as letras do mesmo tamanho.
const LIMITES = '32332233232332232323322332';

export function limitePorLetra(letra) {
  const i = letra.toUpperCase().charCodeAt(0) - 65;
  return i >= 0 && i < 26 ? Number(LIMITES[i]) : 3;
}

// Cada clique em "Ver mais" mostra mais estes termos da letra.
export const TERMOS_POR_CLIQUE = 5;

// Recebe os termos já em ordem alfabética e devolve um grupo por letra.
// cliques: quantas vezes "Ver mais" foi usado em cada letra ({ A: 2 }).
export function agruparPorLetra(termos, cliques = {}) {
  const porLetra = new Map();
  for (const termo of termos) {
    if (!porLetra.has(termo.letter)) porLetra.set(termo.letter, []);
    porLetra.get(termo.letter).push(termo);
  }
  return [...porLetra.keys()].sort().map(letter => {
    const todos = porLetra.get(letter);
    const visiveis = todos.slice(0, limitePorLetra(letter) + (cliques[letter] ?? 0) * TERMOS_POR_CLIQUE);
    const escondidos = todos.length - visiveis.length;
    // "Ver menos" aparece quando a letra foi aberta até o último termo.
    const podeRecolher = escondidos === 0 && todos.length > limitePorLetra(letter);
    return { letter, todos, visiveis, escondidos, podeRecolher };
  });
}
