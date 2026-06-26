package com.farmacia.modelo;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "entradas_relatorio")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EntradaRelatorio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long idVenda;
    private Long idCliente;
    private String cpfCliente;

    private Long idProduto;
    private String nomeProduto;
    private String tipoProduto;

    private Integer quantidade;
    private BigDecimal precoUnitario;
    private BigDecimal precoTotal;
    private BigDecimal valorDesconto;

    private String canalVenda;
    private Long idVendedor;
    private String idFarmacia;

    private Boolean controlado;
    private LocalDateTime dataVenda;
}
