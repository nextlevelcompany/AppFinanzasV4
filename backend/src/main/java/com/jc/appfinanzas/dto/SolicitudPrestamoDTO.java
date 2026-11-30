package com.jc.appfinanzas.dto;

public record SolicitudPrestamoDTO(
    Integer cuentaDestinoId,
    Double monto,
    Double tasaInteresAnual,
    Integer plazoMeses
) {}
