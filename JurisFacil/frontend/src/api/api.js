import { endSession, getAccessToken, getSessionSnapshot } from '../auth/session.js';

// import.meta.env só existe no build do Vite; nos testes do Node fica indefinido.
const API_URL = import.meta.env?.VITE_API_URL || '/api';

export class ApiError extends Error {
  constructor(status, code) {
    super(`Falha na API: ${code} (${status})`);
    this.name = 'ApiError';
    this.status = status;
    this.code = code;
  }
}

async function requestJson(path, { signal, method = 'GET', data, formData, authenticated = false } = {}) {
  const token = authenticated ? getAccessToken() : null;
  if (authenticated && !token) {
    throw new ApiError(401, getSessionSnapshot().reason === 'expired' ? 'SESSION_EXPIRED' : 'AUTH_REQUIRED');
  }
  const headers = { Accept: 'application/json' };
  if (data !== undefined) headers['Content-Type'] = 'application/json';
  if (token) headers.Authorization = `Bearer ${token}`;
  let resposta;
  try {
    resposta = await fetch(`${API_URL}${path}`, {
      signal, method, headers,
      // FormData: o navegador define o Content-Type com o boundary do multipart.
      body: formData ?? (data === undefined ? undefined : JSON.stringify(data)),
    });
  } catch (error) {
    if (error.name === 'AbortError') throw error;
    throw new ApiError(0, 'NETWORK');
  }
  if (resposta.status === 401 && token) {
    endSession('invalid', token);
    throw new ApiError(401, 'SESSION_INVALID');
  }
  if (!resposta.ok) {
    const erro = new ApiError(resposta.status, 'HTTP');
    // Mensagem do servidor (ex.: "A senha atual está incorreta."), mostrada só onde faz sentido.
    try {
      const corpo = await resposta.json();
      if (typeof corpo?.mensagem === 'string') erro.serverMessage = corpo.mensagem;
    } catch { /* corpo vazio ou não JSON */ }
    throw erro;
  }
  // 204 e 202 (pedido aceito) vêm sem corpo.
  if (resposta.status === 204 || resposta.status === 202) return null;
  try {
    return await resposta.json();
  } catch (error) {
    if (error.name === 'AbortError') throw error;
    throw new ApiError(resposta.status, 'INVALID_RESPONSE');
  }
}

async function requestList(path, options) {
  const data = await requestJson(path, options);
  if (!Array.isArray(data) || data.some(item => !item || item.id == null || typeof item.nome !== 'string')) {
    throw new ApiError(200, 'INVALID_RESPONSE');
  }
  return data;
}

export const listarTermos = (options) => requestList('/termos', options);
export const buscarTermo = (id, options) => requestJson(`/termos/${encodeURIComponent(id)}`, options);
export const pesquisarTermo = (q, options) => requestList(`/termos/busca?${new URLSearchParams({ q })}`, options);
export const listarCategorias = (options) => requestList('/categorias', options);
export const listarAreas = (options) => requestList('/areas', options);
export const cadastrarTermo = (dados, options) => requestJson('/termos', { ...options, authenticated: true, method: 'POST', data: dados });
export const editarTermo = (id, dados, options) => requestJson(`/termos/${encodeURIComponent(id)}`, { ...options, authenticated: true, method: 'PUT', data: dados });
export const excluirTermo = (id, options) => requestJson(`/termos/${encodeURIComponent(id)}`, { ...options, authenticated: true, method: 'DELETE' });
// Painel administrativo (exige sessão de administrador)
export const listarTermosAdmin = (options) => requestList('/admin/termos', { ...options, authenticated: true });
export const buscarTermoAdmin = (id, options) => requestJson(`/admin/termos/${encodeURIComponent(id)}`, { ...options, authenticated: true });
export const listarExemplosAdmin = (id, options) => requestJson('/admin/termos/' + encodeURIComponent(id) + '/exemplos', { ...options, authenticated: true });
export const alterarAtivoTermo = (id, ativo, options) => requestJson(`/termos/${encodeURIComponent(id)}/ativo`, { ...options, authenticated: true, method: 'PATCH', data: { ativo } });
const criarNomeado = (base) => (nome, options) => requestJson(base, { ...options, authenticated: true, method: 'POST', data: { nome: nome.trim() } });
const renomearNomeado = (base) => (id, nome, options) => requestJson(`${base}/${encodeURIComponent(id)}`, { ...options, authenticated: true, method: 'PUT', data: { nome: nome.trim() } });
const excluirNomeado = (base) => (id, options) => requestJson(`${base}/${encodeURIComponent(id)}`, { ...options, authenticated: true, method: 'DELETE' });
export const criarArea = criarNomeado('/areas');
export const renomearArea = (id, nome, descricao, options) => requestJson(`/areas/${encodeURIComponent(id)}`, { ...options, authenticated: true, method: 'PUT', data: { nome: nome.trim(), descricao: descricao?.trim() || null } });
export const excluirArea = excluirNomeado('/areas');
export const criarCategoria = criarNomeado('/categorias');
export const renomearCategoria = renomearNomeado('/categorias');
export const excluirCategoria = excluirNomeado('/categorias');
// Imagens do site (somente administradores) e configuração pública
const comArquivo = arquivo => { const dados = new FormData(); dados.append('arquivo', arquivo); return dados; };
export const enviarImagemArea = (id, arquivo, options) => requestJson(`/areas/${encodeURIComponent(id)}/imagem`, { ...options, authenticated: true, method: 'POST', formData: comArquivo(arquivo) });
export const enviarImagemHero = (arquivo, options) => requestJson('/site/imagem-hero', { ...options, authenticated: true, method: 'POST', formData: comArquivo(arquivo) });
export const obterSite = (options) => requestJson('/site', options);
// Usuários do painel e senha
export const listarUsuarios = (options) => requestList('/admin/usuarios', { ...options, authenticated: true });
export const criarUsuario = (dados, options) => requestJson('/admin/usuarios', { ...options, authenticated: true, method: 'POST', data: { nome: dados.nome.trim(), email: dados.email.trim(), senhaProvisoria: dados.senhaProvisoria } });
export const redefinirSenhaUsuario = (id, senhaProvisoria, options) => requestJson(`/admin/usuarios/${encodeURIComponent(id)}/senha`, { ...options, authenticated: true, method: 'POST', data: { senhaProvisoria } });
export const removerUsuario = (id, options) => requestJson(`/admin/usuarios/${encodeURIComponent(id)}`, { ...options, authenticated: true, method: 'DELETE' });
export const trocarSenha = (senhaAtual, novaSenha, options) => requestJson('/auth/senha', { ...options, authenticated: true, method: 'PUT', data: { senhaAtual, novaSenha } });
export const autenticar = (email, senha, options) => requestJson('/auth/login', { ...options, authenticated: false, method: 'POST', data: { email: email.trim(), senha } });
// Pedido de novo termo (público) e painel de pedidos (administradores; avisos só o master).
export const pedirTermo = (termo, comentario, website, options) => requestJson('/solicitacoes', {
  ...options, method: 'POST',
  data: { termo: termo.trim(), comentario: comentario?.trim() || null, website: website ?? '' },
});
export async function listarPedidos(options) {
  const data = await requestJson('/admin/solicitacoes', { ...options, authenticated: true });
  if (!Array.isArray(data) || data.some(item => !item || item.id == null || typeof item.termo !== 'string')) {
    throw new ApiError(200, 'INVALID_RESPONSE');
  }
  return data;
}
export const alterarStatusPedido = (id, status, options) => requestJson(`/admin/solicitacoes/${encodeURIComponent(id)}`, { ...options, authenticated: true, method: 'PATCH', data: { status } });
export const obterNotificacoes = (options) => requestJson('/admin/notificacoes', { ...options, authenticated: true });
export const salvarNotificacoes = (email, options) => requestJson('/admin/notificacoes', { ...options, authenticated: true, method: 'PUT', data: { email: email.trim() } });
export const testarNotificacoes = (options) => requestJson('/admin/notificacoes/teste', { ...options, authenticated: true, method: 'POST' });
// Exemplos de uso do termo (página pública). Ignora itens sem texto.
export async function listarExemplos(id, options) {
  const data = await requestJson(`/termos/${encodeURIComponent(id)}/exemplos`, options);
  if (!Array.isArray(data)) throw new ApiError(200, 'INVALID_RESPONSE');
  return data.filter(item => item && typeof item.texto === 'string' && item.texto.trim());
}
export const apagarPedido = (id, options) => requestJson(`/admin/solicitacoes/${encodeURIComponent(id)}`, { ...options, authenticated: true, method: 'DELETE' });
