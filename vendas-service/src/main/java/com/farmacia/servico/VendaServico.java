package com.farmacia.servico;

import com.farmacia.cliente.ClienteCliente;
import com.farmacia.cliente.NotificacaoCliente;
import com.farmacia.cliente.ProdutoCliente;
import com.farmacia.dto.ProdutoDTO;
import com.farmacia.enums.CanalVenda;
import com.farmacia.eventos.EventoItemVenda;
import com.farmacia.eventos.EventoVenda;
import com.farmacia.modelo.ComissaoVendedor;
import com.farmacia.modelo.ItemVenda;
import com.farmacia.modelo.Venda;
import com.farmacia.repositorio.ComissaoRepositorio;
import com.farmacia.repositorio.VendaRepositorio;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class VendaServico {

    private final VendaRepositorio vendaRepositorio;
    private final ComissaoRepositorio comissaoRepositorio;
    private final ProdutoCliente produtoCliente;
    private final ClienteCliente clienteCliente;
    private final NotificacaoCliente notificacaoCliente;

    private static final BigDecimal PERCENTUAL_COMISSAO = new BigDecimal("3.00");

    @Transactional
    public Venda processarVenda(RequisicaoVenda requisicao) {
        log.info("Iniciando venda - canal: {}, farmacia: {}", requisicao.canalVenda(), requisicao.idFarmacia());

        List<ItemVenda> itens = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO;
        boolean possuiControlados = false;

        for (RequisicaoVenda.RequisicaoItemVenda itemReq : requisicao.itens()) {
            ProdutoDTO produto = produtoCliente.buscarProduto(itemReq.idProduto());

            if (Boolean.TRUE.equals(produto.controlado())) {
                possuiControlados = true;
                if (requisicao.idCliente() == null) {
                    throw new IllegalStateException(
                            "Medicamento controlado requer cliente cadastrado: " + produto.nome());
                }
                if (itemReq.numeroReceita() == null) {
                    throw new IllegalStateException("Receita obrigatoria para: " + produto.nome());
                }
            }

            BigDecimal totalItem = produto.preco().multiply(BigDecimal.valueOf(itemReq.quantidade()));
            subtotal = subtotal.add(totalItem);

            ItemVenda itemVenda = ItemVenda.builder()
                    .idProduto(produto.id())
                    .nomeProduto(produto.nome())
                    .tipoProduto(produto.tipoProduto())
                    .quantidade(itemReq.quantidade())
                    .precoUnitario(produto.preco())
                    .precoTotal(totalItem)
                    .numeroReceita(itemReq.numeroReceita())
                    .medicoPrescritor(itemReq.medicoPrescritor())
                    .crm(itemReq.crm())
                    .build();
            itens.add(itemVenda);
        }

        BigDecimal desconto = BigDecimal.ZERO;
        String tipoDesconto = "NENHUM";
        if (requisicao.idCliente() != null) {
            desconto = clienteCliente.calcularDesconto(requisicao.idCliente(), subtotal, requisicao.idFarmacia());
            tipoDesconto = "BONIFICACAO_OU_CONVENIO";
        }

        BigDecimal total = subtotal.subtract(desconto);

        Venda venda = Venda.builder()
                .idCliente(requisicao.idCliente())
                .cpfCliente(requisicao.cpfCliente())
                .nomeClienteParaNf(requisicao.nomeClienteParaNf())
                .canalVenda(CanalVenda.valueOf(requisicao.canalVenda()))
                .idVendedor(requisicao.idVendedor())
                .subtotal(subtotal)
                .valorDesconto(desconto)
                .valorTotal(total)
                .tipoDesconto(tipoDesconto)
                .possuiControlados(possuiControlados)
                .idFarmacia(requisicao.idFarmacia())
                .build();

        venda = vendaRepositorio.save(venda);
        Venda vendaSalva = venda;
        itens.forEach(i -> i.setVenda(vendaSalva));
        venda.setItens(itens);
        venda = vendaRepositorio.save(venda);

        for (RequisicaoVenda.RequisicaoItemVenda itemReq : requisicao.itens()) {
            produtoCliente.baixarEstoque(itemReq.idProduto(), itemReq.quantidade());
        }

        if (requisicao.idCliente() != null) {
            clienteCliente.registrarCompra(requisicao.idCliente(), total);
        }

        if (CanalVenda.BALCAO.name().equals(requisicao.canalVenda()) && requisicao.idVendedor() != null) {
            registrarComissao(requisicao.idVendedor(), venda.getId(), total);
        }

        EventoVenda evento = paraEventoVenda(venda);
        notificacaoCliente.notificarVenda(evento);

        log.info("Venda {} finalizada. Total: R$ {}", venda.getId(), total);
        return venda;
    }

    private void registrarComissao(Long idVendedor, Long idVenda, BigDecimal valorVenda) {
        BigDecimal valorComissao = valorVenda
                .multiply(PERCENTUAL_COMISSAO)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);

        ComissaoVendedor comissao = ComissaoVendedor.builder()
                .idVendedor(idVendedor)
                .idVenda(idVenda)
                .valorVenda(valorVenda)
                .percentualComissao(PERCENTUAL_COMISSAO)
                .valorComissao(valorComissao)
                .build();

        comissaoRepositorio.save(comissao);
        log.info("Comissao registrada para vendedor {}: R$ {}", idVendedor, valorComissao);
    }

    public List<Venda> buscarPorPeriodo(LocalDateTime inicio, LocalDateTime fim, String idFarmacia) {
        return vendaRepositorio.buscarPorPeriodoEFarmacia(inicio, fim, idFarmacia);
    }

    private EventoVenda paraEventoVenda(Venda venda) {
        List<EventoItemVenda> eventosItens = venda.getItens().stream()
                .map(i -> new EventoItemVenda(i.getIdProduto(), i.getNomeProduto(),
                        i.getTipoProduto(), i.getQuantidade(), i.getPrecoUnitario(), i.getNumeroReceita()))
                .collect(Collectors.toList());

        return new EventoVenda(venda.getId(), venda.getIdCliente(), venda.getCpfCliente(),
                eventosItens, venda.getValorTotal(), venda.getValorDesconto(),
                venda.getCanalVenda().name(), venda.getIdVendedor(),
                venda.getPossuiControlados(), venda.getDataVenda(), venda.getIdFarmacia());
    }
}
