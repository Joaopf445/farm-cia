package com.farmacia.controlador;

import com.farmacia.modelo.Venda;
import com.farmacia.servico.RequisicaoVenda;
import com.farmacia.servico.VendaServico;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/vendas")
@RequiredArgsConstructor
public class VendaControlador {

    private final VendaServico vendaServico;

    @PostMapping
    public ResponseEntity<Venda> processarVenda(@RequestBody RequisicaoVenda requisicao) {
        Venda venda = vendaServico.processarVenda(requisicao);
        return ResponseEntity.status(HttpStatus.CREATED).body(venda);
    }

    @GetMapping
    public ResponseEntity<List<Venda>> buscarPorPeriodo(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fim,
            @RequestParam(defaultValue = "padrao") String idFarmacia) {
        return ResponseEntity.ok(vendaServico.buscarPorPeriodo(inicio, fim, idFarmacia));
    }
}
