package com.farmacia.modelo;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;

@Entity
@Table(name = "clientes")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Cliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(unique = true, nullable = false, length = 11)
    private String cpf;

    private String email;
    private String telefone;
    private LocalDate dataNascimento;

    private Boolean possuiConvenio;
    private String codigoConvenio;
    private String nomeConvenio;

    private Integer totalCompras;
    private BigDecimal totalGasto;

    @Column(nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    private LocalDateTime atualizadoEm;

    @PrePersist
    protected void aoSalvar() {
        criadoEm = LocalDateTime.now();
        totalCompras = 0;
        totalGasto = BigDecimal.ZERO;
    }

    @PreUpdate
    protected void aoAtualizar() {
        atualizadoEm = LocalDateTime.now();
    }

    @Transient
    public boolean isIdoso() {
        if (dataNascimento == null) return false;
        return Period.between(dataNascimento, LocalDate.now()).getYears() >= 60;
    }

    @Transient
    public BigDecimal getPercentualDescontoFidelidade() {
        if (totalCompras == null || totalCompras < 10) return BigDecimal.ZERO;
        int nivel = Math.min(totalCompras / 10, 5);
        return BigDecimal.valueOf(nivel * 2L);
    }
}
