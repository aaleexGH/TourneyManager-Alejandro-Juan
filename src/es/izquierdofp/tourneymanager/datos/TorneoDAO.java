/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package es.izquierdofp.tourneymanager.datos;

import es.izquierdofp.tourneymanager.modelo.Torneo;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
/**
 *
 * @author Alejandro y Juan
 */


public class TorneoDAO {

    private Torneo mapear(ResultSet rs) throws SQLException {
        return new Torneo(
                rs.getInt("id"),
                rs.getString("nombre"),
                rs.getInt("juego_id"),
                rs.getString("fecha"),
                rs.getDouble("premio"),
                rs.getInt("online") == 1
        );
    }

    public List<Torneo> listar() {
        List<Torneo> lista = new ArrayList<>();
        String sql = "SELECT id, nombre, juego_id, fecha, premio, online FROM torneo ORDER BY fecha ASC";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al listar torneos: " + e.getMessage());
        }
        return lista;
    }

    public List<Torneo> buscar(String texto) {
        List<Torneo> lista = new ArrayList<>();
        String filtro;
        if (texto == null) {
            filtro = "%%";
        } else {
            filtro = "%" + texto.trim().toLowerCase() + "%";
        }
        String sql = "SELECT id, nombre, juego_id, fecha, premio, online FROM torneo "
                   + "WHERE LOWER(nombre) LIKE ? ORDER BY fecha ASC";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, filtro);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar torneos: " + e.getMessage());
        }
        return lista;
    }

    public Torneo obtener(int id) {
        String sql = "SELECT id, nombre, juego_id, fecha, premio, online FROM torneo WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener torneo: " + e.getMessage());
        }
        return null;
    }

    public int insertar(Torneo torneo) {
        if (torneo == null || torneo.getNombre() == null || torneo.getNombre().trim().isEmpty()
                || torneo.getFecha() == null || torneo.getFecha().trim().isEmpty()
                || torneo.getPremio() < 0) {
            return -1;
        }
        String sql = "INSERT INTO torneo (nombre, juego_id, fecha, premio, online) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, torneo.getNombre().trim());
            ps.setInt(2, torneo.getJuegoId());
            ps.setString(3, torneo.getFecha().trim());
            ps.setDouble(4, torneo.getPremio());
            ps.setInt(5, torneo.isOnline() ? 1 : 0);
            int filas = ps.executeUpdate();
            if (filas > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        int nuevoId = keys.getInt(1);
                        torneo.setId(nuevoId);
                        return nuevoId;
                    }
                }
            }
        } catch (SQLException e) {
            return -1;
        }
        return -1;
    }

    public boolean actualizar(Torneo torneo) {
        if (torneo == null || torneo.getNombre() == null || torneo.getNombre().trim().isEmpty()
                || torneo.getFecha() == null || torneo.getFecha().trim().isEmpty()
                || torneo.getPremio() < 0) {
            return false;
        }
        String sql = "UPDATE torneo SET nombre = ?, juego_id = ?, fecha = ?, premio = ?, online = ? WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, torneo.getNombre().trim());
            ps.setInt(2, torneo.getJuegoId());
            ps.setString(3, torneo.getFecha().trim());
            ps.setDouble(4, torneo.getPremio());
            ps.setInt(5, torneo.isOnline() ? 1 : 0);
            ps.setInt(6, torneo.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean eliminar(int id) {
        String sql = "DELETE FROM torneo WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public int contar() {
        String sql = "SELECT COUNT(*) FROM torneo";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error al contar torneos: " + e.getMessage());
        }
        return 0;
    }
}
