package com.mycompany.control_asistencia.views;

import com.mycompany.control_asistencia.controllers.JustificacionController;
import com.mycompany.control_asistencia.models.JustificacionModel;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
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
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.SpinnerDateModel;
import javax.swing.table.DefaultTableModel;

/**
 * Formulario legado del modulo de justificaciones.
 *
 * <p>Fue reemplazado por {@link EnviarJustificacionJD} y
 * {@link GestionJustificacionesJD}, que separan el flujo del alumno y del
 * maestro y aplican las guardas de sesion. Esta clase se conserva solo por
 * compatibilidad historica; no se invoca desde {@link Main}.</p>
 *
 * @deprecated usar las vistas por rol en su lugar.
 */
@Deprecated
public class JustificarFaltaJD extends JDialog {

    // Colores de la identidad visual del proyecto
    private static final Color FONDO = new Color(44, 45, 50);
    private static final Color PANEL = new Color(54, 55, 62);
    private static final Color PANEL_INTERNO = new Color(39, 40, 47);
    private static final Color AZUL = new Color(88, 101, 242);
    private static final Color BLANCO = Color.WHITE;
    private static final Color TEXTO_SECUNDARIO =
            new Color(205, 205, 210);

    private final JustificacionController controller =
            new JustificacionController();

    private final JComboBox<JustificacionModel.AlumnoOption> cmbAlumno =
            new JComboBox<>();

    private final JComboBox<JustificacionModel.ClaseOption> cmbClase =
            new JComboBox<>();

    // Selector de fecha: formato DD/MM/AAAA
    private final JSpinner spnFecha = new JSpinner(
            new SpinnerDateModel(
                    new Date(),
                    null,
                    new Date(),
                    Calendar.DAY_OF_MONTH
            )
    );

    private final JTextArea txtMotivo = new JTextArea(3, 25);

    // Evita consultas duplicadas al cargar alumnos
    private boolean actualizandoAlumno = false;

    // Tabla de justificaciones
    private final DefaultTableModel tablaModel =
            new DefaultTableModel(
                    new Object[]{
                        "ID",
                        "Matricula",
                        "Alumno",
                        "Materia",
                        "Fecha",
                        "Motivo",
                        "Estado"
                    }, 0) {

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable tabla = new JTable(tablaModel);

    // --------------------------------------------------
    // CONSTRUCTOR
    // --------------------------------------------------

    public JustificarFaltaJD(JFrame parent, boolean modal) {
        super(parent, modal);

        configurarVentana();
        construirInterfaz();

        // Las consultas se ejecutan en segundo plano
        cargarAlumnos();
        cargarJustificaciones();
    }

    private void configurarVentana() {

        setTitle("Justificar falta");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        setSize(1000, 680);
        setMinimumSize(new Dimension(850, 580));

        setLocationRelativeTo(getOwner());

        getContentPane().setBackground(FONDO);
    }

    // --------------------------------------------------
    // INTERFAZ PRINCIPAL
    // --------------------------------------------------

    private void construirInterfaz() {

        JPanel principal = new JPanel(
                new BorderLayout(12, 15)
        );

        principal.setBackground(FONDO);

        principal.setBorder(
                BorderFactory.createEmptyBorder(
                        18, 22, 18, 22
                )
        );

        principal.add(
                crearEncabezado(),
                BorderLayout.NORTH
        );

        JPanel contenido = new JPanel(
                new BorderLayout(10, 12)
        );

        contenido.setOpaque(false);

        contenido.add(
                crearPanelRegistro(),
                BorderLayout.NORTH
        );

        contenido.add(
                crearPanelHistorial(),
                BorderLayout.CENTER
        );

        principal.add(
                contenido,
                BorderLayout.CENTER
        );

        setContentPane(principal);
    }

    // --------------------------------------------------
    // ENCABEZADO CON LOGO ANIMADO
    // --------------------------------------------------

    private JPanel crearEncabezado() {

        JPanel encabezado = new JPanel(
                new BorderLayout(15, 5)
        );

        encabezado.setOpaque(false);

        JPanel textos = new JPanel(
                new BorderLayout(3, 3)
        );

        textos.setOpaque(false);

        JLabel titulo = new JLabel("JUSTIFICAR FALTA");

        titulo.setFont(
                new Font("Bahnschrift", Font.BOLD, 23)
        );

        titulo.setForeground(BLANCO);

        JLabel subtitulo = new JLabel(
                "Registro y administracion de justificaciones"
        );

        subtitulo.setFont(
                new Font("Segoe UI", Font.PLAIN, 12)
        );

        subtitulo.setForeground(TEXTO_SECUNDARIO);

        textos.add(titulo, BorderLayout.NORTH);
        textos.add(subtitulo, BorderLayout.SOUTH);

        // Caballo animado original del proyecto
        JLabel caballo = new JLabel();

        java.net.URL rutaCaballo =
                getClass().getResource("/imagenes/caballo.gif");

        if (rutaCaballo != null) {

            caballo.setIcon(
                    new ImageIcon(rutaCaballo)
            );

        } else {

            System.err.println(
                    "No se encontro /imagenes/caballo.gif"
            );
        }

        caballo.setHorizontalAlignment(
                SwingConstants.RIGHT
        );

        encabezado.add(
                textos,
                BorderLayout.CENTER
        );

        encabezado.add(
                caballo,
                BorderLayout.EAST
        );

        JPanel contenedor = new JPanel(
                new BorderLayout()
        );

        contenedor.setOpaque(false);

        contenedor.add(
                encabezado,
                BorderLayout.CENTER
        );

        JPanel separador = new JPanel();

        separador.setBackground(
                new Color(235, 235, 235)
        );

        separador.setPreferredSize(
                new Dimension(0, 2)
        );

        contenedor.add(
                separador,
                BorderLayout.SOUTH
        );

        return contenedor;
    }

    // --------------------------------------------------
    // FORMULARIO DE REGISTRO
    // --------------------------------------------------

    private JPanel crearPanelRegistro() {

        JPanel panel = new JPanel(
                new GridBagLayout()
        );

        panel.setBackground(PANEL);

        panel.setBorder(
                BorderFactory.createEmptyBorder(
                        12, 15, 12, 15
                )
        );

        GridBagConstraints gbc =
                new GridBagConstraints();

        gbc.insets = new Insets(4, 7, 4, 7);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1;

        // Titulo
        JLabel titulo = new JLabel(
                "Nueva justificacion"
        );

        titulo.setFont(
                new Font("Bahnschrift", Font.BOLD, 16)
        );

        titulo.setForeground(BLANCO);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 3;

        panel.add(titulo, gbc);

        // Alumno
        agregarEtiqueta(
                panel, "Alumno", gbc, 0, 1
        );

        estilizarCombo(cmbAlumno);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 1;

        panel.add(cmbAlumno, gbc);

        // Materia
        agregarEtiqueta(
                panel, "Materia / clase", gbc, 1, 1
        );

        estilizarCombo(cmbClase);

        gbc.gridx = 1;
        gbc.gridy = 2;

        panel.add(cmbClase, gbc);

        // Fecha
        agregarEtiqueta(
                panel,
                "Fecha de la falta (DD/MM/AAAA)",
                gbc,
                2,
                1
        );

        spnFecha.setFont(
                new Font("Segoe UI", Font.PLAIN, 12)
        );

        JSpinner.DateEditor editor =
                new JSpinner.DateEditor(
                        spnFecha,
                        "dd/MM/yyyy"
                );

        spnFecha.setEditor(editor);

        spnFecha.setPreferredSize(
                new Dimension(140, 28)
        );

        gbc.gridx = 2;
        gbc.gridy = 2;

        panel.add(spnFecha, gbc);

        // Motivo
        agregarEtiqueta(
                panel,
                "Motivo de la falta",
                gbc,
                0,
                3
        );

        txtMotivo.setFont(
                new Font("Segoe UI", Font.PLAIN, 12)
        );

        txtMotivo.setLineWrap(true);
        txtMotivo.setWrapStyleWord(true);

        txtMotivo.setBackground(PANEL_INTERNO);
        txtMotivo.setForeground(BLANCO);
        txtMotivo.setCaretColor(BLANCO);

        txtMotivo.setBorder(
                BorderFactory.createEmptyBorder(
                        6, 8, 6, 8
                )
        );

        txtMotivo.setRows(3);
        txtMotivo.setColumns(30);

        txtMotivo.setPreferredSize(
                new Dimension(400, 65)
        );

        // Sin JScrollPane para evitar la barra lateral
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;

        panel.add(txtMotivo, gbc);

        // Boton registrar
        JButton btnRegistrar = crearBoton(
                "Registrar justificacion",
                AZUL
        );

        btnRegistrar.addActionListener(
                e -> registrarJustificacion()
        );

        gbc.gridx = 2;
        gbc.gridy = 4;
        gbc.gridwidth = 1;

        panel.add(btnRegistrar, gbc);

        // Cargar clases cuando cambia el alumno
        cmbAlumno.addActionListener(e -> {

            if (!actualizandoAlumno) {
                cargarClasesDelAlumno();
            }
        });

        return panel;
    }

    // --------------------------------------------------
    // HISTORIAL DE JUSTIFICACIONES
    // --------------------------------------------------

    private JPanel crearPanelHistorial() {

        JPanel panel = new JPanel(
                new BorderLayout(8, 10)
        );

        panel.setBackground(PANEL);

        panel.setBorder(
                BorderFactory.createEmptyBorder(
                        12, 12, 10, 12
                )
        );

        JLabel titulo = new JLabel(
                "Justificaciones registradas"
        );

        titulo.setFont(
                new Font("Bahnschrift", Font.BOLD, 16)
        );

        titulo.setForeground(BLANCO);

        panel.add(
                titulo,
                BorderLayout.NORTH
        );

        configurarTabla();

        JScrollPane scrollTabla = new JScrollPane(tabla);

        scrollTabla.setBorder(
                BorderFactory.createEmptyBorder()
        );

        panel.add(
                scrollTabla,
                BorderLayout.CENTER
        );

        // Botones de acciones
        JButton btnActualizar = crearBoton(
                "Actualizar",
                PANEL_INTERNO
        );

        JButton btnAprobar = crearBoton(
                "Aprobar",
                AZUL
        );

        JButton btnRechazar = crearBoton(
                "Rechazar",
                AZUL
        );

        btnActualizar.addActionListener(
                e -> cargarJustificaciones()
        );

        btnAprobar.addActionListener(
                e -> cambiarEstado(true)
        );

        btnRechazar.addActionListener(
                e -> cambiarEstado(false)
        );

        JPanel acciones = new JPanel(
                new FlowLayout(
                        FlowLayout.RIGHT,
                        8,
                        0
                )
        );

        acciones.setOpaque(false);

        acciones.add(btnActualizar);
        acciones.add(btnAprobar);
        acciones.add(btnRechazar);

        panel.add(
                acciones,
                BorderLayout.SOUTH
        );

        return panel;
    }

    private void configurarTabla() {

        tabla.setFont(
                new Font("Segoe UI", Font.PLAIN, 12)
        );

        tabla.setRowHeight(26);

        tabla.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        tabla.setAutoResizeMode(
                JTable.AUTO_RESIZE_ALL_COLUMNS
        );

        tabla.getTableHeader().setFont(
                new Font("Segoe UI", Font.BOLD, 12)
        );

        tabla.getTableHeader().setBackground(
                PANEL_INTERNO
        );

        tabla.getTableHeader().setForeground(
                BLANCO
        );

        tabla.setBackground(
                new Color(245, 245, 247)
        );

        tabla.setForeground(
                new Color(39, 40, 47)
        );

        tabla.setSelectionBackground(
                new Color(210, 216, 255)
        );

        tabla.setSelectionForeground(
                new Color(30, 30, 35)
        );
    }

    // --------------------------------------------------
    // COMPONENTES Y ESTILOS
    // --------------------------------------------------

    private void agregarEtiqueta(
            JPanel panel,
            String texto,
            GridBagConstraints gbc,
            int columna,
            int fila
    ) {

        JLabel label = new JLabel(texto);

        label.setFont(
                new Font("Segoe UI", Font.BOLD, 11)
        );

        label.setForeground(BLANCO);

        gbc.gridx = columna;
        gbc.gridy = fila;
        gbc.gridwidth = 1;

        panel.add(label, gbc);
    }

    private void estilizarCombo(
            JComboBox<?> combo
    ) {

        combo.setFont(
                new Font("Segoe UI", Font.PLAIN, 12)
        );

        combo.setBackground(
                new Color(245, 245, 247)
        );

        combo.setForeground(
                new Color(39, 40, 47)
        );

        combo.setPreferredSize(
                new Dimension(180, 28)
        );
    }

    private JButton crearBoton(
            String texto,
            Color color
    ) {

        JButton boton = new JButton(texto);

        boton.setFont(
                new Font("Segoe UI", Font.BOLD, 11)
        );

        boton.setForeground(BLANCO);
        boton.setBackground(color);

        boton.setFocusPainted(false);

        boton.setBorder(
                BorderFactory.createEmptyBorder(
                        7, 12, 7, 12
                )
        );

        boton.setCursor(
                new java.awt.Cursor(
                        java.awt.Cursor.HAND_CURSOR
                )
        );

        return boton;
    }

    // --------------------------------------------------
    // CARGAR ALUMNOS EN SEGUNDO PLANO
    // --------------------------------------------------

    private void cargarAlumnos() {

        new SwingWorker<
                List<JustificacionModel.AlumnoOption>,
                Void
        >() {

            @Override
            protected List<JustificacionModel.AlumnoOption>
                    doInBackground() throws Exception {

                return controller.listarAlumnos();
            }

            @Override
            protected void done() {

                try {

                    List<JustificacionModel.AlumnoOption> alumnos =
                            get();

                    actualizandoAlumno = true;

                    cmbAlumno.removeAllItems();

                    for (JustificacionModel.AlumnoOption alumno
                            : alumnos) {

                        cmbAlumno.addItem(alumno);
                    }

                    actualizandoAlumno = false;

                    if (alumnos.isEmpty()) {

                        cmbClase.removeAllItems();

                    } else {

                        cargarClasesDelAlumno();
                    }

                } catch (Exception ex) {

                    actualizandoAlumno = false;

                    mostrarError(
                            "No fue posible cargar los alumnos.",
                            ex
                    );
                }
            }

        }.execute();
    }

    // --------------------------------------------------
    // CARGAR CLASES EN SEGUNDO PLANO
    // --------------------------------------------------

    private void cargarClasesDelAlumno() {

        JustificacionModel.AlumnoOption alumno =
                (JustificacionModel.AlumnoOption)
                cmbAlumno.getSelectedItem();

        cmbClase.removeAllItems();

        if (alumno == null) {
            return;
        }

        new SwingWorker<
                List<JustificacionModel.ClaseOption>,
                Void
        >() {

            @Override
            protected List<JustificacionModel.ClaseOption>
                    doInBackground() throws Exception {

                return controller.listarClasesDeAlumno(
                        alumno.getId()
                );
            }

            @Override
            protected void done() {

                try {

                    List<JustificacionModel.ClaseOption> clases =
                            get();

                    cmbClase.removeAllItems();

                    for (JustificacionModel.ClaseOption clase
                            : clases) {

                        cmbClase.addItem(clase);
                    }

                    if (clases.isEmpty()) {

                        JOptionPane.showMessageDialog(
                                JustificarFaltaJD.this,
                                "El alumno seleccionado no tiene clases activas.",
                                "Sin clases disponibles",
                                JOptionPane.INFORMATION_MESSAGE
                        );
                    }

                } catch (Exception ex) {

                    mostrarError(
                            "No fue posible cargar las clases del alumno.",
                            ex
                    );
                }
            }

        }.execute();
    }

    // --------------------------------------------------
    // REGISTRAR JUSTIFICACION
    // --------------------------------------------------

    private void registrarJustificacion() {

        JustificacionModel.AlumnoOption alumno =
                (JustificacionModel.AlumnoOption)
                cmbAlumno.getSelectedItem();

        JustificacionModel.ClaseOption clase =
                (JustificacionModel.ClaseOption)
                cmbClase.getSelectedItem();

        if (alumno == null || clase == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Selecciona un alumno que tenga una clase activa.",
                    "Datos incompletos",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        try {

            // Convertir la fecha seleccionada a LocalDate
            LocalDate fecha = ((Date) spnFecha.getValue())
                    .toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate();

            boolean registrado = controller.registrar(
                    alumno.getId(),
                    clase.getId(),
                    fecha,
                    txtMotivo.getText()
            );

            if (registrado) {

                JOptionPane.showMessageDialog(
                        this,
                        "La justificacion se registro correctamente.",
                        "Registro exitoso",
                        JOptionPane.INFORMATION_MESSAGE
                );

                // Limpiar formulario
                spnFecha.setValue(new Date());
                txtMotivo.setText("");

                cargarJustificaciones();
            }

        } catch (IllegalArgumentException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Revisa los datos",
                    JOptionPane.WARNING_MESSAGE
            );

        } catch (SQLException ex) {

            mostrarError(
                    "No fue posible registrar la justificacion.",
                    ex
            );
        }
    }

    // --------------------------------------------------
    // CONSULTAR JUSTIFICACIONES EN SEGUNDO PLANO
    // --------------------------------------------------

    private void cargarJustificaciones() {

        new SwingWorker<List<Object[]>, Void>() {

            @Override
            protected List<Object[]> doInBackground()
                    throws Exception {

                return controller.listarJustificaciones();
            }

            @Override
            protected void done() {

                try {

                    List<Object[]> filas = get();

                    tablaModel.setRowCount(0);

                    for (Object[] fila : filas) {
                        tablaModel.addRow(fila);
                    }

                } catch (Exception ex) {

                    mostrarError(
                            "No fue posible consultar las justificaciones.",
                            ex
                    );
                }
            }

        }.execute();
    }

    // --------------------------------------------------
    // APROBAR O RECHAZAR JUSTIFICACIONES
    // --------------------------------------------------

    private void cambiarEstado(boolean aprobar) {

        int fila = tabla.getSelectedRow();

        if (fila < 0) {

            JOptionPane.showMessageDialog(
                    this,
                    "Selecciona una justificacion de la tabla.",
                    "Sin seleccion",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        int filaModelo =
                tabla.convertRowIndexToModel(fila);

        int id = (int) tablaModel.getValueAt(
                filaModelo,
                0
        );

        String estado = String.valueOf(
                tablaModel.getValueAt(filaModelo, 6)
        );

        if (!"Pendiente".equals(estado)) {

            JOptionPane.showMessageDialog(
                    this,
                    "Solo se pueden aprobar o rechazar solicitudes pendientes.",
                    "Solicitud ya resuelta",
                    JOptionPane.INFORMATION_MESSAGE
            );

            return;
        }

        String accion = aprobar
                ? "aprobar"
                : "rechazar";

        int confirmacion = JOptionPane.showConfirmDialog(
                this,
                "¿Deseas " + accion
                + " esta justificacion?",
                "Confirmar accion",
                JOptionPane.YES_NO_OPTION
        );

        if (confirmacion != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            boolean actualizado = aprobar
                    ? controller.aprobar(id)
                    : controller.rechazar(id);

            if (actualizado) {

                JOptionPane.showMessageDialog(
                        this,
                        "La solicitud fue "
                        + (aprobar
                                ? "aprobada."
                                : "rechazada."),
                        "Operacion completada",
                        JOptionPane.INFORMATION_MESSAGE
                );

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "La solicitud ya no esta pendiente o fue modificada.",
                        "No se pudo actualizar",
                        JOptionPane.WARNING_MESSAGE
                );
            }

            cargarJustificaciones();

        } catch (SQLException ex) {

            mostrarError(
                    "No fue posible actualizar el estado.",
                    ex
            );
        }
    }

    // --------------------------------------------------
    // MENSAJES DE ERROR
    // --------------------------------------------------

    private void mostrarError(
            String mensaje,
            Exception ex
    ) {

        JOptionPane.showMessageDialog(
                this,
                mensaje + "\nDetalle: " + ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
