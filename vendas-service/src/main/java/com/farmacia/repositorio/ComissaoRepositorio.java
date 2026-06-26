package com.farmacia.repositorio;

import com.farmacia.modelo.ComissaoVendedor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface ComissaoRepositorio extends JpaRepository<ComissaoVendedor, Long> {

    List<ComissaoVendedor> findByIdVendedor(Long idVendedor);

    List<ComissaoVendedor> findByIdVendedorAndPago(Long idVendedor, Boolean pago);

    @Query("SELECT SUM(c.valorComissao) FROM ComissaoVendedor c WHERE c.idVendedor = :idVendedor AND c.criadoEm BETWEEN :inicio AND :fim")
    BigDecimal somarComissaoPorVendedorEPeriodo(
            @Param("idVendedor") Long idVendedor,
            @Param("inicio") LocalDateTime inicio,
            @Param("fim") LocalDateTime fim);
}
