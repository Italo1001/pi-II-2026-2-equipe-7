import { getRequestMessage } from './requestMessages.js';

export function mensagemDoPedido(error) {
  if (error?.status === 409) return 'Esse termo já está no dicionário. Tente buscar com outra grafia.';
  if (error?.status === 429) return 'Você já enviou vários pedidos. Tente novamente mais tarde.';
  return getRequestMessage(error);
}
