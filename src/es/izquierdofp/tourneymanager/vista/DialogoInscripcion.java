/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package es.izquierdofp.tourneymanager.vista;

import es.izquierdofp.tourneymanager.datos.EquipoDAO;
import es.izquierdofp.tourneymanager.datos.InscripcionDAO;
import es.izquierdofp.tourneymanager.datos.TorneoDAO;
import es.izquierdofp.tourneymanager.modelo.Equipo;
import es.izquierdofp.tourneymanager.modelo.Inscripcion;
import es.izquierdofp.tourneymanager.modelo.Torneo;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;

/**
 *
 * @author Alejandro y Juan
 */
public class DialogoInscripcion extends JDialog {

    private final JComboBox<Torneo> cmbTorneo = new JComboBox<>();
    private final JComboBox<Equipo> cmbEquipo = new JComboBox<>();
    private final JCheckBox chkSinJugar = new JCheckBox("Sin jugar todavía (posición pendiente)");
    private final JSpinner spnPosicion = new JSpinner(new SpinnerNumberModel(1, 1, 16, 1));

    private final EquipoDAO equipoDAO = new EquipoDAO();
    private final TorneoDAO torneoDAO = new TorneoDAO();
    private final InscripcionDAO inscripcionDAO = new InscripcionDAO();

    private Inscripcion inscripcion;
    private boolean guardado = false;

    public DialogoInscripcion(Frame parent, Inscripcion inscripcionEditar) {
        super(parent, (inscripcionEditar == null) ? "Nueva Inscripción" : "Editar Inscripción", true);
        this.inscripcion = inscripcionEditar;
        cargarCombos();
        configurarInterfaz();
        if (inscripcionEditar != null) {
            cargarDatos(inscripcionEditar);
        } else {
            chkSinJugar.setSelected(true);
            spnPosicion.setEnabled(false);
        }
        pack();
        setLocationRelativeTo(parent);
    }

    private void cargarCombos() {
        cmbTorneo.removeAllItems();
        for (Torneo t : torneoDAO.listar()) {
            cmbTorneo.addItem(t);
        }
        cmbEquipo.removeAllItems();
        for (Equipo e : equipoDAO.listar()) {
            cmbEquipo.addItem(e);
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

        // Torneo
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        panelForm.add(new JLabel("Torneo (*):"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        panelForm.add(cmbTorneo, gbc);

        // Equipo
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        panelForm.add(new JLabel("Equipo (*):"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        panelForm.add(cmbEquipo, gbc);

        // Si esta sin jugar
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        panelForm.add(new JLabel("Estado:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        chkSinJugar.addActionListener(e -> spnPosicion.setEnabled(!chkSinJugar.isSelected()));
        panelForm.add(chkSinJugar, gbc);

        // Posicion
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        panelForm.add(new JLabel("Posición final (1-16):"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        panelForm.add(spnPosicion, gbc);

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

    private void cargarDatos(Inscripcion ins) {
        for (int i = 0; i < cmbTorneo.getItemCount(); i++) {
            if (cmbTorneo.getItemAt(i).getId() == ins.getTorneoId()) {
                cmbTorneo.setSelectedIndex(i);
                break;
            }
        }
        for (int i = 0; i < cmbEquipo.getItemCount(); i++) {
            if (cmbEquipo.getItemAt(i).getId() == ins.getEquipoId()) {
                cmbEquipo.setSelectedIndex(i);
                break;
            }
        }
        if (ins.getPosicion() == null) {
            chkSinJugar.setSelected(true);
            spnPosicion.setEnabled(false);
        } else {
            chkSinJugar.setSelected(false);
            spnPosicion.setEnabled(true);
            spnPosicion.setValue(ins.getPosicion());
        }
    }

    private void guardar() {
        Torneo torneoSel = (Torneo) cmbTorneo.getSelectedItem();
        Equipo equipoSel = (Equipo) cmbEquipo.getSelectedItem();
        if (torneoSel == null || equipoSel == null) {
            JOptionPane.showMessageDialog(this, "Tienes que seleccionar un torneo y un equipo",
                    "Datos incompletos", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Integer posicion = chkSinJugar.isSelected() ? null : (Integer) spnPosicion.getValue();

        if (inscripcion == null) {
            Inscripcion nueva = new Inscripcion(equipoSel.getId(), torneoSel.getId(), posicion);
            int id = inscripcionDAO.insertar(nueva);
            if (id == -1) {
                JOptionPane.showMessageDialog(this,
                        "No se ha podido registrar la inscripcion por las reglas del torneo:\n"
                        + "1. El maximo numero de equipos son 16 por torneo.\n"
                        + "2. No puede repetirse la misma posicion.\n"
                        + "3. Un equipo no puede inscribirse dos veces en el mismo torneo.",
                        "Regla de Inscripción", JOptionPane.WARNING_MESSAGE);
                return;
            }
            this.inscripcion = nueva;
        } else {
            inscripcion.setTorneoId(torneoSel.getId());
            inscripcion.setEquipoId(equipoSel.getId());
            inscripcion.setPosicion(posicion);
            if (!inscripcionDAO.actualizar(inscripcion)) {
                JOptionPane.showMessageDialog(this,
                        "No se ha podido actualizar la inscripcion:\n"
                        + "- Comprueba que la posicion no este ocupada en este torneo.\n"
                        + "- Comprueba que el equipo no este repetido (maximo 16 equipos).",
                        "Regla de Inscripción", JOptionPane.WARNING_MESSAGE);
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
