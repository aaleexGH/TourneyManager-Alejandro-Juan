/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package es.izquierdofp.tourneymanager.datos;

import es.izquierdofp.tourneymanager.modelo.Jugador;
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
public class JugadorDAO {

    private Jugador mapear(ResultSet rs) throws SQLException {
        return new Jugador(
                rs.getInt("id"),
                rs.getInt("equipo_id"),
                rs.getInt("rol_id"),
                rs.getString("nick"),
                rs.getString("nombre"),
                rs.getInt("edad")
        );
    }

    public List<Jugador> listar() {
        List<Jugador> lista = new ArrayList<>();
        String sql = "SELECT id, equipo_id, rol_id, nick, nombre, edad FROM jugador ORDER BY equipo_id ASC, nick ASC";
        try (Connection conn = DatabaseManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error al listar jugadores: " + e.getMessage());
        }
        return lista;
    }

    public List<Jugador> buscar(String texto) {
        List<Jugador> lista = new ArrayList<>();
        String filtro;
        if (texto == null) {
            filtro = "%%";
        } else {
            filtro = "%" + texto.trim().toLowerCase() + "%";
        }
        String sql = "SELECT id, equipo_id, rol_id, nick, nombre, edad FROM jugador "
                + "WHERE LOWER(nick) LIKE ? OR LOWER(nombre) LIKE ? "
                + "ORDER BY equipo_id ASC, nick ASC";
        try (Connection conn = DatabaseManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, filtro);
            ps.setString(2, filtro);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al buscar jugadores: " + e.getMessage());
        }
        return lista;
    }

    public List<Jugador> listarPorEquipo(int equipoId) {
        List<Jugador> lista = new ArrayList<>();
        String sql = "SELECT id, equipo_id, rol_id, nick, nombre, edad FROM jugador "
                + "WHERE equipo_id = ? ORDER BY nick ASC";
        try (Connection conn = DatabaseManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, equipoId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al listar jugadores por equipo: " + e.getMessage());
        }
        return lista;
    }

    public Jugador obtener(int id) {
        String sql = "SELECT id, equipo_id, rol_id, nick, nombre, edad FROM jugador WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al obtener jugador: " + e.getMessage());
        }
        return null;
    }

    private int contarJugadoresEnEquipo(int equipoId) {
        String sql = "SELECT COUNT(*) FROM jugador WHERE equipo_id = ?";
        try (Connection conn = DatabaseManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, equipoId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error al contar jugadores del equipo: " + e.getMessage());
        }
        return 0;
    }

    public int insertar(Jugador jugador) {
        if (jugador == null || jugador.getNick() == null || jugador.getNick().trim().isEmpty()
                || jugador.getNombre() == null || jugador.getNombre().trim().isEmpty()
                || jugador.getEdad() < 14 || jugador.getEdad() > 60) {
            return -1;
        }
        if (contarJugadoresEnEquipo(jugador.getEquipoId()) >= 7) {
            return -1;
        }
        String sql = "INSERT INTO jugador (equipo_id, rol_id, nick, nombre, edad) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, jugador.getEquipoId());
            ps.setInt(2, jugador.getRolId());
            ps.setString(3, jugador.getNick().trim());
            ps.setString(4, jugador.getNombre().trim());
            ps.setInt(5, jugador.getEdad());
            int filas = ps.executeUpdate();
            if (filas > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        int nuevoId = keys.getInt(1);
                        jugador.setId(nuevoId);
                        return nuevoId;
                    }
                }
            }
        } catch (SQLException e) {
            return -1;
        }
        return -1;
    }

    public boolean actualizar(Jugador jugador) {
        if (jugador == null || jugador.getNick() == null || jugador.getNick().trim().isEmpty()
                || jugador.getNombre() == null || jugador.getNombre().trim().isEmpty()
                || jugador.getEdad() < 14 || jugador.getEdad() > 60) {
            return false;
        }
        Jugador anterior = obtener(jugador.getId());
        if (anterior == null) {
            return false;
        }
        if (anterior.getEquipoId() != jugador.getEquipoId()
                && contarJugadoresEnEquipo(jugador.getEquipoId()) >= 7) {
            return false;
        }
        String sql = "UPDATE jugador SET equipo_id = ?, rol_id = ?, nick = ?, nombre = ?, edad = ? WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, jugador.getEquipoId());
            ps.setInt(2, jugador.getRolId());
            ps.setString(3, jugador.getNick().trim());
            ps.setString(4, jugador.getNombre().trim());
            ps.setInt(5, jugador.getEdad());
            ps.setInt(6, jugador.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean eliminar(int id) {
        String sql = "DELETE FROM jugador WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public int contar() {
        String sql = "SELECT COUNT(*) FROM jugador";
        try (Connection conn = DatabaseManager.getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("Error al contar jugadores: " + e.getMessage());
        }
        return 0;
    }
}
