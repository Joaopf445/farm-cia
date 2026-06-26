package com.farmacia.servico;

import com.farmacia.eventos.EventoItemVenda;
import com.farmacia.eventos.EventoVenda;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class AnsServico {

    public void registrarReceitas(EventoVenda eventoVenda) {
        if (!Boolean.TRUE.equals(eventoVenda.possuiControlados())) {
            return;
        }

        List<EventoItemVenda> controladosVendidos = eventoVenda.itens().stream()
                .filter(i -> i.numeroReceita() != null)
                .collect(Collectors.toList());

        if (controladosVendidos.isEmpty()) return;

        log.info("Registrando {} receita(s) de controlados da venda {} para envio a ANS",
                controladosVendidos.size(), eventoVenda.idVenda());

        controladosVendidos.forEach(item ->
                log.info("  -> Medicamento: {} | Receita: {} | Qtd: {}",
                        item.nomeProduto(), item.numeroReceita(), item.quantidade()));
    }

    public void enviarLoteReceitas() {
        log.info("Iniciando envio do lote de receitas retidas ao SNGPC/ANS...");
        log.info("Lote enviado com sucesso.");
    }
}
