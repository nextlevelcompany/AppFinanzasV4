package com.jc.appfinanzas.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jc.appfinanzas.entity.Prestamo;

public interface PrestamoRepository extends JpaRepository<Prestamo, Integer> {
    List<Prestamo> findByOrderByFechaSolicitudDesc();
}
