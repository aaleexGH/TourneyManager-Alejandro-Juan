/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package es.izquierdofp.tourneymanager.datos;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;

/**
 *
 * @author Alejandro y Juan
 */
public class DatabaseManager {

    private static String rutaBD = System.getProperty("user.home")
            + File.separator + ".tourneymanager"
            + File.separator + "tourneymanager.db";

    public static void setRutaBD(String ruta) {
        rutaBD = ruta;
    }

    public static String getRutaBD() {
        return rutaBD;
    }

    public static Connection getConnection() throws SQLException {
        File archivo = new File(rutaBD);
        File carpetaPadre = archivo.getParentFile();
        if (carpetaPadre != null && !carpetaPadre.exists()) {
            carpetaPadre.mkdirs();
        }
        Connection conn = DriverManager.getConnection("jdbc:sqlite:" + rutaBD);
        try (Statement st = conn.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON;");
        }
        return conn;
    }

    public static void inicializar() {
        try (Connection conn = getConnection();
             Statement st = conn.createStatement()) {

            st.execute("PRAGMA foreign_keys = ON;");
            
            // TABLAS
            st.execute("""
                CREATE TABLE IF NOT EXISTS juego (
                  id      INTEGER PRIMARY KEY AUTOINCREMENT,
                  nombre  TEXT    NOT NULL UNIQUE
                );
            """);

            st.execute("""
                CREATE TABLE IF NOT EXISTS rol (
                  id      INTEGER PRIMARY KEY AUTOINCREMENT,
                  nombre  TEXT    NOT NULL UNIQUE
                );
            """);

            st.execute("""
                CREATE TABLE IF NOT EXISTS equipo (
                  id         INTEGER PRIMARY KEY AUTOINCREMENT,
                  nombre     TEXT    NOT NULL UNIQUE,
                  ciudad     TEXT    NOT NULL,
                  fundacion  INTEGER NOT NULL CHECK (fundacion BETWEEN 1990 AND 2100),
                  logo       TEXT
                );
            """);

            st.execute("""
                CREATE TABLE IF NOT EXISTS torneo (
                  id        INTEGER PRIMARY KEY AUTOINCREMENT,
                  nombre    TEXT    NOT NULL,
                  juego_id  INTEGER NOT NULL REFERENCES juego(id) ON DELETE RESTRICT,
                  fecha     TEXT    NOT NULL,
                  premio    REAL    NOT NULL CHECK (premio >= 0),
                  online    INTEGER NOT NULL DEFAULT 0 CHECK (online IN (0,1))
                );
            """);

            st.execute("""
                CREATE TABLE IF NOT EXISTS inscripcion (
                  id         INTEGER PRIMARY KEY AUTOINCREMENT,
                  equipo_id  INTEGER NOT NULL REFERENCES equipo(id) ON DELETE CASCADE,
                  torneo_id  INTEGER NOT NULL REFERENCES torneo(id) ON DELETE CASCADE,
                  posicion   INTEGER CHECK (posicion IS NULL OR posicion >= 1),
                  UNIQUE (equipo_id, torneo_id)
                );
            """);

            st.execute("""
                CREATE TABLE IF NOT EXISTS jugador (
                  id         INTEGER PRIMARY KEY AUTOINCREMENT,
                  equipo_id  INTEGER NOT NULL REFERENCES equipo(id) ON DELETE CASCADE,
                  rol_id     INTEGER NOT NULL REFERENCES rol(id) ON DELETE RESTRICT,
                  nick       TEXT    NOT NULL UNIQUE,
                  nombre     TEXT    NOT NULL,
                  edad       INTEGER NOT NULL CHECK (edad BETWEEN 14 AND 60)
                );
            """);

            if (estaVacia(st)) {
                cargarDatosPrueba(st);
            }

        } catch (SQLException e) {
            System.err.println("Error al inicializar la base de datos: " + e.getMessage());
        }
    }

    private static boolean estaVacia(Statement st) throws SQLException {
        try (ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM juego")) {
            if (rs.next()) {
                return rs.getInt(1) == 0;
            }
        }
        return true;
    }

    private static void cargarDatosPrueba(Statement st) throws SQLException {
        // 1. Catálogo juego.
        st.executeUpdate("INSERT INTO juego (nombre) VALUES ('League of Legends'), ('Valorant'), ('Rocket League'), ('EA Sports FC'), ('Fortnite');");

        // 2. Catálogo rol.
        st.executeUpdate("INSERT INTO rol (nombre) VALUES ('Capitán'), ('Titular'), ('Suplente'), ('Entrenador');");

        // 3. Equipos.
        st.executeUpdate("""
            INSERT INTO equipo (nombre, ciudad, fundacion, logo) VALUES
            ('Cierzo Gaming', 'Zaragoza', 2018, NULL),
            ('Iberia Wolves', 'Madrid', 2016, NULL),
            ('Ebro Titans', 'Zaragoza', 2020, NULL),
            ('Barna Phoenix', 'Barcelona', 2017, NULL),
            ('Valencia Storm', 'Valencia', 2019, NULL),
            ('Bilbao Kraken', 'Bilbao', 2021, NULL),
            ('Sevilla Sun', 'Sevilla', 2022, NULL),
            ('Moncayo Hawks', 'Tarazona', 2023, NULL);
        """);

        // 4. Jugadores.
        st.executeUpdate("""
            INSERT INTO jugador (equipo_id, rol_id, nick, nombre, edad) VALUES
            (1, 1, 'KaiserZgz', 'Alejandro Gil', 22),
            (1, 2, 'Vortex', 'Marcos Sanz', 20),
            (1, 2, 'ShadowBlade', 'Lucas Vera', 19),
            (1, 4, 'CoachPilar', 'Elena Royo', 29),
            (2, 1, 'LoboAlfa', 'Carlos Ruiz', 24),
            (2, 2, 'SniperMad', 'Javier Torres', 21),
            (2, 3, 'Flashito', 'Pedro Gómez', 18),
            (3, 1, 'TitanEbro', 'Juan Pascual', 23),
            (3, 2, 'NitroZ', 'Sergio Gracia', 20),
            (3, 2, 'Pulse', 'Adrián López', 22),
            (3, 3, 'Krono', 'Iván Lahoz', 19),
            (4, 1, 'FenixBCN', 'Marc Puig', 25),
            (4, 2, 'Draco', 'Pol Serra', 21),
            (4, 2, 'Aether', 'Pau Vila', 20),
            (5, 1, 'LevantePro', 'Jorge Martí', 23),
            (5, 2, 'TuriaKing', 'Vicente Soler', 22),
            (5, 3, 'RayoVLC', 'Raúl Pardo', 18),
            (6, 1, 'NorteBoss', 'Aitor Etxebarria', 26),
            (6, 2, 'Txoko', 'Iker Bilbao', 21),
            (6, 2, 'Gale', 'Unai Goiko', 19),
            (7, 1, 'GiraldaTop', 'Manuel Reyes', 24),
            (7, 2, 'SolAndaluz', 'Antonio Díaz', 20),
            (7, 3, 'BetisGG', 'curro Molina', 18),
            (8, 1, 'HalconReal', 'Diego Serrano', 22),
            (8, 2, 'CimaMoncayo', 'Rubén Gimeno', 21),
            (8, 2, 'Boreal', 'Álvaro Cortés', 19),
            (8, 4, 'MisterZ', 'Fernando Blasco', 32);
        """);

        // 5. Torneos.
        LocalDate hoy = LocalDate.now();
        String fPasada1 = hoy.minusDays(45).toString();
        String fPasada2 = hoy.minusDays(20).toString();
        String fPasada3 = hoy.minusDays(10).toString();
        String fProxima = hoy.plusDays(3).toString();
        String fFutura1 = hoy.plusDays(20).toString();
        String fFutura2 = hoy.plusDays(45).toString();

        st.executeUpdate(String.format("""
            INSERT INTO torneo (nombre, juego_id, fecha, premio, online) VALUES
            ('Copa Aragón LoL Spring', 1, '%s', 1500.0, 0),
            ('Valorant Zaragoza Clash', 2, '%s', 1000.0, 1),
            ('Rocket League Nitro Cup', 3, '%s', 750.0, 1),
            ('EA Sports FC Torneo Pilar', 4, '%s', 1200.0, 0),
            ('Fortnite Battle Royale Series', 5, '%s', 2000.0, 1),
            ('Masters Invernal LoL', 1, '%s', 3000.0, 0);
        """, fPasada1, fPasada2, fPasada3, fProxima, fFutura1, fFutura2));

        // 6. Inscripciones.
        st.executeUpdate("""
            INSERT INTO inscripcion (equipo_id, torneo_id, posicion) VALUES
            (1, 1, 1),
            (2, 1, 2),
            (3, 1, 3),
            (4, 1, 4),
            (5, 1, 5),
            (3, 2, 1),
            (1, 2, 2),
            (6, 2, 3),
            (7, 2, 4),
            (8, 2, 5),
            (2, 3, 1),
            (4, 3, 2),
            (1, 3, 3),
            (5, 3, 4),
            (1, 4, NULL),
            (3, 4, NULL);
        """);
    }
}

