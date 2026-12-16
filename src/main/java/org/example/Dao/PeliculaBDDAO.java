package org.example.Dao;

import org.example.Model_clases.Pelicula3D;
import org.example.Model_clases.PeliculaHD;
import org.example.Model_clases.Peliculas;
import org.example.Util.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;


public class PeliculaBDDAO implements PeliculaDAO {

    @Override
    public List<Peliculas> obtenerTodos() throws PersistenciaException {
        List<Peliculas> lista = new ArrayList<>();
        // el LEFT JOIN une la tabla padre 'pelicula' con las tablas hijas pelicula_hd y pelicula_3d
        String sql = "SELECT p.id, p.id_tipo, p.titulo, p.genero, p.duracion, p.precio_base, "
                + "hd.resolucion, d3.incluye_lentes "
                + "FROM pelicula p "
                + "LEFT JOIN pelicula_hd hd ON p.id = hd.id_pelicula "
                + "LEFT JOIN pelicula_3d d3 ON p.id = d3.id_pelicula "
                + "ORDER BY p.id";

        // el try-with-resources cierra automáticamente la conexión y el PreparedStatement al terminar
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id");
                int idTipo = rs.getInt("id_tipo");
                String titulo = rs.getString("titulo");
                String genero = rs.getString("genero");
                int duracion = rs.getInt("duracion");
                int precioBase = rs.getInt("precio_base");

                // instancia la subclase real según id_tipo 1 = hd 2 = 3d
                if (idTipo == 1) {
                    lista.add(new PeliculaHD(id, titulo, genero, duracion, precioBase, rs.getString("resolucion")));
                } else if (idTipo == 2) {
                    lista.add(new Pelicula3D(id, titulo, genero, duracion, precioBase, rs.getBoolean("incluye_lentes")));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al obtener películas desde MySQL", e);
        }
        return lista;
    }

    @Override
    public void insertar(Peliculas pelicula) throws PersistenciaException {
        String sqlPadre = "INSERT INTO pelicula (id_tipo, titulo, genero, duracion, precio_base) VALUES (?, ?, ?, ?, ?)";
        Connection con = null;

        try {
            con = ConexionBD.getConnection();
            // inicia transacción si falla la tabla hija, se revierte también la tabla padre
            con.setAutoCommit(false);

            int idTipo = (pelicula instanceof PeliculaHD) ? 1 : 2;
            int idGenerado = 0;

            //inserta en tabla padre y recupera el ID autoincremental generado por MySQL
            try (PreparedStatement psPadre = con.prepareStatement(sqlPadre, Statement.RETURN_GENERATED_KEYS)) {
                psPadre.setInt(1, idTipo);
                psPadre.setString(2, pelicula.getTitulo());
                psPadre.setString(3, pelicula.getGenero());
                psPadre.setInt(4, pelicula.getDuracion());
                psPadre.setInt(5, pelicula.getPrecioBase());
                psPadre.executeUpdate();

                try (ResultSet keys = psPadre.getGeneratedKeys()) {
                    if (keys.next()) {
                        idGenerado = keys.getInt(1);
                        pelicula.setId(idGenerado);
                    }
                }
            }

            //inserta el dato específico en la tabla hija correspondiente pelicula_hd o pelicula_3d
            insertarDetalleHija(con, pelicula, idGenerado);

            // Confirma ambos cambios de forma permanente en MySQL
            con.commit();
        } catch (SQLException e) {
            if (con != null) {
                try { con.rollback(); } catch (SQLException ignored) {}
            }
            throw new PersistenciaException("Error al insertar película en MySQL", e);
        } finally {
            if (con != null) {
                try { con.setAutoCommit(true); con.close(); } catch (SQLException ignored) {}
            }
        }
    }

    @Override
    public void actualizar(Peliculas pelicula) throws PersistenciaException {
        String sqlPadre = "UPDATE pelicula SET id_tipo = ?, titulo = ?, genero = ?, duracion = ?, precio_base = ? WHERE id = ?";
        Connection con = null;

        try {
            con = ConexionBD.getConnection();
            con.setAutoCommit(false);

            int idTipo = (pelicula instanceof PeliculaHD) ? 1 : 2;

            // Actualiza los datos comunes en la tabla padre
            try (PreparedStatement psPadre = con.prepareStatement(sqlPadre)) {
                psPadre.setInt(1, idTipo);
                psPadre.setString(2, pelicula.getTitulo());
                psPadre.setString(3, pelicula.getGenero());
                psPadre.setInt(4, pelicula.getDuracion());
                psPadre.setInt(5, pelicula.getPrecioBase());
                psPadre.setInt(6, pelicula.getId());
                psPadre.executeUpdate();
            }

            //Borra el detalle anterior en ambas tablas hijas (por si cambió de HD a 3D) e inserta el nuevo
            try (PreparedStatement delHD = con.prepareStatement("DELETE FROM pelicula_hd WHERE id_pelicula = ?");
                 PreparedStatement del3D = con.prepareStatement("DELETE FROM pelicula_3d WHERE id_pelicula = ?")) {
                delHD.setInt(1, pelicula.getId());
                delHD.executeUpdate();
                del3D.setInt(1, pelicula.getId());
                del3D.executeUpdate();
            }
            insertarDetalleHija(con, pelicula, pelicula.getId());

            con.commit();
        } catch (SQLException e) {
            if (con != null) {
                try { con.rollback(); } catch (SQLException ignored) {}
            }
            throw new PersistenciaException("Error al actualizar película en MySQL", e);
        } finally {
            if (con != null) {
                try { con.setAutoCommit(true); con.close(); } catch (SQLException ignored) {}
            }
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        //con el ON DELETE CASCADE en el SQL, al borrar en pelicula se borra automáticamente en la tabla hija
        String sql = "DELETE FROM pelicula WHERE id = ?";
        try (Connection con = ConexionBD.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, id);
            if (ps.executeUpdate() == 0) {
                throw new PersistenciaException("No se encontró ninguna película con ID " + id);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Error al eliminar película en MySQL", e);
        }
    }

    // Método auxiliar privado para insertar en pelicula_hd o pelicula_3d según el tipo de objeto
    private void insertarDetalleHija(Connection con, Peliculas p, int idPelicula) throws SQLException {
        if (p instanceof PeliculaHD) {
            String sqlHD = "INSERT INTO pelicula_hd (id_pelicula, resolucion) VALUES (?, ?)";
            try (PreparedStatement ps = con.prepareStatement(sqlHD)) {
                ps.setInt(1, idPelicula);
                ps.setString(2, ((PeliculaHD) p).getResolucion());
                ps.executeUpdate();
            }
        } else if (p instanceof Pelicula3D) {
            String sql3D = "INSERT INTO pelicula_3d (id_pelicula, incluye_lentes) VALUES (?, ?)";
            try (PreparedStatement ps = con.prepareStatement(sql3D)) {
                ps.setInt(1, idPelicula);
                ps.setBoolean(2, ((Pelicula3D) p).isIncluyeLentes());
                ps.executeUpdate();
            }
        }
    }
}