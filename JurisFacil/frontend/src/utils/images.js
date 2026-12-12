// Conferência rápida no navegador; o servidor valida de novo pelo conteúdo do arquivo.
export const TIPOS_DE_IMAGEM = ['image/jpeg', 'image/png', 'image/webp'];
export const TAMANHO_MAXIMO_IMAGEM = 5 * 1024 * 1024;

export function validarImagem(arquivo) {
  if (!TIPOS_DE_IMAGEM.includes(arquivo?.type)) return 'Envie uma imagem JPEG, PNG ou WebP.';
  if (arquivo.size === 0) return 'O arquivo está vazio. Escolha outra imagem.';
  if (arquivo.size > TAMANHO_MAXIMO_IMAGEM) return 'A imagem deve ter no máximo 5 MB.';
  return '';
}
