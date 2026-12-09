/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package es.izquierdofp.tourneymanager.vista;
import es.izquierdofp.tourneymanager.datos.JugadorDAO;
import es.izquierdofp.tourneymanager.datos.RolDAO;
import es.izquierdofp.tourneymanager.modelo.Equipo;
import es.izquierdofp.tourneymanager.modelo.Jugador;
import es.izquierdofp.tourneymanager.modelo.Rol;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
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


public class DialogoJugador extends JDialog {

    private final JTextField txtNick = new JTextField(18);
    private final JTextField txtNombre = new JTextField(18);
    private final JSpinner spnEdad = new JSpinner(new SpinnerNumberModel(20, 14, 60, 1));
    private final JComboBox<Rol> cmbRol = new JComboBox<>();
    private final JLabel lblError = new JLabel(" ");

    private final RolDAO rolDAO = new RolDAO();
    private final JugadorDAO jugadorDAO = new JugadorDAO();
    private final Equipo equipo;
    private Jugador jugador;
    private boolean guardado = false;

    public DialogoJugador(Frame parent, Equipo equipo, Jugador jugadorEditar) {
        super(parent, true);
        if (jugadorEditar == null) {
            setTitle("Nuevo jugador - " + equipo.getNombre());
        } else {
            setTitle("Editar jugador - " + equipo.getNombre());
        }
        this.equipo = equipo;
        this.jugador = jugadorEditar;
        cargarRoles();
        configurarInterfaz();
        if (jugadorEditar != null) {
            cargarDatos(jugadorEditar);
        }
        pack();
        setLocationRelativeTo(parent);
    }

    private void cargarRoles() {
        cmbRol.removeAllItems();
        List<Rol> roles = rolDAO.listar();
        for (Rol r : roles) {
            cmbRol.addItem(r);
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

        // Equipo
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        panelForm.add(new JLabel("Equipo:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        panelForm.add(new JLabel(equipo.getNombre()), gbc);

        // Nick
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        panelForm.add(new JLabel("Nick:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        panelForm.add(txtNick, gbc);

        // Nombre
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        panelForm.add(new JLabel("Nombre:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        panelForm.add(txtNombre, gbc);

        // Rol
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        panelForm.add(new JLabel("Rol:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        panelForm.add(cmbRol, gbc);

        // Edad
        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0;
        panelForm.add(new JLabel("Edad:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        panelForm.add(spnEdad, gbc);

        // Error
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        lblError.setForeground(new Color(210, 40, 40));
        panelForm.add(lblError, gbc);

        add(panelForm, BorderLayout.CENTER);

        // Botones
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

    private void cargarDatos(Jugador j) {
        txtNick.setText(j.getNick());
        txtNombre.setText(j.getNombre());
        spnEdad.setValue(j.getEdad());
        for (int i = 0; i < cmbRol.getItemCount(); i++) {
            if (cmbRol.getItemAt(i).getId() == j.getRolId()) {
                cmbRol.setSelectedIndex(i);
                break;
            }
        }
    }

    private void guardar() {
        String nick = txtNick.getText().trim();
        String nombre = txtNombre.getText().trim();
        int edad = (Integer) spnEdad.getValue();
        Rol rolSel = (Rol) cmbRol.getSelectedItem();

        if (nick.isEmpty()) {
            lblError.setText("Falta el nick.");
            txtNick.requestFocus();
            return;
        }
        if (nombre.isEmpty()) {
            lblError.setText("Falta el nombre.");
            txtNombre.requestFocus();
            return;
        }
        if (rolSel == null) {
            lblError.setText("Selecciona un rol.");
            return;
        }

        if (jugador == null) {
            Jugador nuevo = new Jugador(equipo.getId(), rolSel.getId(), nick, nombre, edad);
            int id = jugadorDAO.insertar(nuevo);
            if (id == -1) {
                JOptionPane.showMessageDialog(this,
                        "No se pudo añadir el jugador.\n"
                        + "- Máximo 7 jugadores por equipo.\n"
                        + "- El nick debe ser único.",
                        "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            this.jugador = nuevo;
        } else {
            jugador.setNick(nick);
            jugador.setNombre(nombre);
            jugador.setEdad(edad);
            jugador.setRolId(rolSel.getId());
            if (!jugadorDAO.actualizar(jugador)) {
                JOptionPane.showMessageDialog(this,
                        "Error al actualizar. Puede que el nick ya exista.",
                        "Error", JOptionPane.WARNING_MESSAGE);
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