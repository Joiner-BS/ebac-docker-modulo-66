package br.com.ebac.docker.api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

// Expõe o endpoint utilizado para validar a aplicação.
@RestController
public class MensagemController {

    @GetMapping("/mensagem")
    public MensagemResponse consultar() {
        return new MensagemResponse(
                "API Spring Boot do modulo 66 funcionando.",
                "ebac-docker-modulo-66"
        );
    }
}