package com.mycompany.control_asistencia.views;

import com.mycompany.control_asistencia.controllers.JustificacionController;
import com.mycompany.control_asistencia.models.JustificacionModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import javax.swing.*;

/** Formulario para que un alumno envie una justificacion. */
public class EnviarJustificacionJD extends JDialog {
    private static final Color FONDO = new Color(44,45,50);
    private static final Color PANEL = new Color(54,55,62);
    private static final Color AZUL = new Color(88,101,242);
    private static final Color BLANCO = Color.WHITE;
    private final JustificacionController controller = new JustificacionController();
    private final JComboBox<JustificacionModel.AlumnoOption> cmbAlumno = new JComboBox<>();
    private final JComboBox<JustificacionModel.ClaseOption> cmbClase = new JComboBox<>();
    private final JSpinner fecha = new JSpinner(new SpinnerDateModel(new Date(), null, new Date(), Calendar.DAY_OF_MONTH));
    private final JTextArea motivo = new JTextArea(5,25);
    private boolean cargandoAlumno;

    public EnviarJustificacionJD(JFrame parent, boolean modal) {
        super(parent, modal);
        setTitle("Enviar justificacion");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(650,560);
        setMinimumSize(new Dimension(570,500));
        setLocationRelativeTo(parent);
        construir();
        cargarAlumnos();
        cmbAlumno.addActionListener(e -> { if (!cargandoAlumno) cargarClases(); });
    }

    private void construir() {
        JPanel root = new JPanel(new BorderLayout(12,15));
        root.setBackground(FONDO);
        root.setBorder(BorderFactory.createEmptyBorder(20,24,20,24));

        JLabel titulo = new JLabel("ENVIAR JUSTIFICACION");
        titulo.setFont(new Font("Bahnschrift",Font.BOLD,23));
        titulo.setForeground(BLANCO);
        JLabel subtitulo = new JLabel("Completa los datos de la falta para enviar tu solicitud.");
        subtitulo.setFont(new Font("Segoe UI",Font.PLAIN,12));
        subtitulo.setForeground(new Color(205,205,210));
        JPanel encabezado = new JPanel(new GridLayout(2,1,0,4));
        encabezado.setOpaque(false);
        encabezado.add(titulo); encabezado.add(subtitulo);
        root.add(encabezado,BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(PANEL);
        form.setBorder(BorderFactory.createEmptyBorder(22,22,22,22));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8,7,8,7);
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;
        int y=0;
        addField(form,g,"Alumno",cmbAlumno,y++);
        addField(form,g,"Materia / clase",cmbClase,y++);
        fecha.setEditor(new JSpinner.DateEditor(fecha,"dd/MM/yyyy"));
        addField(form,g,"Fecha de la falta",fecha,y++);
        JLabel lm = label("Motivo");
        g.gridx=0; g.gridy=y; g.gridwidth=2; g.weightx=1;
        form.add(lm,g);
        motivo.setFont(new Font("Segoe UI",Font.PLAIN,13));
        motivo.setLineWrap(true); motivo.setWrapStyleWord(true);
        motivo.setBorder(BorderFactory.createEmptyBorder(8,9,8,9));
        JScrollPane scroll = new JScrollPane(motivo);
        scroll.setPreferredSize(new Dimension(450,115));
        g.gridy=y+1; g.fill=GridBagConstraints.BOTH; g.weighty=1;
        form.add(scroll,g);
        root.add(form,BorderLayout.CENTER);

        JButton enviar = boton("Enviar solicitud");
        JButton cerrar = boton("Cerrar");
        enviar.addActionListener(e -> registrar());
        cerrar.addActionListener(e -> dispose());
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT,10,0));
        acciones.setOpaque(false); acciones.add(cerrar); acciones.add(enviar);
        root.add(acciones,BorderLayout.SOUTH);
        setContentPane(root);
    }

    private void addField(JPanel p, GridBagConstraints g, String texto, JComponent c, int y) {
        g.gridx=0; g.gridy=y; g.gridwidth=2; g.weightx=1; g.fill=GridBagConstraints.HORIZONTAL;
        p.add(label(texto),g);
        if (c instanceof JComboBox) {
            c.setFont(new Font("Segoe UI",Font.PLAIN,13));
            c.setPreferredSize(new Dimension(300,32));
        }
        g.gridy=y+1;
        p.add(c,g);
    }

    private JLabel label(String t) {
        JLabel l=new JLabel(t); l.setForeground(BLANCO);
        l.setFont(new Font("Segoe UI",Font.BOLD,12)); return l;
    }

    private JButton boton(String t) {
        JButton b=new JButton(t); b.setFont(new Font("Segoe UI",Font.BOLD,12));
        b.setForeground(BLANCO); b.setBackground(AZUL); b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(9,16,9,16)); return b;
    }

    private void cargarAlumnos() {
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        new SwingWorker<List<JustificacionModel.AlumnoOption>,Void>() {
            protected List<JustificacionModel.AlumnoOption> doInBackground() throws Exception {
                return controller.listarAlumnos();
            }
            protected void done() {
                try {
                    List<JustificacionModel.AlumnoOption> datos=get();
                    cargandoAlumno=true; cmbAlumno.removeAllItems();
                    for (JustificacionModel.AlumnoOption a:datos) cmbAlumno.addItem(a);
                    cargandoAlumno=false;
                    if (!datos.isEmpty()) cargarClases();
                    else JOptionPane.showMessageDialog(EnviarJustificacionJD.this,
                        "No hay alumnos disponibles.","Informacion",JOptionPane.INFORMATION_MESSAGE);
                } catch(Exception ex) { cargandoAlumno=false; error("No fue posible cargar los alumnos.",ex); }
                setCursor(Cursor.getDefaultCursor());
            }
        }.execute();
    }

    private void cargarClases() {
        JustificacionModel.AlumnoOption alumno=(JustificacionModel.AlumnoOption)cmbAlumno.getSelectedItem();
        cmbClase.removeAllItems();
        if(alumno==null) return;
        new SwingWorker<List<JustificacionModel.ClaseOption>,Void>() {
            protected List<JustificacionModel.ClaseOption> doInBackground() throws Exception {
                return controller.listarClasesDeAlumno(alumno.getId());
            }
            protected void done() {
                try {
                    for(JustificacionModel.ClaseOption c:get()) cmbClase.addItem(c);
                } catch(Exception ex) { error("No fue posible cargar las clases del alumno.",ex); }
            }
        }.execute();
    }

    private void registrar() {
        JustificacionModel.AlumnoOption a=(JustificacionModel.AlumnoOption)cmbAlumno.getSelectedItem();
        JustificacionModel.ClaseOption c=(JustificacionModel.ClaseOption)cmbClase.getSelectedItem();
        if(a==null || c==null) {
            JOptionPane.showMessageDialog(this,"Selecciona un alumno y una clase.");
            return;
        }
        LocalDate dia=((Date)fecha.getValue()).toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        String texto=motivo.getText();
        try {
            if(controller.registrar(a.getId(),c.getId(),dia,texto)) {
                JOptionPane.showMessageDialog(this,"La justificacion se envio correctamente.");
                motivo.setText("");
            }
        } catch(Exception ex) { error("No fue posible enviar la justificacion.",ex); }
    }

    private void error(String mensaje, Exception ex) {
        Throwable causa=ex.getCause()==null?ex:ex.getCause();
        JOptionPane.showMessageDialog(this,mensaje+"\n"+causa.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);
    }
}
