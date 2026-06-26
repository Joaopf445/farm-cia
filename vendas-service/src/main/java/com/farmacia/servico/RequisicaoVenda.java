package com.farmacia.servico;

import java.util.List;

public record RequisicaoVenda(
        Long idCliente,
        String cpfCliente,
        String nomeClienteParaNf,
        List<RequisicaoItemVenda> itens,
        String canalVenda,
        Long idVendedor,
        String idFarmacia
) {
    public record RequisicaoItemVenda(
            Long idProduto,
            Integer quantidade,
            String numeroReceita,
            String medicoPrescritor,
            String crm
    ) {}
}
