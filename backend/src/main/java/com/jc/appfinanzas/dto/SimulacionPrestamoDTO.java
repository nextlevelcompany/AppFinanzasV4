package com.jc.appfinanzas.dto;

import java.util.List;

public record SimulacionPrestamoDTO(
    double montoPrestado,
    double tasaInteresAnual,
    int plazoMeses,
    double cuotaMensual,
    double totalIntereses,
    double totalPagar,
    List<CuotaSimuladaDTO> cronograma
) {
    public record CuotaSimuladaDTO(
        int numeroCuota,
        double montoCuota,
        double capital,
        double interes,
        double saldoRestante,
        String fechaVencimiento
    ) {}
}
