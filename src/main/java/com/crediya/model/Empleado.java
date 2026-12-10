package com.crediya.model;

import com.crediya.util.Formato;

import java.math.BigDecimal;

public class Empleado extends Persona {

    private RolEmpleado rol;
    private BigDecimal salario;

    public Empleado(int id, String nombre, String documento, RolEmpleado rol, String correo, BigDecimal salario) {
        super(id, nombre, documento, correo);
        this.rol = rol;
        this.salario = salario;
    }

    @Override
    public String getTipo() {
        return "Empleado";
    }

    @Override
    public String getDetalle() {
        return String.format("rol %s, salario %s, correo %s", rol, Formato.dinero(salario), getCorreo());
    }

    public RolEmpleado getRol() {
        return rol;
    }

    public void setRol(RolEmpleado rol) {
        this.rol = rol;
    }

    public BigDecimal getSalario() {
        return salario;
    }

    public void setSalario(BigDecimal salario) {
        this.salario = salario;
    }
}
