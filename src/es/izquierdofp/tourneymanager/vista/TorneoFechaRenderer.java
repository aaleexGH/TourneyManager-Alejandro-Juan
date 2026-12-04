/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package es.izquierdofp.tourneymanager.vista;

import java.awt.Color;
import java.awt.Component;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import javax.swing.JTable;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableCellRenderer;

/**
 *
 * @author Alejandro y Juan
 */
public class TorneoFechaRenderer extends DefaultTableCellRenderer {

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
        Object fechaObj = table.getModel().getValueAt(modelRow, 3);
        boolean oscuro = UIManager.getLookAndFeel().getName().toLowerCase().contains("dark");

        try {
            LocalDate fechaTorneo = LocalDate.parse(String.valueOf(fechaObj));
            LocalDate hoy = LocalDate.now();
            long dias = ChronoUnit.DAYS.between(hoy, fechaTorneo);

            if (dias < 0) {
                if (oscuro) {
                    c.setBackground(new Color(70, 73, 75));
                    c.setForeground(new Color(180, 180, 180));
                } else {
                    c.setBackground(new Color(225, 225, 225));
                    c.setForeground(new Color(95, 95, 95));
                }
            } else if (dias <= 7) {
                if (oscuro) {
                    c.setBackground(new Color(115, 70, 20));
                    c.setForeground(new Color(255, 220, 170));
                } else {
                    c.setBackground(new Color(255, 224, 178));
                    c.setForeground(new Color(130, 60, 0));
                }
            } else {
                if (oscuro) {
                    c.setBackground(new Color(30, 85, 45));
                    c.setForeground(new Color(190, 245, 200));
                } else {
                    c.setBackground(new Color(200, 230, 201));
                    c.setForeground(new Color(27, 94, 32));
                }
            }
        } catch (Exception e) {
            c.setBackground(table.getBackground());
            c.setForeground(table.getForeground());
        }

        return c;
    }
}