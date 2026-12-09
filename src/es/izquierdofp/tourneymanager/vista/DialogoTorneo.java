/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package es.izquierdofp.tourneymanager.vista;

import es.izquierdofp.tourneymanager.datos.JuegoDAO;
import es.izquierdofp.tourneymanager.datos.TorneoDAO;
import es.izquierdofp.tourneymanager.modelo.Juego;
import es.izquierdofp.tourneymanager.modelo.Torneo;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

/**
 *
 * @author Alejandro y Juan
 */
public class DialogoTorneo extends JDialog {

    private final JTextField txtNombre = new JTextField(20);
    private final JComboBox<Juego> cmbJuego = new JComboBox<>();
    private final JTextField txtFecha = new JTextField(12);
    private final JSpinner spnPremio = new JSpinner(new SpinnerNumberModel(1000.0, 0.0, 1000000.0, 50.0));
    private final JCheckBox chkOnline = new JCheckBox("Torneo en modalidad Online");
    private final JLabel lblError = new JLabel(" ");

    private final JuegoDAO juegoDAO = new JuegoDAO();
    private final TorneoDAO torneoDAO = new TorneoDAO();
    private Torneo torneo;
    private boolean guardado = false;

    public DialogoTorneo(Frame parent, Torneo torneoEditar) {
        super(parent, (torneoEditar == null) ? "Nuevo Torneo" : "Editar Torneo", true);
        this.torneo = torneoEditar;
        cargarJuegos();
        configurarInterfaz();
        if (torneoEditar != null) {
            cargarDatos(torneoEditar);
        } else {
            txtFecha.setText(LocalDate.now().plusDays(7).toString());
        }
        pack();
        setLocationRelativeTo(parent);
    }

    private void cargarJuegos() {
        cmbJuego.removeAllItems();
        List<Juego> juegos = juegoDAO.listar();
        for (Juego j : juegos) {
            cmbJuego.addItem(j);
        }
    }

    private void configurarInterfaz() {
        setLayout(new BorderLayout(10, 10));
        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBorder(BorderFactory.createEmptyBorder(15, 15, 10, 15));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Nomsbres
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        panelForm.add(new JLabel("Nombre del torneo (*):"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        panelForm.add(txtNombre, gbc);

        // Catalogo juego
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        panelForm.add(new JLabel("Videojuego (*):"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        panelForm.add(cmbJuego, gbc);

        // Fecha
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        panelForm.add(new JLabel("Fecha (AAAA-MM-DD) (*):"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        panelForm.add(txtFecha, gbc);

        // El premio
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        panelForm.add(new JLabel("Premio (€):"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        panelForm.add(spnPremio, gbc);

        // Si es online
        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0;
        panelForm.add(new JLabel("Modalidad:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        panelForm.add(chkOnline, gbc);

        // Error
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        lblError.setForeground(new Color(210, 40, 40));
        panelForm.add(lblError, gbc);

        add(panelForm, BorderLayout.CENTER);

        JPanel panelSur = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton btnGuardar = new JButton("Guardar");
        JButton btnCancelar = new JButton("Cancelar");
        btnGuardar.addActionListener(e -> guardar());
        btnCancelar.addActionListener(e -> dispose());
        panelSur.add(btnGuardar);
        panelSur.add(btnCancelar);
        add(panelSur, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(btnGuardar);
    }

    private void cargarDatos(Torneo t) {
        txtNombre.setText(t.getNombre());
        txtFecha.setText(t.getFecha());
        spnPremio.setValue(t.getPremio());
        chkOnline.setSelected(t.isOnline());
        for (int i = 0; i < cmbJuego.getItemCount(); i++) {
            if (cmbJuego.getItemAt(i).getId() == t.getJuegoId()) {
                cmbJuego.setSelectedIndex(i);
                break;
            }
        }
    }

    private void guardar() {
        String nombre = txtNombre.getText().trim();
        Juego juegoSel = (Juego) cmbJuego.getSelectedItem();
        String fechaTxt = txtFecha.getText().trim();
        double premio = ((Number) spnPremio.getValue()).doubleValue();
        boolean online = chkOnline.isSelected();

        if (nombre.isEmpty()) {
            lblError.setText("Obliatorio escribir un nombre para el torneo");
            txtNombre.requestFocus();
            return;
        }
        if (juegoSel == null) {
            lblError.setText("Tienes que seleccionar un juego del catalogo");
            return;
        }
        try {
            LocalDate.parse(fechaTxt);
        } catch (DateTimeParseException ex) {
            lblError.setText("La fecha tiene un formato no valido (ej. 2026-12-15).");
            txtFecha.requestFocus();
            return;
        }
        if (premio < 0) {
            lblError.setText("El premio no puede ser negativo");
            return;
        }

        if (torneo == null) {
            Torneo nuevo = new Torneo(nombre, juegoSel.getId(), fechaTxt, premio, online);
            if (torneoDAO.insertar(nuevo) == -1) {
                JOptionPane.showMessageDialog(this, "Error al guardar el torneo en la base de datos.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            this.torneo = nuevo;
        } else {
            torneo.setNombre(nombre);
            torneo.setJuegoId(juegoSel.getId());
            torneo.setFecha(fechaTxt);
            torneo.setPremio(premio);
            torneo.setOnline(online);
            if (!torneoDAO.actualizar(torneo)) {
                JOptionPane.showMessageDialog(this, "Error al actualizar el torneo.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        guardado = true;
        dispose();
    }

    public boolean isGuardado() {
        return guardado;
    }
}
