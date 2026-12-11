package com.mycompany.control_asistencia.views;

import com.mycompany.control_asistencia.controllers.JustificacionController;
import com.mycompany.control_asistencia.entities.RolUsuario;
import com.mycompany.control_asistencia.models.JustificacionModel;
import com.mycompany.control_asistencia.models.SesionUsuario;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTextArea;
import javax.swing.SwingWorker;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import javax.swing.SpinnerDateModel;

/**
 * Formulario de justificacion: el alumno envia en su nombre; el maestro puede
 * seleccionar una clase propia y uno de sus alumnos con inscripcion activa.
 */
public class EnviarJustificacionJD extends JDialog {
    private static final Color FONDO = new Color(44, 45, 50);
    private static final Color PANEL = new Color(54, 55, 62);
    private static final Color AZUL = new Color(88, 101, 242);
    private static final Color BLANCO = Color.WHITE;

    private final JustificacionController controller = new JustificacionController();
    private final SesionUsuario sesion;
    private final JComboBox<JustificacionModel.ClaseOption> cmbClase = new JComboBox<>();
    private final JComboBox<JustificacionModel.AlumnoOption> cmbAlumno = new JComboBox<>();
    private final JLabel lblAlumno = label("Alumno");
    private final JLabel lblIdentidad = label("Cuenta: consultando identidad...");
    private final JSpinner fecha = new JSpinner(new SpinnerDateModel(
            new Date(), null, new Date(), Calendar.DAY_OF_MONTH));
    private final JTextArea motivo = new JTextArea(5, 25);
    private final JButton enviar = boton("Enviar solicitud");
    private final DefaultTableModel historialModelo = new DefaultTableModel(
            new Object[]{"ID", "Matricula", "Alumno", "Materia", "Fecha", "Motivo", "Estado"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable historial = new JTable(historialModelo);
    private boolean cargandoCombos;

    public EnviarJustificacionJD(JFrame parent, boolean modal) {
        super(parent, modal);
        this.sesion = SesionUsuario.requerirActual();
        setTitle(sesion.esMaestro()
                ? "Registrar justificacion para alumno"
                : "Enviar justificacion");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(sesion.esAlumno() ? 900 : 650, sesion.esAlumno() ? 760 : 560);
        setMinimumSize(new Dimension(sesion.esAlumno() ? 760 : 570,
                sesion.esAlumno() ? 650 : 500));
        setLocationRelativeTo(parent);
        construir();
        configurarFlujoPorRol();
    }

    private void construir() {
        JPanel root = new JPanel(new BorderLayout(12, 15));
        root.setBackground(FONDO);
        root.setBorder(BorderFactory.createEmptyBorder(20, 24, 20, 24));

        JLabel titulo = new JLabel(sesion.esMaestro()
                ? "REGISTRAR JUSTIFICACION"
                : "ENVIAR JUSTIFICACION");
        titulo.setFont(new Font("Bahnschrift", Font.BOLD, 23));
        titulo.setForeground(BLANCO);
        JLabel subtitulo = new JLabel(sesion.esMaestro()
                ? "Sesion: " + sesion.getNombre()
                  + ". Solo puedes registrar solicitudes para tus alumnos activos."
                : "Sesion: " + sesion.getNombre()
                  + ". Completa los datos de tu falta para enviar la solicitud.");
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitulo.setForeground(new Color(205, 205, 210));
        JPanel encabezado = new JPanel(new GridLayout(2, 1, 0, 4));
        encabezado.setOpaque(false);
        encabezado.add(titulo);
        encabezado.add(subtitulo);
        JPanel cabecera = new JPanel(new BorderLayout(0, 8));
        cabecera.setOpaque(false);
        cabecera.add(encabezado, BorderLayout.CENTER);
        if (sesion.esAlumno()) {
            cabecera.add(lblIdentidad, BorderLayout.SOUTH);
        }
        root.add(cabecera, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(PANEL);
        form.setBorder(BorderFactory.createEmptyBorder(22, 22, 22, 22));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8, 7, 8, 7);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;
        addField(form, g, label("Materia / clase"), cmbClase, 0);
        addField(form, g, lblAlumno, cmbAlumno, 2);
        fecha.setEditor(new JSpinner.DateEditor(fecha, "dd/MM/yyyy"));
        addField(form, g, label("Fecha de la falta"), fecha, 4);
        JLabel lm = label("Motivo");
        g.gridx = 0;
        g.gridy = 6;
        g.gridwidth = 2;
        form.add(lm, g);
        motivo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        motivo.setLineWrap(true);
        motivo.setWrapStyleWord(true);
        motivo.setBorder(BorderFactory.createEmptyBorder(8, 9, 8, 9));
        JScrollPane scroll = new JScrollPane(motivo);
        scroll.setPreferredSize(new Dimension(450, 115));
        g.gridy = 7;
        g.fill = GridBagConstraints.BOTH;
        g.weighty = 1;
        form.add(scroll, g);
        JPanel contenido = new JPanel(new BorderLayout(10, 10));
        contenido.setOpaque(false);
        contenido.add(form, BorderLayout.NORTH);
        if (sesion.esAlumno()) {
            configurarTablaHistorial();
            contenido.add(new JScrollPane(historial), BorderLayout.CENTER);
        }
        root.add(contenido, BorderLayout.CENTER);

        JButton cerrar = boton("Cerrar");
        JButton actualizar = boton("Actualizar historial");
        actualizar.setVisible(sesion.esAlumno());
        actualizar.addActionListener(e -> cargarSolicitudes());
        enviar.addActionListener(e -> registrar());
        cerrar.addActionListener(e -> dispose());
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        acciones.setOpaque(false);
        acciones.add(actualizar);
        acciones.add(cerrar);
        acciones.add(enviar);
        root.add(acciones, BorderLayout.SOUTH);
        setContentPane(root);
    }

    private void configurarFlujoPorRol() {
        cmbClase.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cmbAlumno.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cmbClase.setPreferredSize(new Dimension(300, 32));
        cmbAlumno.setPreferredSize(new Dimension(300, 32));
        if (sesion.esAlumno()) {
            lblAlumno.setVisible(false);
            cmbAlumno.setVisible(false);
            cargarIdentidadAlumno();
            cargarClasesAlumno();
            cargarSolicitudes();
        } else {
            cmbClase.addActionListener(e -> {
                if (!cargandoCombos) {
                    cargarAlumnosDeClase();
                }
            });
            cargarClasesMaestro();
        }
    }

    private void addField(JPanel panel, GridBagConstraints g, JLabel texto,
                          java.awt.Component componente, int y) {
        g.gridx = 0;
        g.gridy = y;
        g.gridwidth = 2;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        panel.add(texto, g);
        g.gridy = y + 1;
        panel.add(componente, g);
    }

    private static JLabel label(String texto) {
        JLabel l = new JLabel(texto);
        l.setForeground(BLANCO);
        l.setFont(new Font("Segoe UI", Font.BOLD, 12));
        return l;
    }

    private static JButton boton(String texto) {
        JButton b = new JButton(texto);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setForeground(BLANCO);
        b.setBackground(AZUL);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));
        return b;
    }

    private void cargarIdentidadAlumno() {
        ejecutarCarga(controller::buscarMiIdentidad, alumno -> {
            if (alumno == null) {
                lblIdentidad.setText("No se encontro la identidad de la cuenta.");
            } else {
                lblIdentidad.setText("Cuenta autenticada: " + alumno.getMatricula()
                        + " - " + alumno.getNombre());
            }
        }, "No fue posible consultar la identidad del alumno.");
    }

    private void cargarClasesAlumno() {
        ejecutarCarga(() -> controller.listarClasesDeAlumno(sesion.getId()), clases -> {
            reemplazarClases(clases);
            if (clases.isEmpty()) {
                informar("No tienes clases activas para seleccionar.");
            }
        }, "No fue posible cargar tus clases.");
    }

    private void cargarClasesMaestro() {
        ejecutarCarga(controller::listarClasesDeMaestro, clases -> {
            reemplazarClases(clases);
            if (clases.isEmpty()) {
                informar("No tienes clases asignadas.");
            } else {
                cargarAlumnosDeClase();
            }
        }, "No fue posible cargar tus clases.");
    }

    private void cargarAlumnosDeClase() {
        JustificacionModel.ClaseOption clase =
                (JustificacionModel.ClaseOption) cmbClase.getSelectedItem();
        cargarAlumnosDeClase(clase);
    }

    private void cargarAlumnosDeClase(JustificacionModel.ClaseOption clase) {
        cargandoCombos = true;
        cmbAlumno.removeAllItems();
        cargandoCombos = false;
        if (clase == null || sesion.esAlumno()) {
            return;
        }
        ejecutarCarga(() -> controller.listarAlumnosDeClase(clase.getId()), alumnos -> {
            if (cmbClase.getSelectedItem() != clase) {
                return; // descarta respuestas atrasadas al cambiar el combo
            }
            cmbAlumno.removeAllItems();
            for (JustificacionModel.AlumnoOption alumno : alumnos) {
                cmbAlumno.addItem(alumno);
            }
            if (alumnos.isEmpty()) {
                informar("La clase no tiene alumnos con inscripcion activa.");
            }
        }, "No fue posible cargar los alumnos de la clase.");
    }

    private void reemplazarClases(List<JustificacionModel.ClaseOption> clases) {
        cargandoCombos = true;
        cmbClase.removeAllItems();
        for (JustificacionModel.ClaseOption clase : clases) {
            cmbClase.addItem(clase);
        }
        cargandoCombos = false;
    }

    private <T> void ejecutarCarga(Carga<T> carga, AlCompletar<T> completar,
                                   String mensajeError) {
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return carga.ejecutar();
            }

            @Override
            protected void done() {
                try {
                    completar.aceptar(get());
                } catch (Exception ex) {
                    mostrarError(mensajeError, ex);
                } finally {
                    setCursor(Cursor.getDefaultCursor());
                }
            }
        }.execute();
    }

    private void registrar() {
        JustificacionModel.ClaseOption clase =
                (JustificacionModel.ClaseOption) cmbClase.getSelectedItem();
        JustificacionModel.AlumnoOption alumno = sesion.esAlumno()
                ? null : (JustificacionModel.AlumnoOption) cmbAlumno.getSelectedItem();
        int alumnoId = sesion.esAlumno()
                ? sesion.getId() : alumno == null ? 0 : alumno.getId();
        if (clase == null || alumnoId <= 0) {
            JOptionPane.showMessageDialog(this,
                    "Selecciona una clase y un alumno valido.");
            return;
        }
        LocalDate dia = ((Date) fecha.getValue()).toInstant()
                .atZone(ZoneId.of("America/Hermosillo")).toLocalDate();
        String texto = motivo.getText();
        enviar.setEnabled(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                return controller.registrar(alumnoId, clase.getId(), dia, texto);
            }

            @Override
            protected void done() {
                try {
                    if (get()) {
                        JOptionPane.showMessageDialog(EnviarJustificacionJD.this,
                                "La justificacion se registro correctamente.");
                        motivo.setText("");
                        if (sesion.esAlumno()) {
                            cargarSolicitudes();
                        }
                    }
                } catch (Exception ex) {
                    mostrarError("No fue posible registrar la justificacion.", ex);
                } finally {
                    enviar.setEnabled(true);
                    setCursor(Cursor.getDefaultCursor());
                }
            }
        }.execute();
    }

    private void configurarTablaHistorial() {
        historial.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        historial.setRowHeight(26);
        historial.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        historial.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        historial.setBackground(new Color(245, 245, 247));
        historial.setForeground(new Color(39, 40, 47));
        historial.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        historial.getTableHeader().setBackground(PANEL);
        historial.getTableHeader().setForeground(BLANCO);
        int[] widths = {45, 90, 145, 140, 90, 300, 90};
        for (int i = 0; i < widths.length; i++) {
            historial.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
    }

    private void cargarSolicitudes() {
        ejecutarCarga(controller::listarJustificaciones, filas -> {
            historialModelo.setRowCount(0);
            for (Object[] fila : filas) {
                historialModelo.addRow(fila);
            }
        }, "No fue posible cargar tus solicitudes.");
    }

    private void informar(String texto) {
        JOptionPane.showMessageDialog(this, texto, "Informacion",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void mostrarError(String mensaje, Exception ex) {
        Throwable causa = ex.getCause() == null ? ex : ex.getCause();
        String detalle = causa.getMessage() == null
                ? causa.getClass().getSimpleName() : causa.getMessage();
        JOptionPane.showMessageDialog(this, mensaje + "\n" + detalle,
                "Error", JOptionPane.ERROR_MESSAGE);
    }

    @FunctionalInterface
    private interface Carga<T> {
        T ejecutar() throws Exception;
    }

    @FunctionalInterface
    private interface AlCompletar<T> {
        void aceptar(T resultado);
    }
}
