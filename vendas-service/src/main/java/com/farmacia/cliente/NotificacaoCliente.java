package com.farmacia.cliente;

import com.farmacia.eventos.EventoVenda;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Slf4j
@Component
@RequiredArgsConstructor
public class NotificacaoCliente {

    private final WebClient.Builder webClientBuilder;

    @Value("${servicos.notificacao-service.url:http://localhost:8084}")
    private String urlNotificacaoService;

    public void notificarVenda(EventoVenda evento) {
        log.info("[V1] Notificando notificacao-service sobre venda {}", evento.idVenda());
        webClientBuilder.build()
                .post()
                .uri(urlNotificacaoService + "/api/notificacoes/venda")
                .bodyValue(evento)
                .retrieve()
                .toBodilessEntity()
                .block();
    }
}
