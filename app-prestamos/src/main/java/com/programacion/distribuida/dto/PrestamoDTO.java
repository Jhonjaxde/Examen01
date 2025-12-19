package com.programacion.distribuida.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;

@Getter
@Setter
@ToString
public class PrestamoDTO {

    private Integer id;
    private Integer clienteId;
    private BigDecimal montoTotal;
    private BigDecimal tasaInteres;

    // Campos derivados (NO persistentes)
    private BigDecimal totalPagado;
    private BigDecimal saldo;
}