/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package es.izquierdofp.tourneymanager.vista;

import es.izquierdofp.tourneymanager.datos.JuegoDAO;
import es.izquierdofp.tourneymanager.datos.RolDAO;
import es.izquierdofp.tourneymanager.modelo.Juego;
import es.izquierdofp.tourneymanager.modelo.Rol;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;

/**
 *
 * @author Juan y Alejandro
 */

public class DialogoCatalogos extends JDialog {

    private final JuegoDAO juegoDAO = new JuegoDAO();
    private final RolDAO rolDAO = new RolDAO();

    private final DefaultListModel<Juego> modeloJuegos = new DefaultListModel<>();
    private final JList<Juego> listaJuegos = new JList<>(modeloJuegos);

    private final DefaultListModel<Rol> modeloRoles = new DefaultListModel<>();
    private final JList<Rol> listaRoles = new JList<>(modeloRoles);

    public DialogoCatalogos(Frame parent) {
        super(parent, true);
        setTitle("Catálogos");
        configurarInterfaz();
        recargarJuegos();
        recargarRoles();
        pack();
        setLocationRelativeTo(parent);
    }

    private void configurarInterfaz() {
        setLayout(new BorderLayout(10, 10));
        JPanel panelCentral = new JPanel(new GridLayout(1, 2, 15, 0));
        panelCentral.setBorder(BorderFactory.createEmptyBorder(15, 15, 10, 15));

        // Juegos
        JPanel panelJuegos = new JPanel(new BorderLayout(5, 5));
        panelJuegos.setBorder(BorderFactory.createTitledBorder("Juegos"));
        listaJuegos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollJuegos = new JScrollPane(listaJuegos);
        scrollJuegos.setPreferredSize(new Dimension(240, 220));
        panelJuegos.add(scrollJuegos, BorderLayout.CENTER);

        JPanel botonesJuegos = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));
        JButton btnAddJuego = new JButton("Añadir");
        JButton btnEditJuego = new JButton("Renombrar");
        JButton btnDelJuego = new JButton("Borrar");
        btnAddJuego.addActionListener(e -> anadirJuego());
        btnEditJuego.addActionListener(e -> renombrarJuego());
        btnDelJuego.addActionListener(e -> borrarJuego());
        botonesJuegos.add(btnAddJuego);
        botonesJuegos.add(btnEditJuego);
        botonesJuegos.add(btnDelJuego);
        panelJuegos.add(botonesJuegos, BorderLayout.SOUTH);

        // Roles
        JPanel panelRoles = new JPanel(new BorderLayout(5, 5));
        panelRoles.setBorder(BorderFactory.createTitledBorder("Roles"));
        listaRoles.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollRoles = new JScrollPane(listaRoles);
        scrollRoles.setPreferredSize(new Dimension(240, 220));
        panelRoles.add(scrollRoles, BorderLayout.CENTER);

        JPanel botonesRoles = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 5));
        JButton btnAddRol = new JButton("Añadir");
        JButton btnEditRol = new JButton("Renombrar");
        JButton btnDelRol = new JButton("Borrar");
        btnAddRol.addActionListener(e -> anadirRol());
        btnEditRol.addActionListener(e -> renombrarRol());
        btnDelRol.addActionListener(e -> borrarRol());
        botonesRoles.add(btnAddRol);
        botonesRoles.add(btnEditRol);
        botonesRoles.add(btnDelRol);
        panelRoles.add(botonesRoles, BorderLayout.SOUTH);

        panelCentral.add(panelJuegos);
        panelCentral.add(panelRoles);
        add(panelCentral, BorderLayout.CENTER);

        // Botones
        JPanel panelSur = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 10));
        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.addActionListener(e -> dispose());
        panelSur.add(btnCerrar);
        add(panelSur, BorderLayout.SOUTH);
    }

    private void recargarJuegos() {
        modeloJuegos.clear();
        for (Juego j : juegoDAO.listar()) {
            modeloJuegos.addElement(j);
        }
    }

    private void recargarRoles() {
        modeloRoles.clear();
        for (Rol r : rolDAO.listar()) {
            modeloRoles.addElement(r);
        }
    }

    private void anadirJuego() {
        String nombre = JOptionPane.showInputDialog(this, "Nombre del juego:", "Nuevo juego", JOptionPane.PLAIN_MESSAGE);
        if (nombre != null && !nombre.trim().isEmpty()) {
            if (juegoDAO.insertar(new Juego(nombre.trim())) == -1) {
                JOptionPane.showMessageDialog(this, "Error al añadir. Ese juego ya existe.", "Aviso", JOptionPane.WARNING_MESSAGE);
            } else {
                recargarJuegos();
            }
        }
    }

    private void renombrarJuego() {
        Juego sel = listaJuegos.getSelectedValue();
        if (sel == null) {
            JOptionPane.showMessageDialog(this, "Selecciona un juego.", "Aviso", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String nuevo = (String) JOptionPane.showInputDialog(this, "Nuevo nombre:",
                "Renombrar juego", JOptionPane.PLAIN_MESSAGE, null, null, sel.getNombre());
        if (nuevo != null && !nuevo.trim().isEmpty()) {
            sel.setNombre(nuevo.trim());
            if (!juegoDAO.actualizar(sel)) {
                JOptionPane.showMessageDialog(this, "Error al renombrar. Puede que exista.", "Aviso", JOptionPane.WARNING_MESSAGE);
            }
            recargarJuegos();
        }
    }

    private void borrarJuego() {
        Juego sel = listaJuegos.getSelectedValue();
        if (sel == null) {
            JOptionPane.showMessageDialog(this, "Selecciona un juego.", "Aviso", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int resp = JOptionPane.showConfirmDialog(this,
                "¿Borrar el juego '" + sel.getNombre() + "'?",
                "Confirmar", JOptionPane.YES_NO_OPTION);
        if (resp == JOptionPane.YES_OPTION) {
            if (!juegoDAO.eliminar(sel.getId())) {
                JOptionPane.showMessageDialog(this,
                        "No se puede borrar porque está en uso por algún torneo.",
                        "En uso", JOptionPane.WARNING_MESSAGE);
            } else {
                recargarJuegos();
            }
        }
    }

    private void anadirRol() {
        String nombre = JOptionPane.showInputDialog(this, "Nombre del rol:", "Nuevo rol", JOptionPane.PLAIN_MESSAGE);
        if (nombre != null && !nombre.trim().isEmpty()) {
            if (rolDAO.insertar(new Rol(nombre.trim())) == -1) {
                JOptionPane.showMessageDialog(this, "Error al añadir. Ese rol ya existe.", "Aviso", JOptionPane.WARNING_MESSAGE);
            } else {
                recargarRoles();
            }
        }
    }

    private void renombrarRol() {
        Rol sel = listaRoles.getSelectedValue();
        if (sel == null) {
            JOptionPane.showMessageDialog(this, "Selecciona un rol.", "Aviso", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        String nuevo = (String) JOptionPane.showInputDialog(this, "Nuevo nombre:",
                "Renombrar rol", JOptionPane.PLAIN_MESSAGE, null, null, sel.getNombre());
        if (nuevo != null && !nuevo.trim().isEmpty()) {
            sel.setNombre(nuevo.trim());
            if (!rolDAO.actualizar(sel)) {
                JOptionPane.showMessageDialog(this, "Error al renombrar. Puede que exista.", "Aviso", JOptionPane.WARNING_MESSAGE);
            }
            recargarRoles();
        }
    }

    private void borrarRol() {
        Rol sel = listaRoles.getSelectedValue();
        if (sel == null) {
            JOptionPane.showMessageDialog(this, "Selecciona un rol.", "Aviso", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int resp = JOptionPane.showConfirmDialog(this,
                "¿Borrar el rol '" + sel.getNombre() + "'?",
                "Confirmar", JOptionPane.YES_NO_OPTION);
        if (resp == JOptionPane.YES_OPTION) {
            if (!rolDAO.eliminar(sel.getId())) {
                JOptionPane.showMessageDialog(this,
                        "No se puede borrar porque está asignado a algún jugador.",
                        "En uso", JOptionPane.WARNING_MESSAGE);
            } else {
                recargarRoles();
            }
        }
    }
}