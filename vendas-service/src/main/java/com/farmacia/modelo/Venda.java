package com.farmacia.modelo;

import com.farmacia.enums.CanalVenda;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "vendas")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Venda {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long idCliente;

    private String cpfCliente;
    private String nomeClienteParaNf;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CanalVenda canalVenda;

    private Long idVendedor;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal;

    @Column(precision = 10, scale = 2)
    private BigDecimal valorDesconto;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal valorTotal;

    private String tipoDesconto;

    private Boolean possuiControlados;

    private String chaveNfe;
    private String statusNfe;

    @Column(nullable = false)
    private String idFarmacia;

    @Column(nullable = false, updatable = false)
    private LocalDateTime dataVenda;

    @OneToMany(mappedBy = "venda", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<ItemVenda> itens;

    @PrePersist
    protected void aoSalvar() {
        dataVenda = LocalDateTime.now();
    }
}
