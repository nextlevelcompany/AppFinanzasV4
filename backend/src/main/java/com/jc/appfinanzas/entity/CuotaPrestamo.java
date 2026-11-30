package com.jc.appfinanzas.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "cuotas_prestamo")
public class CuotaPrestamo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "prestamo_id")
    @JsonIgnore
    private Prestamo prestamo;

    private int numeroCuota;
    private double montoCuota;
    private double capital;
    private double interes;
    private double saldoRestante;
    private String fechaVencimiento;
    private String estado; // "PENDIENTE", "PAGADA"
    private String fechaPago;

    public CuotaPrestamo() {}

    public CuotaPrestamo(int numeroCuota, double montoCuota, double capital, double interes,
                         double saldoRestante, String fechaVencimiento, String estado) {
        this.numeroCuota = numeroCuota;
        this.montoCuota = montoCuota;
        this.capital = capital;
        this.interes = interes;
        this.saldoRestante = saldoRestante;
        this.fechaVencimiento = fechaVencimiento;
        this.estado = estado;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Prestamo getPrestamo() { return prestamo; }
    public void setPrestamo(Prestamo prestamo) { this.prestamo = prestamo; }

    public int getNumeroCuota() { return numeroCuota; }
    public void setNumeroCuota(int numeroCuota) { this.numeroCuota = numeroCuota; }

    public double getMontoCuota() { return montoCuota; }
    public void setMontoCuota(double montoCuota) { this.montoCuota = montoCuota; }

    public double getCapital() { return capital; }
    public void setCapital(double capital) { this.capital = capital; }

    public double getInteres() { return interes; }
    public void setInteres(double interes) { this.interes = interes; }

    public double getSaldoRestante() { return saldoRestante; }
    public void setSaldoRestante(double saldoRestante) { this.saldoRestante = saldoRestante; }

    public String getFechaVencimiento() { return fechaVencimiento; }
    public void setFechaVencimiento(String fechaVencimiento) { this.fechaVencimiento = fechaVencimiento; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getFechaPago() { return fechaPago; }
    public void setFechaPago(String fechaPago) { this.fechaPago = fechaPago; }
}
