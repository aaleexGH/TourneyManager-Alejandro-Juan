/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package es.izquierdofp.tourneymanager.vista;
import es.izquierdofp.tourneymanager.datos.EquipoDAO;
import es.izquierdofp.tourneymanager.modelo.Equipo;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.io.File;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.filechooser.FileNameExtensionFilter;
/**
 *
 * @author Alejandro y Juan
 */


public class DialogoEquipo extends JDialog {

    private final JTextField txtNombre = new JTextField(20);
    private final JTextField txtCiudad = new JTextField(20);
    private final JSpinner spnFundacion = new JSpinner(new SpinnerNumberModel(2020, 1990, 2100, 1));
    private final JTextField txtLogo = new JTextField(16);
    private final JLabel lblPreview = new JLabel("Sin logo", SwingConstants.CENTER);
    private final JLabel lblError = new JLabel(" ");

    private final EquipoDAO equipoDAO = new EquipoDAO();
    private Equipo equipo;
    private boolean guardado = false;

    public DialogoEquipo(Frame parent, Equipo equipoEditar) {
        super(parent, true);
        if (equipoEditar == null) {
            setTitle("Nuevo equipo");
        } else {
            setTitle("Editar equipo");
        }
        this.equipo = equipoEditar;
        configurarInterfaz();
        if (equipoEditar != null) {
            cargarDatos(equipoEditar);
        }
        pack();
        setLocationRelativeTo(parent);
    }

    private void configurarInterfaz() {
        setLayout(new BorderLayout(10, 10));
        JPanel panelForm = new JPanel(new GridBagLayout());
        panelForm.setBorder(BorderFactory.createEmptyBorder(15, 15, 10, 15));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Nombre
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        panelForm.add(new JLabel("Nombre:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        panelForm.add(txtNombre, gbc);

        // Ciudad
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        panelForm.add(new JLabel("Ciudad:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        panelForm.add(txtCiudad, gbc);

        // Año de Fundación
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        panelForm.add(new JLabel("Fundación:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        JSpinner.NumberEditor editorAnio = new JSpinner.NumberEditor(spnFundacion, "#");
        spnFundacion.setEditor(editorAnio);
        panelForm.add(spnFundacion, gbc);

        // Logo
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        panelForm.add(new JLabel("Logo:"), gbc);
        JPanel panelLogo = new JPanel(new BorderLayout(5, 0));
        txtLogo.setEditable(false);
        JButton btnExaminar = new JButton("Buscar...");
        btnExaminar.addActionListener(e -> seleccionarImagen());
        JButton btnQuitarLogo = new JButton("Quitar");
        btnQuitarLogo.addActionListener(e -> {
            txtLogo.setText("");
            actualizarVistaPrevia("");
        });
        JPanel panelBotonesLogo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        panelBotonesLogo.add(btnExaminar);
        panelBotonesLogo.add(btnQuitarLogo);
        panelLogo.add(txtLogo, BorderLayout.CENTER);
        panelLogo.add(panelBotonesLogo, BorderLayout.EAST);
        gbc.gridx = 1; gbc.weightx = 1.0;
        panelForm.add(panelLogo, gbc);

        // Vista previa
        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0;
        panelForm.add(new JLabel("Vista previa:"), gbc);
        lblPreview.setPreferredSize(new Dimension(110, 110));
        lblPreview.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        gbc.gridx = 1; gbc.fill = GridBagConstraints.NONE;
        panelForm.add(lblPreview, gbc);

        // Error
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.HORIZONTAL;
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

    private void cargarDatos(Equipo e) {
        txtNombre.setText(e.getNombre());
        txtCiudad.setText(e.getCiudad());
        spnFundacion.setValue(e.getFundacion());
        String ruta;
        if (e.getLogo() != null) {
            ruta = e.getLogo();
        } else {
            ruta = "";
        }
        txtLogo.setText(ruta);
        actualizarVistaPrevia(ruta);
    }

    private void seleccionarImagen() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Elegir logo");
        fc.setFileFilter(new FileNameExtensionFilter("Imágenes", "png", "jpg", "jpeg", "gif"));
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File f = fc.getSelectedFile();
            txtLogo.setText(f.getAbsolutePath());
            actualizarVistaPrevia(f.getAbsolutePath());
        }
    }

    private void actualizarVistaPrevia(String ruta) {
        if (ruta == null || ruta.isBlank()) {
            lblPreview.setIcon(null);
            lblPreview.setText("Sin logo");
            return;
        }
        File f = new File(ruta);
        if (!f.exists()) {
            lblPreview.setIcon(null);
            lblPreview.setText("No existe");
            return;
        }
        ImageIcon iconoOriginal = new ImageIcon(ruta);
        Image imgEscalada = iconoOriginal.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
        lblPreview.setText("");
        lblPreview.setIcon(new ImageIcon(imgEscalada));
    }

    private void guardar() {
        String nombre = txtNombre.getText().trim();
        String ciudad = txtCiudad.getText().trim();
        int fundacion = (Integer) spnFundacion.getValue();
        String logo = txtLogo.getText().trim();
        if (logo.isEmpty()) {
            logo = null;
        }

        if (nombre.isEmpty()) {
            lblError.setText("Falta el nombre.");
            txtNombre.requestFocus();
            return;
        }
        if (ciudad.isEmpty()) {
            lblError.setText("Falta la ciudad.");
            txtCiudad.requestFocus();
            return;
        }
        if (fundacion < 1990 || fundacion > 2100) {
            lblError.setText("Año inválido (1990-2100).");
            return;
        }

        if (equipo == null) {
            Equipo nuevo = new Equipo(nombre, ciudad, fundacion, logo);
            int id = equipoDAO.insertar(nuevo);
            if (id == -1) {
                JOptionPane.showMessageDialog(this,
                        "Error al guardar. Puede que el nombre ya exista.",
                        "Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            this.equipo = nuevo;
        } else {
            equipo.setNombre(nombre);
            equipo.setCiudad(ciudad);
            equipo.setFundacion(fundacion);
            equipo.setLogo(logo);
            if (!equipoDAO.actualizar(equipo)) {
                JOptionPane.showMessageDialog(this,
                        "Error al actualizar. Puede que el nombre ya exista.",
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