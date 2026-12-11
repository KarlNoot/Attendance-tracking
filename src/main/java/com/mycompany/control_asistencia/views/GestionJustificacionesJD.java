package com.mycompany.control_asistencia.views;

import com.mycompany.control_asistencia.controllers.JustificacionController;
import com.mycompany.control_asistencia.entities.RolUsuario;
import com.mycompany.control_asistencia.models.SesionUsuario;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/** Panel para que el profesor revise y resuelva solicitudes. */
public class GestionJustificacionesJD extends JDialog {
    private static final Color FONDO=new Color(44,45,50);
    private static final Color PANEL=new Color(54,55,62);
    private static final Color AZUL=new Color(88,101,242);
    private static final Color BLANCO=Color.WHITE;
    private final JustificacionController controller=new JustificacionController();
    private final JFrame parent;
    private final DefaultTableModel modelo=new DefaultTableModel(
        new Object[]{"ID","Matricula","Alumno","Materia","Fecha","Motivo","Estado"},0) {
        public boolean isCellEditable(int r,int c){return false;}
    };
    private final JTable tabla=new JTable(modelo);

    public GestionJustificacionesJD(JFrame parent, boolean modal) {
        super(parent,modal);
        this.parent = parent;
        SesionUsuario.requerirRol(RolUsuario.MAESTRO);
        setTitle("Gestion de justificaciones");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(1050,620);
        setMinimumSize(new Dimension(850,520));
        setLocationRelativeTo(parent);
        construir();
        cargar();
    }

    private void construir() {
        JPanel root=new JPanel(new BorderLayout(12,14));
        root.setBackground(FONDO);
        root.setBorder(BorderFactory.createEmptyBorder(20,22,20,22));
        JLabel titulo=new JLabel("GESTION DE JUSTIFICACIONES");
        titulo.setFont(new Font("Bahnschrift",Font.BOLD,23));
        titulo.setForeground(BLANCO);
        JLabel sub=new JLabel("Revisa las solicitudes de los alumnos y actualiza su estado.");
        sub.setFont(new Font("Segoe UI",Font.PLAIN,12)); sub.setForeground(new Color(205,205,210));
        JPanel head=new JPanel(new GridLayout(2,1,0,4)); head.setOpaque(false); head.add(titulo); head.add(sub);
        root.add(head,BorderLayout.NORTH);

        tabla.setFont(new Font("Segoe UI",Font.PLAIN,12));
        tabla.setRowHeight(28);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        tabla.setBackground(new Color(245,245,247));
        tabla.setForeground(new Color(39,40,47));
        tabla.getTableHeader().setFont(new Font("Segoe UI",Font.BOLD,12));
        tabla.getTableHeader().setBackground(PANEL);
        tabla.getTableHeader().setForeground(BLANCO);
        int[] widths={45,90,150,150,95,330,95};
        for(int i=0;i<widths.length;i++) tabla.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        JScrollPane scroll=new JScrollPane(tabla);
        scroll.getViewport().setBackground(Color.WHITE);
        root.add(scroll,BorderLayout.CENTER);

        JButton actualizar=boton("Actualizar");
        JButton registrar=boton("Registrar para alumno");
        JButton aprobar=boton("Aprobar");
        JButton rechazar=boton("Rechazar");
        JButton cerrar=boton("Cerrar");
        actualizar.addActionListener(e->cargar());
        registrar.addActionListener(e->{
            new EnviarJustificacionJD(parent, true).setVisible(true);
            cargar();
        });
        aprobar.addActionListener(e->cambiarEstado(true));
        rechazar.addActionListener(e->cambiarEstado(false));
        cerrar.addActionListener(e->dispose());
        JPanel actions=new JPanel(new FlowLayout(FlowLayout.RIGHT,9,0));
        actions.setOpaque(false);
        actions.add(actualizar); actions.add(registrar);
        actions.add(aprobar); actions.add(rechazar); actions.add(cerrar);
        root.add(actions,BorderLayout.SOUTH);
        setContentPane(root);
    }

    private JButton boton(String t) {
        JButton b=new JButton(t); b.setFont(new Font("Segoe UI",Font.BOLD,12));
        b.setForeground(BLANCO); b.setBackground(AZUL); b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(9,15,9,15)); return b;
    }

    private void cargar() {
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        new SwingWorker<List<Object[]>,Void>() {
            protected List<Object[]> doInBackground() throws Exception { return controller.listarJustificaciones(); }
            protected void done() {
                try {
                    modelo.setRowCount(0);
                    for(Object[] fila:get()) modelo.addRow(fila);
                } catch(Exception ex) { error("No fue posible cargar las solicitudes.",ex); }
                setCursor(Cursor.getDefaultCursor());
            }
        }.execute();
    }

    private void cambiarEstado(boolean aprobar) {
        int fila=tabla.getSelectedRow();
        if(fila<0) {
            JOptionPane.showMessageDialog(this,"Selecciona una solicitud de la tabla.");
            return;
        }
        int id=((Number)modelo.getValueAt(fila,0)).intValue();
        String estado=String.valueOf(modelo.getValueAt(fila,6));
        if(!"Pendiente".equalsIgnoreCase(estado)) {
            JOptionPane.showMessageDialog(this,"Esta solicitud ya fue atendida.");
            return;
        }
        int confirm=JOptionPane.showConfirmDialog(this,
            "¿Deseas "+(aprobar?"aprobar":"rechazar")+" esta solicitud?",
            "Confirmar accion",JOptionPane.YES_NO_OPTION);
        if(confirm!=JOptionPane.YES_OPTION) return;
        try {
            boolean ok=aprobar?controller.aprobar(id):controller.rechazar(id);
            if(ok) {
                JOptionPane.showMessageDialog(this,"La solicitud fue "+(aprobar?"aprobada":"rechazada")+".");
                cargar();
            } else JOptionPane.showMessageDialog(this,"La solicitud ya no esta pendiente.");
        } catch(Exception ex) { error("No fue posible actualizar la solicitud.",ex); }
    }

    private void error(String mensaje,Exception ex) {
        Throwable causa=ex.getCause()==null?ex:ex.getCause();
        JOptionPane.showMessageDialog(this,mensaje+"\n"+causa.getMessage(),"Error",JOptionPane.ERROR_MESSAGE);
    }
}
