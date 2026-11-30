package com.jc.appfinanzas.dto;

public record CambioDivisaDTO(
    Integer cuentaOrigenId,
    Integer cuentaDestinoId,
    Double montoOrigen,
    Double tasaCambio,
    String concepto
) {}
