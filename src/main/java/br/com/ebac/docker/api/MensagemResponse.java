package br.com.ebac.docker.api;

// Define os dados retornados pela API.
public record MensagemResponse(
        String mensagem,
        String aplicacao
) {
}