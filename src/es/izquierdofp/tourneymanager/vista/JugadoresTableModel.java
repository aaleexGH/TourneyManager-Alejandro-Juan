/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package es.izquierdofp.tourneymanager.vista;

import es.izquierdofp.tourneymanager.modelo.Jugador;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.table.AbstractTableModel;

/**
 *
 * @author Alejandro y Juan
 */
public class JugadoresTableModel extends AbstractTableModel {

    private final String[] columnas = {"Nick", "Nombre Real", "Rol", "Edad"};
    private List<Jugador> datos = new ArrayList<>();
    private Map<Integer, String> mapaRoles = new HashMap<>();

    public void setDatos(List<Jugador> nuevosDatos, Map<Integer, String> roles) {
        if (nuevosDatos != null) {
            this.datos = nuevosDatos;
        } else {
            this.datos = new ArrayList<>();
        }

        if (roles != null) {
            this.mapaRoles = roles;
        } else {
            this.mapaRoles = new HashMap<>();
        }

        fireTableDataChanged();
    }

    public Jugador getJugadorEn(int fila) {
        if (fila >= 0 && fila < datos.size()) {
            return datos.get(fila);
        }
        return null;
    }

    @Override
    public int getRowCount() {
        return datos.size();
    }

    @Override
    public int getColumnCount() {
        return columnas.length;
    }

    @Override
    public String getColumnName(int column) {
        return columnas[column];
    }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        if (columnIndex == 3) {
            return Integer.class;
        } else {
            return String.class;
        }
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Jugador j = datos.get(rowIndex);
        switch (columnIndex) {
            case 0:
                return j.getNick();
            case 1:
                return j.getNombre();
            case 2:
                return mapaRoles.getOrDefault(j.getRolId(), "Desconocido");
            case 3:
                return j.getEdad();
            default:
                return "";
        }
    }
}
