package com.farmacia.modelo;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "comissoes_vendedor")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ComissaoVendedor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long idVendedor;

    @Column(nullable = false)
    private Long idVenda;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal valorVenda;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal percentualComissao;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal valorComissao;

    @Column(nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    private Boolean pago;

    @PrePersist
    protected void aoSalvar() {
        criadoEm = LocalDateTime.now();
        pago = false;
    }
}
