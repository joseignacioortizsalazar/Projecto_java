package com.crediya.model;

/** Toda entidad persistible tiene un identificador numérico. */
public interface Identificable {
    int getId();

    void setId(int id);
}
