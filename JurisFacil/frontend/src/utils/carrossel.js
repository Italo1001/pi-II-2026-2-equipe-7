// Próxima posição do carrossel de Áreas do Direito: anda um cartão por vez e dá a volta
// (do último cartão volta ao primeiro, e do primeiro, para trás, vai ao último).
export function proximaPosicao(atual, passo, maximo, direcao) {
  if (maximo <= 0) return 0;
  const folga = 2;
  if (direcao > 0) return atual >= maximo - folga ? 0 : Math.min(maximo, atual + passo);
  return atual <= folga ? maximo : Math.max(0, atual - passo);
}
