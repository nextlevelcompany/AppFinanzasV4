package com.jc.appfinanzas.dto;

public record OperacionResultadoDTO(
    boolean exito,
    String mensaje,
    Object datos
) {}
