/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package es.izquierdofp.tourneymanager.datos;

import es.izquierdofp.tourneymanager.modelo.Juego;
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
public class JuegoDAO {
    
    public List<Juego> listar(){
        List<Juego> lista = new ArrayList<>();
        String sql = "SELECT id, nombre FROM juego ORDER BY id ASC";
        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()){
            while (rs.next()){
                lista.add(new Juego(rs.getInt("id"),rs.getString("nombre")));
            }
        } catch (SQLException e) {
            System.err.println("Error al listar los juegos: " + e.getMessage());
        }
        return lista;
    }
    
    public List<Juego> buscar(String texto){
        List<Juego> lista = new ArrayList<>();
        String filtro = "%" + (texto == null ? "" : texto.trim().toLowerCase()) + "%";
        String sql = "SELECT id, nombre FROM juego WHERE LOWER(nombre) LIKE ? ORDER BY id ASC";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setString(1, filtro);
            try(ResultSet rs = ps.executeQuery()){
                while(rs.next()){
                    lista.add(new Juego(rs.getInt("id"), rs.getString("nombre")));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar los juegos: " + e.getMessage());
        }
        return lista;
    }
    
    public Juego obtener(int id){
        String sql = "SELECT id, nombre FROM juego WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setInt(1, id);
            try(ResultSet rs = ps.executeQuery()){
                while(rs.next()){
                    return new Juego(rs.getInt("id"), rs.getString("nombre"));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener el juego: " + e.getMessage());
        }
        return null;
    }
    
    public int insertar(Juego juego){
        if(juego == null || juego.getNombre() == null || juego.getNombre().trim().isEmpty()){
            return -1;
        }
        String sql = "INSERT INTO juego (nombre) VALUES (?)";
        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)){
            ps.setString(1, juego.getNombre().trim());
            int filas = ps.executeUpdate();
            if (filas > 0){
                try (ResultSet rs = ps.getGeneratedKeys()){
                    if (rs.next()){
                        int nuevoId = rs.getInt(1);
                        juego.setId(nuevoId);
                        return nuevoId;
                    }
                }
            }
        }catch(SQLException e){
            return -1;
        }
        return -1;
    }
    
    public boolean actualizar(Juego juego){
        if(juego == null || juego.getNombre() == null || juego.getNombre().trim().isEmpty()){
            return false;
        }
        String sql = "UPDATE juego SET nombre = ? WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setString(1, juego.getNombre().trim());
            ps.setInt(2, juego.getId());
            return ps.executeUpdate() > 0;
        }catch(SQLException e){
            return false;
        }
        
    }
    
    public boolean eliminar(int id){
        String sql = "DELETE FROM juego WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)){
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }
    
    public int contar(){
        String sql = "SELECT COUNT(*) FROM juego";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()){
            if(rs.next()){
                return rs.getInt(1);
            }
        }catch(SQLException e){
            System.err.println("Error al contar juegos: " + e.getMessage());
        }
        return 0;
    }
}
