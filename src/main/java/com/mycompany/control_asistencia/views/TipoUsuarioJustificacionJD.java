package com.mycompany.control_asistencia.views;

import com.mycompany.control_asistencia.models.SesionUsuario;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Selector compatible con el modulo; el destino se determina por la sesion. */
public class TipoUsuarioJustificacionJD extends JDialog {
    private static final Color FONDO = new Color(44, 45, 50);
    private static final Color PANEL = new Color(54, 55, 62);
    private static final Color AZUL = new Color(88, 101, 242);
    private static final Color BLANCO = Color.WHITE;

    private final SesionUsuario sesion;

    public TipoUsuarioJustificacionJD(JFrame parent, boolean modal) {
        super(parent, modal);
        sesion = SesionUsuario.requerirActual();
        setTitle("Justificaciones");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(470, 260);
        setResizable(false);
        setLocationRelativeTo(parent);
        construir(parent);
    }

    private void construir(JFrame parent) {
        JPanel fondo = new JPanel(new BorderLayout(12, 18));
        fondo.setBackground(FONDO);
        fondo.setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JLabel titulo = new JLabel("JUSTIFICACION DE FALTAS", JLabel.CENTER);
        titulo.setFont(new Font("Bahnschrift", Font.BOLD, 22));
        titulo.setForeground(BLANCO);
        JLabel pregunta = new JLabel(sesion.esAlumno()
                ? "Consulta tus clases y envía una solicitud."
                : "Revisa solicitudes o registra una para un alumno.", JLabel.CENTER);
        pregunta.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        pregunta.setForeground(new Color(210, 210, 215));

        JButton continuar = boton(sesion.esAlumno()
                ? "Continuar como alumno" : "Continuar como maestro");
        continuar.addActionListener(e -> {
            dispose();
            if (sesion.esAlumno()) {
                new EnviarJustificacionJD(parent, true).setVisible(true);
            } else {
                new GestionJustificacionesJD(parent, true).setVisible(true);
            }
        });

        JPanel centro = new JPanel(new BorderLayout(8, 18));
        centro.setBackground(PANEL);
        centro.setBorder(BorderFactory.createEmptyBorder(22, 18, 22, 18));
        centro.add(pregunta, BorderLayout.NORTH);
        centro.add(continuar, BorderLayout.CENTER);
        fondo.add(titulo, BorderLayout.NORTH);
        fondo.add(centro, BorderLayout.CENTER);
        setContentPane(fondo);
    }

    private JButton boton(String texto) {
        JButton b = new JButton(texto);
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setForeground(BLANCO);
        b.setBackground(AZUL);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(13, 10, 13, 10));
        b.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
        return b;
    }
}
