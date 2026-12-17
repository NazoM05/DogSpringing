package dogs.service;

/** E-mail pronto para envio (texto simples + HTML). */
public record MensagemEmail(String para, String assunto, String texto, String html) {
}
