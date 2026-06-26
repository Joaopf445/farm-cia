package com.farmacia.mensageria;

import com.farmacia.eventos.EventoVenda;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class PublicadorEventoVenda {

    private static final String TOPICO_VENDA_CONCLUIDA = "farmacia.venda.concluida";

    private final KafkaTemplate<String, EventoVenda> kafkaTemplate;

    public void publicarVendaConcluida(EventoVenda evento) {
        log.info("[V2] Publicando evento de venda no Kafka - topico: {}, idVenda: {}",
                TOPICO_VENDA_CONCLUIDA, evento.idVenda());
        kafkaTemplate.send(TOPICO_VENDA_CONCLUIDA, String.valueOf(evento.idVenda()), evento);
    }
}
