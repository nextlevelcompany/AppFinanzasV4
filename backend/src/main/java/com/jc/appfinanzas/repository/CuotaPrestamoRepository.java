package com.jc.appfinanzas.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jc.appfinanzas.entity.CuotaPrestamo;

public interface CuotaPrestamoRepository extends JpaRepository<CuotaPrestamo, Integer> {
    List<CuotaPrestamo> findByPrestamoIdOrderByNumeroCuotaAsc(Integer prestamoId);
}
