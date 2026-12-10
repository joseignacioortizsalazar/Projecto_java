package com.crediya.model;

public class Cliente extends Persona {

    private String telefono;

    public Cliente(int id, String nombre, String documento, String correo, String telefono) {
        super(id, nombre, documento, correo);
        this.telefono = telefono;
    }

    @Override
    public String getTipo() {
        return "Cliente";
    }

    @Override
    public String getDetalle() {
        return String.format("correo %s, teléfono %s", getCorreo(), telefono);
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }
}
