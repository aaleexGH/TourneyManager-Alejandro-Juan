/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package es.izquierdofp.tourneymanager.datos;

import es.izquierdofp.tourneymanager.modelo.Equipo;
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
public class EquipoDAO {

    private Equipo mapear(ResultSet rs) throws SQLException {
        return new Equipo(
                rs.getInt("id"),
                rs.getString("nombre"),
                rs.getString("ciudad"),
                rs.getInt("fundacion"),
                rs.getString("logo")
        );
    }

    public List<Equipo> listar() {
        List<Equipo> lista = new ArrayList<>();
        String sql = "SELECT id, nombre, ciudad, fundacion, logo FROM equipo ORDER BY nombre ASC";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al listar los equipos: " + e.getMessage());
        }
        return lista;
    }

    public List<Equipo> buscar(String texto) {
        List<Equipo> lista = new ArrayList<>();
        String filtro = "%" + (texto == null ? "" : texto.trim().toLowerCase()) + "%";
        String sql = "SELECT id, nombre, ciudad, fundacion, logo FROM equipo "
                   + "WHERE LOWER(nombre) LIKE ? OR LOWER(ciudad) LIKE ? "
                   + "ORDER BY nombre ASC";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, filtro);
            ps.setString(2, filtro);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar los equipos: " + e.getMessage());
        }
        return lista;
    }

    public Equipo obtener(int id) {
        String sql = "SELECT id, nombre, ciudad, fundacion, logo FROM equipo WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener el equipo: " + e.getMessage());
        }
        return null;
    }

    public int insertar(Equipo equipaso) {
        if (equipaso == null || equipaso.getNombre() == null || equipaso.getNombre().trim().isEmpty()
                || equipaso.getCiudad() == null || equipaso.getCiudad().trim().isEmpty()
                || equipaso.getFundacion() < 1990 || equipaso.getFundacion() > 2100) {
            return -1;
        }
        String sql = "INSERT INTO equipo (nombre, ciudad, fundacion, logo) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, equipaso.getNombre().trim());
            ps.setString(2, equipaso.getCiudad().trim());
            ps.setInt(3, equipaso.getFundacion());
            ps.setString(4, equipaso.getLogo());
            int filas = ps.executeUpdate();
            if (filas > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        int nuevoId = keys.getInt(1);
                        equipaso.setId(nuevoId);
                        return nuevoId;
                    }
                }
            }
        } catch (SQLException e) {
            return -1;
        }
        return -1;
    }

    public boolean actualizar(Equipo equipaso) {
        if (equipaso == null || equipaso.getNombre() == null || equipaso.getNombre().trim().isEmpty()
                || equipaso.getCiudad() == null || equipaso.getCiudad().trim().isEmpty()
                || equipaso.getFundacion() < 1990 || equipaso.getFundacion() > 2100) {
            return false;
        }
        String sql = "UPDATE equipo SET nombre = ?, ciudad = ?, fundacion = ?, logo = ? WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, equipaso.getNombre().trim());
            ps.setString(2, equipaso.getCiudad().trim());
            ps.setInt(3, equipaso.getFundacion());
            ps.setString(4, equipaso.getLogo());
            ps.setInt(5, equipaso.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean eliminar(int id) {
        String sql = "DELETE FROM equipo WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public int contar() {
        String sql = "SELECT COUNT(*) FROM equipo";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error al contar los equipos: " + e.getMessage());
        }
        return 0;
    }
}
