/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package es.izquierdofp.tourneymanager.datos;

import es.izquierdofp.tourneymanager.modelo.Inscripcion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Alejandro y Juan
 */
public class InscripcionDAO {

    private Inscripcion mapear(ResultSet rs) throws SQLException {
        int posVal = rs.getInt("posicion");
        Integer posicion = rs.wasNull() ? null : posVal;
        return new Inscripcion(
                rs.getInt("id"),
                rs.getInt("equipo_id"),
                rs.getInt("torneo_id"),
                posicion
        );
    }

    public List<Inscripcion> listar() {
        List<Inscripcion> lista = new ArrayList<>();
        String sql = "SELECT id, equipo_id, torneo_id, posicion FROM inscripcion "
                   + "ORDER BY torneo_id ASC, CASE WHEN posicion IS NULL THEN 1 ELSE 0 END, posicion ASC";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al listar las inscripciones: " + e.getMessage());
        }
        return lista;
    }

    public List<Inscripcion> buscar(String busqueda) {
        return listar();
    }

    public List<Inscripcion> listarPorEquipo(int equipoId) {
        List<Inscripcion> lista = new ArrayList<>();
        String sql = "SELECT id, equipo_id, torneo_id, posicion FROM inscripcion "
                   + "WHERE equipo_id = ? "
                   + "ORDER BY torneo_id ASC, CASE WHEN posicion IS NULL THEN 1 ELSE 0 END, posicion ASC";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, equipoId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al listar las inscripciones por equipo: " + e.getMessage());
        }
        return lista;
    }

    public List<Inscripcion> listarPorTorneo(int torneoId) {
        List<Inscripcion> lista = new ArrayList<>();
        String sql = "SELECT id, equipo_id, torneo_id, posicion FROM inscripcion "
                   + "WHERE torneo_id = ? "
                   + "ORDER BY CASE WHEN posicion IS NULL THEN 1 ELSE 0 END, posicion ASC, id ASC";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, torneoId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al listar las inscripciones por torneo: " + e.getMessage());
        }
        return lista;
    }

    public Inscripcion obtener(int id) {
        String sql = "SELECT id, equipo_id, torneo_id, posicion FROM inscripcion WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener la inscripcion: " + e.getMessage());
        }
        return null;
    }

    private int contarEquiposEnTorneo(Connection conn, int torneoId, int excluirId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM inscripcion WHERE torneo_id = ? AND id != ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, torneoId);
            ps.setInt(2, excluirId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    private boolean existePosicionEnTorneo(Connection conn, int torneoId, int posicion, int excluirId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM inscripcion WHERE torneo_id = ? AND posicion = ? AND id != ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, torneoId);
            ps.setInt(2, posicion);
            ps.setInt(3, excluirId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public int insertar(Inscripcion inscripcion) {
        if (inscripcion == null) return -1;
        if (inscripcion.getPosicion() != null && inscripcion.getPosicion() < 1) return -1;

        try (Connection conn = DatabaseManager.getConnection()) {
            
            if (contarEquiposEnTorneo(conn, inscripcion.getTorneoId(), -1) >= 16) {
                return -1;
            }
            
            if (inscripcion.getPosicion() != null && existePosicionEnTorneo(conn, inscripcion.getTorneoId(), inscripcion.getPosicion(), -1)) {
                return -1;
            }

            String sql = "INSERT INTO inscripcion (equipo_id, torneo_id, posicion) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, inscripcion.getEquipoId());
                ps.setInt(2, inscripcion.getTorneoId());
                if (inscripcion.getPosicion() == null) {
                    ps.setNull(3, Types.INTEGER);
                } else {
                    ps.setInt(3, inscripcion.getPosicion());
                }
                int filas = ps.executeUpdate();
                if (filas > 0) {
                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            int nuevoId = keys.getInt(1);
                            inscripcion.setId(nuevoId);
                            return nuevoId;
                        }
                    }
                }
            }
        } catch (SQLException e) {
            return -1;
        }
        return -1;
    }

    public boolean actualizar(Inscripcion inscripcion) {
        if (inscripcion == null) return false;
        if (inscripcion.getPosicion() != null && inscripcion.getPosicion() < 1) return false;

        try (Connection conn = DatabaseManager.getConnection()) {
            
            if (contarEquiposEnTorneo(conn, inscripcion.getTorneoId(), inscripcion.getId()) >= 16) {
                return false;
            }
            
            if (inscripcion.getPosicion() != null && existePosicionEnTorneo(conn, inscripcion.getTorneoId(), inscripcion.getPosicion(), inscripcion.getId())) {
                return false;
            }

            String sql = "UPDATE inscripcion SET equipo_id = ?, torneo_id = ?, posicion = ? WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, inscripcion.getEquipoId());
                ps.setInt(2, inscripcion.getTorneoId());
                if (inscripcion.getPosicion() == null) {
                    ps.setNull(3, Types.INTEGER);
                } else {
                    ps.setInt(3, inscripcion.getPosicion());
                }
                ps.setInt(4, inscripcion.getId());
                return ps.executeUpdate() > 0;
            }
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean eliminar(int id) {
        String sql = "DELETE FROM inscripcion WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public int contar() {
        String sql = "SELECT COUNT(*) FROM inscripcion";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error al contar las inscripciones: " + e.getMessage());
        }
        return 0;
    }
}
