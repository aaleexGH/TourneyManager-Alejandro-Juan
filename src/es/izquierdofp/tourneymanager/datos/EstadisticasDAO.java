/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package es.izquierdofp.tourneymanager.datos;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 *
 * @author Alejandro y Juan
 */
public class EstadisticasDAO {

    public int equiposInscritos(int torneoId) {
        String sql = "SELECT COUNT(*) FROM inscripcion WHERE torneo_id = ?";
        try (Connection conn = DatabaseManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, torneoId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error en lo equiposInscritos: " + e.getMessage());
        }
        return 0;
    }

    public double premioTotal() {
        String sql = "SELECT SUM(premio) FROM torneo";
        try (Connection conn = DatabaseManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) {
            System.err.println("Error en el premioTotal: " + e.getMessage());
        }
        return 0.0;
    }

    public Map<String, Integer> ranking() {
        Map<String, Integer> mapa = new LinkedHashMap<>();
        String sql = """
            SELECT e.nombre,
                   SUM(CASE
                       WHEN i.posicion = 1 THEN 10
                       WHEN i.posicion = 2 THEN 6
                       WHEN i.posicion = 3 THEN 4
                       WHEN i.posicion >= 4 THEN 1
                       ELSE 0
                   END) AS puntos
            FROM equipo e
            LEFT JOIN inscripcion i ON e.id = i.equipo_id
            GROUP BY e.id, e.nombre
            ORDER BY puntos DESC, e.nombre ASC
        """;
        try (Connection conn = DatabaseManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                mapa.put(rs.getString("nombre"), rs.getInt("puntos"));
            }
        } catch (SQLException e) {
            System.err.println("Error en el ranking: " + e.getMessage());
        }
        return mapa;
    }
}
