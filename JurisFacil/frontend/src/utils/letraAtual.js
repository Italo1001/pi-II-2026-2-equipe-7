// Letra cuja seção já passou da linha de leitura (logo abaixo do cabeçalho fixo).
// secoes: [{ letra, topo }] em ordem, com o topo de cada seção em relação à janela.
export function letraAtual(secoes, linha) {
  let atual = null;
  for (const { letra, topo } of secoes) {
    if (topo <= linha) atual = letra;
    else break;
  }
  return atual;
}
