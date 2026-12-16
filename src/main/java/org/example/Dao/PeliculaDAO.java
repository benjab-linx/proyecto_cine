package org.example.Dao;


import org.example.Model_clases.Peliculas;

import java.sql.SQLException;
import java.util.List;

public interface PeliculaDAO {
    //devolvemos una lista
    List<Peliculas> obtenerTodos() throws PersistenciaException;
    void insertar(Peliculas pelicula) throws PersistenciaException;
    void actualizar(Peliculas pelicula) throws PersistenciaException;
    void eliminar(int id) throws PersistenciaException;


}
