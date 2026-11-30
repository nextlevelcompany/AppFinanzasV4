package com.jc.appfinanzas.dto;

public record TransferenciaDTO(
    Integer cuentaOrigenId,
    Integer cuentaDestinoId,
    Double monto,
    String concepto
) {}
