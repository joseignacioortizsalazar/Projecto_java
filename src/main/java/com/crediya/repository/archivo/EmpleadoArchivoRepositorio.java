package com.crediya.repository.archivo;

import com.crediya.model.Empleado;
import com.crediya.model.RolEmpleado;

import java.math.BigDecimal;
import java.nio.file.Path;

public class EmpleadoArchivoRepositorio extends ArchivoRepositorio<Empleado> {

    public EmpleadoArchivoRepositorio(Path directorio) {
        super(directorio, "empleados.txt");
    }

    @Override
    protected String encabezado() {
        return "id;nombre;documento;rol;correo;salario";
    }

    @Override
    protected String aLinea(Empleado e) {
        return String.join(SEP, String.valueOf(e.getId()), e.getNombre(), e.getDocumento(),
                e.getRol().name(), e.getCorreo(), e.getSalario().toPlainString());
    }

    @Override
    protected Empleado desdeCampos(String[] c) {
        return new Empleado(Integer.parseInt(c[0]), c[1], c[2], RolEmpleado.desdeTexto(c[3]), c[4], new BigDecimal(c[5]));
    }
}
