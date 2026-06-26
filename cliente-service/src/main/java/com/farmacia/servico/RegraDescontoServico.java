package com.farmacia.servico;

import com.farmacia.modelo.Cliente;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Slf4j
@Service
public class RegraDescontoServico {

    public BigDecimal calcularDescontoFidelidade(Cliente cliente, BigDecimal valorCompra, String idFarmacia) {
        BigDecimal percentual = cliente.getPercentualDescontoFidelidade();
        if (percentual.compareTo(BigDecimal.ZERO) == 0) return BigDecimal.ZERO;
        return valorCompra.multiply(percentual).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    public BigDecimal calcularDescontoIdosoConvenio(Cliente cliente, BigDecimal valorCompra) {
        BigDecimal descontoConvenio = valorCompra.multiply(BigDecimal.valueOf(0.15)).setScale(2, RoundingMode.HALF_UP);
        BigDecimal descontoFabricante = valorCompra.multiply(BigDecimal.valueOf(0.10)).setScale(2, RoundingMode.HALF_UP);
        return descontoConvenio.max(descontoFabricante);
    }
}
