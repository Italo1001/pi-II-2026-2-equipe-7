package backend.dto;

/**
 * @param personalizado  false quando os avisos vão para o e-mail do próprio master
 * @param envioConfigurado false enquanto a chave do serviço de e-mail não estiver no servidor
 */
public record NotificacaoResponse(String email, boolean personalizado, boolean envioConfigurado) {
}
