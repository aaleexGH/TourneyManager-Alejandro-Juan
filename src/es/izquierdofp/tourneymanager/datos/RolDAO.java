/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package es.izquierdofp.tourneymanager.datos;

import es.izquierdofp.tourneymanager.modelo.Rol;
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
public class RolDAO {
    
    public List<Rol> listar() {
        List<Rol> lista = new ArrayList<>();
        String sql = "SELECT id, nombre FROM rol ORDER BY id ASC";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Rol(rs.getInt("id"), rs.getString("nombre")));
            }
        } catch (SQLException e) {
            System.err.println("Error al listar roles: " + e.getMessage());
        }
        return lista;
    }
    
    public List<Rol> buscar(String texto) {
        List<Rol> lista = new ArrayList<>();
        String filtro;
        if (texto == null) {
            filtro = "%%";
        } else {
            filtro = "%" + texto.trim().toLowerCase() + "%";
        }
        String sql = "SELECT id, nombre FROM rol WHERE LOWER(nombre) LIKE ? ORDER BY id ASC";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, filtro);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Rol(rs.getInt("id"), rs.getString("nombre")));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar roles: " + e.getMessage());
        }
        return lista;
    }
    
    public Rol obtener(int id) {
        String sql = "SELECT id, nombre FROM rol WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Rol(rs.getInt("id"), rs.getString("nombre"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener rol: " + e.getMessage());
        }
        return null;
    }
    
    public int insertar(Rol juego) {
        if (juego == null || juego.getNombre() == null || juego.getNombre().trim().isEmpty()) {
            return -1;
        }
        String sql = "INSERT INTO rol nombre VALUES ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, juego.getNombre().trim());
            int filas = ps.executeUpdate();
            if (filas > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        int nuevoId = keys.getInt(1);
                        juego.setId(nuevoId);
                        return nuevoId;
                    }
                }
            }
        } catch (SQLException e) {
            return -1;
        }
        return -1;
    }
    
    public boolean actualizar(Rol juego) {
        if (juego == null || juego.getNombre() == null || juego.getNombre().trim().isEmpty()) {
            return false;
        }
        String sql = "UPDATE rol SET nombre = ? WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, juego.getNombre().trim());
            ps.setInt(2, juego.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }
    
    public boolean eliminar(int id) {
        String sql = "DELETE FROM rol WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }
    
    public int contar() {
        String sql = "SELECT COUNT(*) FROM rol";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error al contar roles: " + e.getMessage());
        }
        return 0;
    }
    
}
