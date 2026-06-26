package com.farmacia.controlador;

import com.farmacia.eventos.EventoVenda;
import com.farmacia.modelo.EntradaRelatorio;
import com.farmacia.servico.RelatorioServico;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/relatorios")
@RequiredArgsConstructor
public class RelatorioControlador {

    private final RelatorioServico relatorioServico;

    @PostMapping("/ingerir")
    public ResponseEntity<Void> ingerir(@RequestBody EventoVenda evento) {
        relatorioServico.ingerirEventoVenda(evento);
        return ResponseEntity.accepted().build();
    }

    @GetMapping("/vendas-por-periodo")
    public ResponseEntity<List<EntradaRelatorio>> vendasPorPeriodo(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fim,
            @RequestParam(defaultValue = "padrao") String idFarmacia) {
        return ResponseEntity.ok(relatorioServico.vendasPorPeriodo(inicio, fim, idFarmacia));
    }

    @GetMapping("/produtos-mais-vendidos")
    public ResponseEntity<List<Map<String, Object>>> produtosMaisVendidos(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fim,
            @RequestParam(defaultValue = "padrao") String idFarmacia) {
        return ResponseEntity.ok(relatorioServico.produtosMaisVendidos(inicio, fim, idFarmacia));
    }

    @GetMapping("/vendas-por-canal")
    public ResponseEntity<List<Map<String, Object>>> vendasPorCanal(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fim) {
        return ResponseEntity.ok(relatorioServico.vendasPorCanal(inicio, fim));
    }

    @GetMapping("/desempenho-vendedores")
    public ResponseEntity<List<Map<String, Object>>> desempenhoVendedores(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fim) {
        return ResponseEntity.ok(relatorioServico.desempenhoVendedores(inicio, fim));
    }

    @GetMapping("/controlados")
    public ResponseEntity<List<EntradaRelatorio>> controlados(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fim) {
        return ResponseEntity.ok(relatorioServico.vendasControlados(inicio, fim));
    }

    @GetMapping("/faturamento-total")
    public ResponseEntity<BigDecimal> faturamentoTotal(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime inicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime fim,
            @RequestParam(defaultValue = "padrao") String idFarmacia) {
        return ResponseEntity.ok(relatorioServico.faturamentoTotal(inicio, fim, idFarmacia));
    }
}
