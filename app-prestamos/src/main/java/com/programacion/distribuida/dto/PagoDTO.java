package com.programacion.distribuida.dto;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.LocalDate;

@Getter
@Setter
@ToString
public class PagoDTO {

    private Integer id;
    private Integer prestamoId;
    private BigDecimal monto;
    private LocalDate fechaPago;
}