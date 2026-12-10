package com.crediya.repository.archivo;

import com.crediya.model.Cliente;

import java.nio.file.Path;

public class ClienteArchivoRepositorio extends ArchivoRepositorio<Cliente> {

    public ClienteArchivoRepositorio(Path directorio) {
        super(directorio, "clientes.txt");
    }

    @Override
    protected String encabezado() {
        return "id;nombre;documento;correo;telefono";
    }

    @Override
    protected String aLinea(Cliente c) {
        return String.join(SEP, String.valueOf(c.getId()), c.getNombre(), c.getDocumento(), c.getCorreo(), c.getTelefono());
    }

    @Override
    protected Cliente desdeCampos(String[] c) {
        return new Cliente(Integer.parseInt(c[0]), c[1], c[2], c[3], c[4]);
    }
}
