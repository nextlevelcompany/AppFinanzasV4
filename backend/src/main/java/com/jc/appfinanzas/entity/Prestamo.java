package com.jc.appfinanzas.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "prestamos")
public class Prestamo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private double montoPrestado;
    private double tasaInteresAnual;
    private int plazoMeses;
    private double cuotaMensual;
    private double totalPagar;
    private double saldoPendiente;
    private String estado; // "ACTIVO", "CANCELADO"
    private String fechaSolicitud;
    private int cuentaDestinoId;

    @OneToMany(mappedBy = "prestamo", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    private List<CuotaPrestamo> cuotas = new ArrayList<>();

    public Prestamo() {}

    public Prestamo(double montoPrestado, double tasaInteresAnual, int plazoMeses, double cuotaMensual,
                    double totalPagar, double saldoPendiente, String estado, String fechaSolicitud, int cuentaDestinoId) {
        this.montoPrestado = montoPrestado;
        this.tasaInteresAnual = tasaInteresAnual;
        this.plazoMeses = plazoMeses;
        this.cuotaMensual = cuotaMensual;
        this.totalPagar = totalPagar;
        this.saldoPendiente = saldoPendiente;
        this.estado = estado;
        this.fechaSolicitud = fechaSolicitud;
        this.cuentaDestinoId = cuentaDestinoId;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public double getMontoPrestado() { return montoPrestado; }
    public void setMontoPrestado(double montoPrestado) { this.montoPrestado = montoPrestado; }

    public double getTasaInteresAnual() { return tasaInteresAnual; }
    public void setTasaInteresAnual(double tasaInteresAnual) { this.tasaInteresAnual = tasaInteresAnual; }

    public int getPlazoMeses() { return plazoMeses; }
    public void setPlazoMeses(int plazoMeses) { this.plazoMeses = plazoMeses; }

    public double getCuotaMensual() { return cuotaMensual; }
    public void setCuotaMensual(double cuotaMensual) { this.cuotaMensual = cuotaMensual; }

    public double getTotalPagar() { return totalPagar; }
    public void setTotalPagar(double totalPagar) { this.totalPagar = totalPagar; }

    public double getSaldoPendiente() { return saldoPendiente; }
    public void setSaldoPendiente(double saldoPendiente) { this.saldoPendiente = saldoPendiente; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getFechaSolicitud() { return fechaSolicitud; }
    public void setFechaSolicitud(String fechaSolicitud) { this.fechaSolicitud = fechaSolicitud; }

    public int getCuentaDestinoId() { return cuentaDestinoId; }
    public void setCuentaDestinoId(int cuentaDestinoId) { this.cuentaDestinoId = cuentaDestinoId; }

    public List<CuotaPrestamo> getCuotas() { return cuotas; }
    public void setCuotas(List<CuotaPrestamo> cuotas) { this.cuotas = cuotas; }

    public void agregarCuota(CuotaPrestamo cuota) {
        cuotas.add(cuota);
        cuota.setPrestamo(this);
    }
}
