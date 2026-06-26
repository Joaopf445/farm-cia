package com.farmacia.mensageria;

import com.farmacia.eventos.EventoVenda;
import com.farmacia.servico.RelatorioServico;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ConsumidorEventoRelatorio {

    private final RelatorioServico relatorioServico;

    @KafkaListener(topics = "farmacia.venda.concluida", groupId = "relatorio-service-group")
    public void aoReceberVendaConcluida(EventoVenda evento) {
        log.info("[V2] Evento de venda recebido via Kafka para relatorio: {}", evento.idVenda());
        relatorioServico.ingerirEventoVenda(evento);
    }
}
