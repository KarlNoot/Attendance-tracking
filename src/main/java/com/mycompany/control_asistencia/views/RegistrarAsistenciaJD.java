package com.mycompany.control_asistencia.views;

import com.mycompany.control_asistencia.controllers.AsistenciaController;
import com.mycompany.control_asistencia.models.AsistenciaModel.AlumnoOption;
import com.mycompany.control_asistencia.models.AsistenciaModel.AsistenciaOption;
import com.mycompany.control_asistencia.models.AsistenciaModel.ClaseOption;
import com.mycompany.control_asistencia.models.SesionUsuario;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerDateModel;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

/**
 * Registro y consulta de asistencias.
 *
 * <p>El maestro elige una de sus clases y un alumno inscrito activo. El
 * alumno solo puede consultar su propio historial. Las reglas de negocio se
 * validan otra vez en el controlador y en el modelo.</p>
 */
public class RegistrarAsistenciaJD extends JDialog {

    private static final Logger LOGGER =
            Logger.getLogger(RegistrarAsistenciaJD.class.getName());
    private static final Color FONDO = new Color(44, 45, 50);
    private static final Color PANEL = new Color(54, 55, 62);
    private static final Color AZUL = new Color(88, 101, 242);
    private static final Color BLANCO = Color.WHITE;
    private static final Color VERDE = new Color(120, 210, 140);
    private static final Color ROJO = new Color(235, 120, 120);
    private static final Color AMBAR = new Color(235, 190, 100);
    private static final DateTimeFormatter FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter HORA =
            DateTimeFormatter.ofPattern("HH:mm");

    private final AsistenciaController controller = new AsistenciaController();
    private final SesionUsuario sesion;
    private final boolean modoMaestro;
    private final JComboBox<ClaseOption> cmbClase = new JComboBox<>();
    private final JComboBox<AlumnoOption> cmbAlumno = new JComboBox<>();
    private final JSpinner spnFecha = new JSpinner();
    private final DefaultTableModel modelo = new DefaultTableModel(
            new Object[]{"Matricula", "Alumno", "Fecha", "Entrada",
                "Salida", "Estatus", "Motivo"}, 0) {
        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modelo);
    private final JButton btnEntrada = boton("Registrar entrada");
    private final JButton btnSalida = boton("Registrar salida");
    private final JButton btnActualizar = boton("Actualizar");
    private final JButton btnCerrar = boton("Cerrar");
    private final JLabel lblEstado = new JLabel(" ");
    private boolean cargando;

    public RegistrarAsistenciaJD(JFrame parent) {
        super(parent, true);
        this.sesion = SesionUsuario.requerirActual();
        this.modoMaestro = sesion.esMaestro();
        setTitle(modoMaestro ? "Registrar asistencia" : "Mis asistencias");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(modoMaestro ? 1060 : 880, 620);
        setMinimumSize(new Dimension(800, 480));
        setLocationRelativeTo(parent);
        construir();
        configurarEventos();
        cargarClases();
    }

    private void construir() {
        JPanel fondo = new JPanel(new BorderLayout(12, 12));
        fondo.setBackground(FONDO);
        fondo.setBorder(BorderFactory.createEmptyBorder(18, 20, 16, 20));

        JPanel norte = new JPanel(new BorderLayout(0, 10));
        norte.setOpaque(false);
        norte.add(encabezado(), BorderLayout.NORTH);
        norte.add(controles(), BorderLayout.CENTER);

        fondo.add(norte, BorderLayout.NORTH);
        fondo.add(tablaPanel(), BorderLayout.CENTER);
        fondo.add(pie(), BorderLayout.SOUTH);
        setContentPane(fondo);
    }

    private JPanel encabezado() {
        JPanel panel = new JPanel(new GridLayout(2, 1, 0, 3));
        panel.setOpaque(false);
        JLabel titulo = new JLabel(modoMaestro
                ? "REGISTRAR ASISTENCIA" : "MIS ASISTENCIAS");
        titulo.setFont(new Font("Bahnschrift", Font.BOLD, 22));
        titulo.setForeground(BLANCO);
        JLabel detalle = new JLabel(sesion.getRol().getDescripcion()
                + "  |  " + sesion.getNombre() + "  |  " + sesion.getMatricula());
        detalle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        detalle.setForeground(new Color(200, 200, 210));
        panel.add(titulo);
        panel.add(detalle);
        return panel;
    }

    private JPanel controles() {
        JPanel fila1 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        fila1.setBackground(PANEL);
        fila1.add(etiqueta("Clase:"));
        cmbClase.setPreferredSize(new Dimension(360, 30));
        fila1.add(cmbClase);

        if (modoMaestro) {
            fila1.add(etiqueta("Alumno:"));
            cmbAlumno.setPreferredSize(new Dimension(280, 30));
            fila1.add(cmbAlumno);
            fila1.add(etiqueta("Fecha:"));
            spnFecha.setModel(new SpinnerDateModel(
                    new Date(), null, null, Calendar.DAY_OF_MONTH));
            spnFecha.setEditor(new JSpinner.DateEditor(spnFecha, "dd/MM/yyyy"));
            spnFecha.setPreferredSize(new Dimension(125, 30));
            fila1.add(spnFecha);
        }
        fila1.add(btnActualizar);

        JPanel fila2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 6));
        fila2.setBackground(PANEL);
        if (modoMaestro) {
            fila2.add(btnEntrada);
            fila2.add(btnSalida);
            JLabel ayuda = new JLabel(
                    "La entrada y la salida se guardan con la hora del servidor.");
            ayuda.setForeground(new Color(190, 190, 200));
            ayuda.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            fila2.add(ayuda);
        } else {
            fila2.add(new JLabel(" "));
        }

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(PANEL);
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        panel.add(fila1);
        panel.add(fila2);
        return panel;
    }

    private JScrollPane tablaPanel() {
        tabla.setRowHeight(26);
        tabla.setFillsViewportHeight(true);
        tabla.setAutoCreateRowSorter(true);
        tabla.setBackground(new Color(32, 33, 38));
        tabla.setForeground(BLANCO);
        tabla.setGridColor(new Color(70, 71, 80));
        tabla.setSelectionBackground(AZUL);
        tabla.setSelectionForeground(BLANCO);
        tabla.getTableHeader().setBackground(PANEL);
        tabla.getTableHeader().setForeground(BLANCO);
        tabla.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.getViewport().setBackground(new Color(32, 33, 38));
        scroll.setBorder(BorderFactory.createLineBorder(new Color(70, 71, 80)));
        return scroll;
    }

    private JPanel pie() {
        JPanel pie = new JPanel(new BorderLayout());
        pie.setOpaque(false);
        lblEstado.setForeground(VERDE);
        lblEstado.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        pie.add(lblEstado, BorderLayout.WEST);
        JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        derecha.setOpaque(false);
        derecha.add(btnCerrar);
        pie.add(derecha, BorderLayout.EAST);
        return pie;
    }

    private static JLabel etiqueta(String texto) {
        JLabel label = new JLabel(texto);
        label.setForeground(BLANCO);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        return label;
    }

    private static JButton boton(String texto) {
        JButton b = new JButton(texto);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setForeground(BLANCO);
        b.setBackground(AZUL);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(9, 14, 9, 14));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void configurarEventos() {
        btnCerrar.addActionListener(e -> dispose());
        btnActualizar.addActionListener(e -> cargarAsistencias());
        cmbClase.addActionListener(e -> {
            if (!cargando) {
                cargarAlumnos();
                cargarAsistencias();
            }
        });
        btnEntrada.addActionListener(e -> registrar(true));
        btnSalida.addActionListener(e -> registrar(false));
        spnFecha.addChangeListener(e -> {
            if (!cargando) {
                cargarAsistencias();
            }
        });
    }

    private void cargarClases() {
        try {
            List<ClaseOption> clases = controller.listarClases();
            cargando = true;
            cmbClase.removeAllItems();
            for (ClaseOption clase : clases) {
                cmbClase.addItem(clase);
            }
            if (!clases.isEmpty()) {
                cmbClase.setSelectedIndex(0);
            }
            cargando = false;

            if (clases.isEmpty()) {
                modelo.setRowCount(0);
                if (modoMaestro) {
                    cmbAlumno.removeAllItems();
                }
                estado(modoMaestro
                        ? "No hay clases asignadas a su cuenta."
                        : "No hay clases activas inscritas.", AMBAR);
            } else {
                cargarAlumnos();
                cargarAsistencias();
            }
        } catch (SQLException | RuntimeException ex) {
            cargando = false;
            mostrarError(ex);
        }
    }

    private void cargarAlumnos() {
        if (!modoMaestro) {
            return;
        }
        ClaseOption clase = claseSeleccionada();
        cargando = true;
        try {
            cmbAlumno.removeAllItems();
            if (clase != null) {
                for (AlumnoOption alumno : controller.listarAlumnos(clase.getId())) {
                    cmbAlumno.addItem(alumno);
                }
            }
        } catch (SQLException | RuntimeException ex) {
            mostrarError(ex);
        } finally {
            cargando = false;
        }
    }

    private void cargarAsistencias() {
        ClaseOption clase = claseSeleccionada();
        modelo.setRowCount(0);
        if (clase == null) {
            return;
        }
        try {
            LocalDate fecha = modoMaestro ? fechaSeleccionada() : LocalDate.now();
            List<AsistenciaOption> filas =
                    controller.listarAsistencias(clase.getId(), fecha);
            for (AsistenciaOption fila : filas) {
                modelo.addRow(new Object[]{
                    fila.getMatricula(),
                    fila.getAlumno(),
                    fila.getFecha() == null ? "" : FECHA.format(fila.getFecha()),
                    fila.getEntrada() == null ? "-" : HORA.format(fila.getEntrada()),
                    fila.getSalida() == null ? "-" : HORA.format(fila.getSalida()),
                    fila.getEstatus().isEmpty() ? "-" : fila.getEstatus(),
                    fila.getMotivo()
                });
            }
            if (modoMaestro && filas.isEmpty()) {
                estado("Sin registros para la fecha seleccionada.", AMBAR);
            } else {
                estado(filas.size() + " registro(s) mostrado(s).", VERDE);
            }
        } catch (SQLException | RuntimeException ex) {
            mostrarError(ex);
        }
    }

    private LocalDate fechaSeleccionada() {
        Date valor = (Date) spnFecha.getValue();
        return valor.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
    }

    private ClaseOption claseSeleccionada() {
        return (ClaseOption) cmbClase.getSelectedItem();
    }

    private AlumnoOption alumnoSeleccionado() {
        return (AlumnoOption) cmbAlumno.getSelectedItem();
    }

    private void registrar(boolean entrada) {
        if (!modoMaestro) {
            estado("Solo un maestro puede registrar asistencia.", ROJO);
            return;
        }
        ClaseOption clase = claseSeleccionada();
        AlumnoOption alumno = alumnoSeleccionado();
        if (clase == null || alumno == null) {
            estado("Seleccione una clase y un alumno.", AMBAR);
            return;
        }

        LocalDate fecha = fechaSeleccionada();
        String accion = entrada ? "entrada" : "salida";
        int confirmacion = JOptionPane.showConfirmDialog(
                this,
                "¿Registrar " + accion + " de " + alumno.getNombre()
                + " en " + clase.getMateria() + " para el "
                + FECHA.format(fecha) + "?",
                "Confirmar " + accion,
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE);
        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            if (entrada) {
                controller.registrarEntrada(clase.getId(), alumno.getId(), fecha);
            } else {
                controller.registrarSalida(clase.getId(), alumno.getId(), fecha);
            }
            estado("Se registro la " + accion + " de "
                    + alumno.getNombre() + ".", VERDE);
            cargarAsistencias();
        } catch (SQLException | RuntimeException ex) {
            mostrarError(ex);
        }
    }

    private void mostrarError(Throwable ex) {
        LOGGER.log(Level.SEVERE, "Error en el modulo de asistencia", ex);
        String mensaje;
        if (ex instanceof IllegalStateException) {
            mensaje = ex.getMessage();
        } else if (ex instanceof SQLException
                && ((SQLException) ex).getSQLState() != null) {
            mensaje = "No se pudo acceder a la base de datos.\n"
                    + "Verifique config/db.properties y que MySQL este disponible.";
        } else {
            mensaje = ex.getMessage() == null
                    ? "Ocurrio un error inesperado." : ex.getMessage();
        }
        JOptionPane.showMessageDialog(this, mensaje, "Asistencia",
                JOptionPane.ERROR_MESSAGE);
        estado("No se pudo completar la operacion.", ROJO);
    }

    private void estado(String texto, Color color) {
        lblEstado.setText(texto);
        lblEstado.setForeground(color);
    }
}
