/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package es.izquierdofp.tourneymanager.vista;

import es.izquierdofp.tourneymanager.modelo.Torneo;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.table.AbstractTableModel;

/**
 *
 * @author Alejandro y Juan
 */
public class TorneosTableModel extends AbstractTableModel {

    private final String[] columnas = {"ID", "Nombre del Torneo", "Juego", "Fecha", "Premio (€)", "Modalidad"};
    private List<Torneo> datos = new ArrayList<>();
    private Map<Integer, String> mapaJuegos = new HashMap<>();

    public void setDatos(List<Torneo> nuevosDatos, Map<Integer, String> juegos) {
        this.datos = (nuevosDatos != null) ? nuevosDatos : new ArrayList<>();
        this.mapaJuegos = (juegos != null) ? juegos : new HashMap<>();
        fireTableDataChanged();
    }

    public List<Torneo> getDatos() {
        return datos;
    }

    public Torneo getTorneoEn(int fila) {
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
        return switch (columnIndex) {
            case 0 -> Integer.class;
            case 4 -> Double.class;
            default -> String.class;
        };
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Torneo t = datos.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> t.getId();
            case 1 -> t.getNombre();
            case 2 -> mapaJuegos.getOrDefault(t.getJuegoId(), "Desconocido");
            case 3 -> t.getFecha();
            case 4 -> t.getPremio();
            case 5 -> t.isOnline() ? "Online" : "Presencial";
            default -> "";
        };
    }
}
