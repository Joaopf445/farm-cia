package com.farmacia.mensageria;

import com.farmacia.eventos.EventoVenda;
import com.farmacia.servico.AnsServico;
import com.farmacia.servico.SefazServico;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ConsumidorEventoVenda {

    private final SefazServico sefazServico;
    private final AnsServico ansServico;

    @KafkaListener(topics = "farmacia.venda.concluida", groupId = "notificacao-service-group")
    public void aoReceberVendaConcluida(EventoVenda evento) {
        log.info("[V2] Evento de venda recebido via Kafka: {}", evento.idVenda());
        try {
            sefazServico.emitirNfe(evento);
            ansServico.registrarReceitas(evento);
        } catch (Exception e) {
            log.error("Erro ao processar evento de venda {}: {}", evento.idVenda(), e.getMessage(), e);
        }
    }
}
