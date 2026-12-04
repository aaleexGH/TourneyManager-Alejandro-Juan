/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package es.izquierdofp.tourneymanager.vista;

import java.awt.Color;
import java.awt.Component;
import javax.swing.JTable;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableCellRenderer;

/**
 *
 * @author Alejandro y Juan
 */
public class InscripcionMedallaRenderer extends DefaultTableCellRenderer {

    private final int columnaPosicion;

    public InscripcionMedallaRenderer() {
        this(3);
    }

    public InscripcionMedallaRenderer(int columnaPosicion) {
        this.columnaPosicion = columnaPosicion;
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value,
            boolean isSelected, boolean hasFocus, int row, int column) {

        Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

        if (isSelected) {
            c.setBackground(table.getSelectionBackground());
            c.setForeground(table.getSelectionForeground());
            return c;
        }

        int modelRow = table.convertRowIndexToModel(row);
        Object posObj = table.getModel().getValueAt(modelRow, columnaPosicion);
        String posTexto = String.valueOf(posObj).replace("º", "").trim();
        boolean oscuro = UIManager.getLookAndFeel().getName().toLowerCase().contains("dark");

        switch (posTexto) {
            case "1" -> {
                // Oro
                c.setBackground(oscuro ? new Color(120, 98, 15) : new Color(255, 241, 168));
                c.setForeground(oscuro ? new Color(255, 235, 140) : new Color(110, 80, 0));
            }
            case "2" -> {
                // Plata
                c.setBackground(oscuro ? new Color(85, 92, 100) : new Color(224, 228, 234));
                c.setForeground(oscuro ? new Color(230, 235, 240) : new Color(55, 65, 75));
            }
            case "3" -> {
                // Bronce
                c.setBackground(oscuro ? new Color(110, 68, 35) : new Color(238, 204, 175));
                c.setForeground(oscuro ? new Color(245, 205, 170) : new Color(100, 50, 15));
            }
            default -> {
                c.setBackground(table.getBackground());
                c.setForeground(table.getForeground());
            }
        }

        return c;
    }
}
