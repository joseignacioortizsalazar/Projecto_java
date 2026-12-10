package com.crediya.service;

import com.crediya.exception.EntidadNoEncontradaException;
import com.crediya.exception.ValidacionException;
import com.crediya.model.Cliente;
import com.crediya.repository.Repositorio;
import com.crediya.util.Validador;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class ClienteService {

    private final Repositorio<Cliente> repositorio;

    public ClienteService(Repositorio<Cliente> repositorio) {
        this.repositorio = repositorio;
    }

    public Cliente registrar(String nombre, String documento, String correo, String telefono) {
        String doc = Validador.documento(documento);
        if (buscarPorDocumento(doc).isPresent()) {
            throw new ValidacionException("Ya existe un cliente con documento " + doc + ".");
        }
        Cliente c = new Cliente(0, Validador.texto(nombre, "nombre", 80), doc,
                Validador.correo(correo), Validador.telefono(telefono));
        return repositorio.guardar(c);
    }

    public List<Cliente> listar() {
        return repositorio.listar().stream()
                .sorted(Comparator.comparing(Cliente::getNombre, String.CASE_INSENSITIVE_ORDER))
                .toList();
    }

    public Cliente buscar(int id) {
        return repositorio.buscarPorId(id).orElseThrow(() -> new EntidadNoEncontradaException("Cliente", id));
    }

    public Optional<Cliente> buscarPorDocumento(String documento) {
        return repositorio.listar().stream()
                .filter(c -> c.getDocumento().equals(documento.trim()))
                .findFirst();
    }

    public List<Cliente> buscarPorNombre(String texto) {
        String t = texto.trim().toLowerCase();
        return listar().stream().filter(c -> c.getNombre().toLowerCase().contains(t)).toList();
    }
}
