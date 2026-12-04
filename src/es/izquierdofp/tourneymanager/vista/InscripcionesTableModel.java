/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package es.izquierdofp.tourneymanager.vista;

import es.izquierdofp.tourneymanager.modelo.Inscripcion;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.table.AbstractTableModel;

/**
 *
 * @author Alejandro y Juan
 */
public class InscripcionesTableModel extends AbstractTableModel {

    private final String[] columnas = {"ID", "Torneo", "Equipo", "Posición Final"};
    private List<Inscripcion> datos = new ArrayList<>();
    private Map<Integer, String> mapaEquipos = new HashMap<>();
    private Map<Integer, String> mapaTorneos = new HashMap<>();

    public void setDatos(List<Inscripcion> nuevosDatos, Map<Integer, String> equipos, Map<Integer, String> torneos) {
        this.datos = (nuevosDatos != null) ? nuevosDatos : new ArrayList<>();
        this.mapaEquipos = (equipos != null) ? equipos : new HashMap<>();
        this.mapaTorneos = (torneos != null) ? torneos : new HashMap<>();
        fireTableDataChanged();
    }

    public List<Inscripcion> getDatos() {
        return datos;
    }

    public Inscripcion getInscripcionEn(int fila) {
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
        return (columnIndex == 0) ? Integer.class : String.class;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Inscripcion ins = datos.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> ins.getId();
            case 1 -> mapaTorneos.getOrDefault(ins.getTorneoId(), "Torneo #" + ins.getTorneoId());
            case 2 -> mapaEquipos.getOrDefault(ins.getEquipoId(), "Equipo #" + ins.getEquipoId());
            case 3 -> (ins.getPosicion() == null) ? "Sin jugar" : ins.getPosicion() + "º";
            default -> "";
        };
    }
}
