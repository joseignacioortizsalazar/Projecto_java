package com.crediya.service;

import com.crediya.exception.EntidadNoEncontradaException;
import com.crediya.exception.ValidacionException;
import com.crediya.model.Empleado;
import com.crediya.model.RolEmpleado;
import com.crediya.repository.Repositorio;
import com.crediya.util.Validador;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class EmpleadoService {

    private final Repositorio<Empleado> repositorio;

    public EmpleadoService(Repositorio<Empleado> repositorio) {
        this.repositorio = repositorio;
    }

    public Empleado registrar(String nombre, String documento, RolEmpleado rol, String correo, BigDecimal salario) {
        String doc = Validador.documento(documento);
        if (buscarPorDocumento(doc).isPresent()) {
            throw new ValidacionException("Ya existe un empleado con documento " + doc + ".");
        }
        if (rol == null) {
            throw new ValidacionException("El rol es obligatorio.");
        }
        Empleado e = new Empleado(0, Validador.texto(nombre, "nombre", 80), doc, rol,
                Validador.correo(correo), Validador.positivo(salario, "salario"));
        return repositorio.guardar(e);
    }

    public List<Empleado> listar() {
        return repositorio.listar().stream()
                .sorted(Comparator.comparingInt(Empleado::getId))
                .toList();
    }

    public Empleado buscar(int id) {
        return repositorio.buscarPorId(id).orElseThrow(() -> new EntidadNoEncontradaException("Empleado", id));
    }

    public Optional<Empleado> buscarPorDocumento(String documento) {
        return repositorio.listar().stream()
                .filter(e -> e.getDocumento().equals(documento.trim()))
                .findFirst();
    }

    public List<Empleado> listarPorRol(RolEmpleado rol) {
        return listar().stream().filter(e -> e.getRol() == rol).toList();
    }
}
