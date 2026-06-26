package com.farmacia.servico;

import com.farmacia.eventos.EventoVenda;
import com.farmacia.modelo.EntradaRelatorio;
import com.farmacia.repositorio.RelatorioRepositorio;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class RelatorioServico {

    private final RelatorioRepositorio relatorioRepositorio;

    @Transactional
    public void ingerirEventoVenda(EventoVenda evento) {
        log.info("Ingerindo evento de venda {} para relatorios", evento.idVenda());

        List<EntradaRelatorio> entradas = new ArrayList<>();

        evento.itens().forEach(item -> {
            EntradaRelatorio entrada = EntradaRelatorio.builder()
                    .idVenda(evento.idVenda())
                    .idCliente(evento.idCliente())
                    .cpfCliente(evento.cpfCliente())
                    .idProduto(item.idProduto())
                    .nomeProduto(item.nomeProduto())
                    .tipoProduto(item.tipoProduto())
                    .quantidade(item.quantidade())
                    .precoUnitario(item.precoUnitario())
                    .precoTotal(item.precoUnitario().multiply(BigDecimal.valueOf(item.quantidade())))
                    .valorDesconto(evento.valorDesconto())
                    .canalVenda(evento.canalVenda())
                    .idVendedor(evento.idVendedor())
                    .idFarmacia(evento.idFarmacia())
                    .controlado(item.numeroReceita() != null)
                    .dataVenda(evento.dataVenda())
                    .build();
            entradas.add(entrada);
        });

        relatorioRepositorio.saveAll(entradas);
    }

    public List<EntradaRelatorio> vendasPorPeriodo(LocalDateTime inicio, LocalDateTime fim, String idFarmacia) {
        return relatorioRepositorio.findByDataVendaBetweenAndIdFarmacia(inicio, fim, idFarmacia);
    }

    public List<Map<String, Object>> produtosMaisVendidos(LocalDateTime inicio, LocalDateTime fim, String idFarmacia) {
        List<Object[]> linhas = relatorioRepositorio.buscarProdutosMaisVendidos(inicio, fim, idFarmacia);
        List<Map<String, Object>> resultado = new ArrayList<>();
        for (Object[] linha : linhas) {
            Map<String, Object> mapa = new HashMap<>();
            mapa.put("nomeProduto", linha[0]);
            mapa.put("tipoProduto", linha[1]);
            mapa.put("quantidadeTotal", linha[2]);
            mapa.put("receitaTotal", linha[3]);
            resultado.add(mapa);
        }
        return resultado;
    }

    public List<Map<String, Object>> vendasPorCanal(LocalDateTime inicio, LocalDateTime fim) {
        List<Object[]> linhas = relatorioRepositorio.buscarVendasPorCanal(inicio, fim);
        List<Map<String, Object>> resultado = new ArrayList<>();
        for (Object[] linha : linhas) {
            Map<String, Object> mapa = new HashMap<>();
            mapa.put("canal", linha[0]);
            mapa.put("totalVendas", linha[1]);
            mapa.put("receitaTotal", linha[2]);
            resultado.add(mapa);
        }
        return resultado;
    }

    public List<Map<String, Object>> desempenhoVendedores(LocalDateTime inicio, LocalDateTime fim) {
        List<Object[]> linhas = relatorioRepositorio.buscarDesempenhoVendedores(inicio, fim);
        List<Map<String, Object>> resultado = new ArrayList<>();
        for (Object[] linha : linhas) {
            Map<String, Object> mapa = new HashMap<>();
            mapa.put("idVendedor", linha[0]);
            mapa.put("valorTotalVendas", linha[1]);
            mapa.put("totalPedidos", linha[2]);
            resultado.add(mapa);
        }
        return resultado;
    }

    public List<EntradaRelatorio> vendasControlados(LocalDateTime inicio, LocalDateTime fim) {
        return relatorioRepositorio.buscarVendasControlados(inicio, fim);
    }

    public BigDecimal faturamentoTotal(LocalDateTime inicio, LocalDateTime fim, String idFarmacia) {
        BigDecimal total = relatorioRepositorio.somarFaturamentoPorPeriodo(inicio, fim, idFarmacia);
        return total != null ? total : BigDecimal.ZERO;
    }
}
