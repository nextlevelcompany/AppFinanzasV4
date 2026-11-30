package com.jc.appfinanzas.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.jc.appfinanzas.entity.Cuenta;

public interface CuentaRepository extends JpaRepository<Cuenta, Integer> {
}
