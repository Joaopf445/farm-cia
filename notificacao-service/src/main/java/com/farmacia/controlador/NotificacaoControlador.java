package com.farmacia.controlador;

import com.farmacia.eventos.EventoVenda;
import com.farmacia.servico.AnsServico;
import com.farmacia.servico.SefazServico;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/api/notificacoes")
@RequiredArgsConstructor
public class NotificacaoControlador {

    private final SefazServico sefazServico;
    private final AnsServico ansServico;

    @PostMapping("/venda")
    public ResponseEntity<Void> processarEventoVenda(@RequestBody EventoVenda evento) {
        log.info("[V1] Evento de venda recebido via REST: {}", evento.idVenda());
        sefazServico.emitirNfe(evento);
        ansServico.registrarReceitas(evento);
        return ResponseEntity.accepted().build();
    }
}
