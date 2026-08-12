package edu.udb.ucacfc.espacio;

import java.util.List;

public interface EspacioService {
    Espacio crear(Espacio espacio);
    Espacio buscarPorId(Long id);
    List<Espacio> listar();
    List<Espacio> listarDisponibles();
    Espacio actualizar(Long id, Espacio datos);
    void eliminar(Long id);
}
