/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package es.izquierdofp.tourneymanager.vista;

import es.izquierdofp.tourneymanager.datos.EquipoDAO;
import es.izquierdofp.tourneymanager.datos.EstadisticasDAO;
import es.izquierdofp.tourneymanager.datos.InscripcionDAO;
import es.izquierdofp.tourneymanager.datos.TorneoDAO;
import es.izquierdofp.tourneymanager.modelo.Equipo;
import es.izquierdofp.tourneymanager.modelo.Inscripcion;
import es.izquierdofp.tourneymanager.modelo.Torneo;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Frame;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author Alejandro y Juan
 */
public class DialogoClasificacion extends JDialog {

    private final TorneoDAO torneoDAO = new TorneoDAO();
    private final EquipoDAO equipoDAO = new EquipoDAO();
    private final InscripcionDAO inscripcionDAO = new InscripcionDAO();
    private final EstadisticasDAO estadisticasDAO = new EstadisticasDAO();

    private final JComboBox<Torneo> cmbTorneos = new JComboBox<>();
    private final DefaultTableModel modeloClasifTorneo = new DefaultTableModel(
            new Object[]{"Medalla", "Posición", "Equipo", "Ciudad", "Puntos"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tablaClasifTorneo = new JTable(modeloClasifTorneo);

    private final DefaultTableModel modeloRankingGlobal = new DefaultTableModel(
            new Object[]{"Puesto", "Medalla", "Equipo", "Puntos Totales"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable tablaRankingGlobal = new JTable(modeloRankingGlobal);

    public DialogoClasificacion(Frame parent, Torneo torneoPreseleccionado) {
        super(parent, "Clasificación de Torneos y Ranking Global de la Temporada", true);
        configurarInterfaz();
        cargarTorneos(torneoPreseleccionado);
        cargarRankingGlobal();
        setSize(new Dimension(680, 440));
        setLocationRelativeTo(parent);
    }

    private void configurarInterfaz() {
        setLayout(new BorderLayout(10, 10));
        JTabbedPane pestanas = new JTabbedPane();
        pestanas.setBorder(BorderFactory.createEmptyBorder(10, 10, 5, 10));

        // Clasificacion del torneo
        JPanel panelTorneo = new JPanel(new BorderLayout(8, 8));
        panelTorneo.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel panelCombo = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        panelCombo.add(new JLabel("Seleccionar Torneo:"));
        cmbTorneos.addActionListener(e -> actualizarClasificacionTorneo());
        panelCombo.add(cmbTorneos);
        panelTorneo.add(panelCombo, BorderLayout.NORTH);

        InscripcionMedallaRenderer rendererTorneo = new InscripcionMedallaRenderer(1);
        for (int i = 0; i < tablaClasifTorneo.getColumnCount(); i++) {
            tablaClasifTorneo.getColumnModel().getColumn(i).setCellRenderer(rendererTorneo);
        }
        tablaClasifTorneo.setRowHeight(26);
        panelTorneo.add(new JScrollPane(tablaClasifTorneo), BorderLayout.CENTER);

        // Ranking global
        JPanel panelRanking = new JPanel(new BorderLayout(8, 8));
        panelRanking.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JLabel lblInfoRanking = new JLabel("Sistema de puntuación: 1.º = 10 pts | 2.º = 6 pts | 3.º = 4 pts | Resto con posición = 1 pt");
        panelRanking.add(lblInfoRanking, BorderLayout.NORTH);

        InscripcionMedallaRenderer rendererGlobal = new InscripcionMedallaRenderer(0);
        for (int i = 0; i < tablaRankingGlobal.getColumnCount(); i++) {
            tablaRankingGlobal.getColumnModel().getColumn(i).setCellRenderer(rendererGlobal);
        }
        tablaRankingGlobal.setRowHeight(26);
        panelRanking.add(new JScrollPane(tablaRankingGlobal), BorderLayout.CENTER);

        pestanas.addTab("Clasificación por Torneo", panelTorneo);
        pestanas.addTab("Ranking Global Temporada", panelRanking);
        add(pestanas, BorderLayout.CENTER);

        // Botones de abajo
        JPanel panelSur = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton btnCopiarRedes = new JButton("Copiar Ranking para Redes");
        btnCopiarRedes.addActionListener(e -> copiarRankingPortapapeles());
        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.addActionListener(e -> dispose());
        panelSur.add(btnCopiarRedes);
        panelSur.add(btnCerrar);
        add(panelSur, BorderLayout.SOUTH);
    }

    private void cargarTorneos(Torneo preseleccionado) {
        cmbTorneos.removeAllItems();
        List<Torneo> torneos = torneoDAO.listar();
        for (Torneo t : torneos) {
            cmbTorneos.addItem(t);
            if (preseleccionado != null && t.getId() == preseleccionado.getId()) {
                cmbTorneos.setSelectedItem(t);
            }
        }
        actualizarClasificacionTorneo();
    }

    private void actualizarClasificacionTorneo() {
        modeloClasifTorneo.setRowCount(0);
        Torneo sel = (Torneo) cmbTorneos.getSelectedItem();
        if (sel == null) {
            return;
        }

        Map<Integer, Equipo> mapaEquipos = new HashMap<>();
        for (Equipo e : equipoDAO.listar()) {
            mapaEquipos.put(e.getId(), e);
        }

        List<Inscripcion> inscripciones = inscripcionDAO.listarPorTorneo(sel.getId());
        for (Inscripcion ins : inscripciones) {
            Equipo eq = mapaEquipos.get(ins.getEquipoId());
            String nombreEq = (eq != null) ? eq.getNombre() : "Equipo #" + ins.getEquipoId();
            String ciudadEq = (eq != null) ? eq.getCiudad() : "-";
            Integer pos = ins.getPosicion();
            String medalla = obtenerMedalla(pos);
            String posTxt = (pos == null) ? "Sin jugar" : pos + "º";
            int puntos = calcularPuntos(pos);
            modeloClasifTorneo.addRow(new Object[]{medalla, posTxt, nombreEq, ciudadEq, puntos + " pts"});
        }
    }

    private void cargarRankingGlobal() {
        modeloRankingGlobal.setRowCount(0);
        Map<String, Integer> ranking = estadisticasDAO.ranking();
        int puesto = 1;
        for (Map.Entry<String, Integer> entry : ranking.entrySet()) {
            String medalla = obtenerMedalla(puesto);
            modeloRankingGlobal.addRow(new Object[]{puesto + "º", medalla, entry.getKey(), entry.getValue() + " pts"});
            puesto++;
        }
    }

    private String obtenerMedalla(Integer pos) {
        if (pos == null) {
            return "Pendiente";
        }
        return switch (pos) {
            case 1 -> "ORO";
            case 2 -> "PLATA";
            case 3 -> "BRONCE";
            default -> "Participante";
        };
    }

    private int calcularPuntos(Integer pos) {
        if (pos == null) {
            return 0;
        }
        return switch (pos) {
            case 1 -> 10;
            case 2 -> 6;
            case 3 -> 4;
            default -> (pos >= 4) ? 1 : 0;
        };
    }

    private void copiarRankingPortapapeles() {
        StringBuilder sb = new StringBuilder("RANKING GLOBAL TEMPORADA - ARAGÓN ESPORTS CLUB\n");
        Map<String, Integer> ranking = estadisticasDAO.ranking();
        int pos = 1;
        for (Map.Entry<String, Integer> entry : ranking.entrySet()) {
            sb.append(pos).append(". ")
              .append(entry.getKey()).append(" - ").append(entry.getValue()).append(" pts\n");
            pos++;
        }
        Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(sb.toString()), null);
        JOptionPane.showMessageDialog(this, "Ranking copiado al portapapeles listo para publicar en redes",
                "Copiado", JOptionPane.INFORMATION_MESSAGE);
    }
}
