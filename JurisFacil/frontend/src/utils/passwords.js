export const SENHA_MINIMA = 12;

// Senha provisória aleatória (sem caracteres parecidos como l/1 e O/0), para o admin repassar.
export function gerarSenhaProvisoria(tamanho = 14) {
  const alfabeto = 'abcdefghjkmnpqrstuvwxyzABCDEFGHJKMNPQRSTUVWXYZ23456789';
  const valores = new Uint32Array(tamanho);
  crypto.getRandomValues(valores);
  return Array.from(valores, valor => alfabeto[valor % alfabeto.length]).join('');
}

export function validarNovaSenha(senha, confirmacao) {
  if (!senha || senha.length < SENHA_MINIMA) return `A senha deve ter pelo menos ${SENHA_MINIMA} caracteres.`;
  if (new TextEncoder().encode(senha).length > 72) return 'A senha é longa demais.';
  if (confirmacao !== undefined && senha !== confirmacao) return 'A confirmação não é igual à nova senha.';
  return '';
}
