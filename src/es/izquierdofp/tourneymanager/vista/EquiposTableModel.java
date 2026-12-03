/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package es.izquierdofp.tourneymanager.vista;

import es.izquierdofp.tourneymanager.modelo.Equipo;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.AbstractTableModel;

/**
 *
 * @author Alejandro y Juan
 */
public class EquiposTableModel extends AbstractTableModel {

    private final String[] columnas = {"ID", "Nombre del Equipo", "Ciudad", "Año Fundación", "Logo"};
    private List<Equipo> datos = new ArrayList<>();

    public void setDatos(List<Equipo> nuevosDatos) {
        if (nuevosDatos != null) {
            this.datos = nuevosDatos;
        } else {
            this.datos = new ArrayList<>();
        }
        fireTableDataChanged();
    }

    public List<Equipo> getDatos() {
        return datos;
    }

    public Equipo getEquipoEn(int fila) {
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
        if (columnIndex == 0 || columnIndex == 3) {
            return Integer.class;
        } else {
            return String.class;
        }
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Equipo e = datos.get(rowIndex);
        switch (columnIndex) {
            case 0:
                return e.getId();
            case 1:
                return e.getNombre();
            case 2:
                return e.getCiudad();
            case 3:
                return e.getFundacion();
            case 4:
                if (e.getLogo() != null && !e.getLogo().isBlank()) {
                    return e.getLogo();
                } else {
                    return "Sin logo";
                }
            default:
                return "";
        }
    }
}
