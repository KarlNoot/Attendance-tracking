package com.mycompany.control_asistencia.views;

import java.awt.*;
import javax.swing.*;

/** Selector inicial del modulo de justificaciones. */
public class TipoUsuarioJustificacionJD extends JDialog {
    private static final Color FONDO = new Color(44,45,50);
    private static final Color PANEL = new Color(54,55,62);
    private static final Color AZUL = new Color(88,101,242);
    private static final Color BLANCO = Color.WHITE;

    public TipoUsuarioJustificacionJD(JFrame parent, boolean modal) {
        super(parent, modal);
        setTitle("Justificaciones");
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(470, 300);
        setResizable(false);
        setLocationRelativeTo(parent);
        construir(parent);
    }

    private void construir(JFrame parent) {
        JPanel fondo = new JPanel(new BorderLayout(12,18));
        fondo.setBackground(FONDO);
        fondo.setBorder(BorderFactory.createEmptyBorder(24,28,24,28));

        JLabel titulo = new JLabel("JUSTIFICACION DE FALTAS", SwingConstants.CENTER);
        titulo.setFont(new Font("Bahnschrift", Font.BOLD, 22));
        titulo.setForeground(BLANCO);

        JLabel pregunta = new JLabel("¿Como deseas ingresar?", SwingConstants.CENTER);
        pregunta.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        pregunta.setForeground(new Color(210,210,215));

        JPanel opciones = new JPanel(new GridLayout(1,2,14,0));
        opciones.setOpaque(false);
        JButton alumno = boton("Soy alumno");
        JButton profesor = boton("Soy profesor");
        alumno.addActionListener(e -> {
            dispose();
            new EnviarJustificacionJD(parent, true).setVisible(true);
        });
        profesor.addActionListener(e -> {
            dispose();
            new GestionJustificacionesJD(parent, true).setVisible(true);
        });
        opciones.add(alumno);
        opciones.add(profesor);

        JPanel centro = new JPanel(new BorderLayout(8,18));
        centro.setBackground(PANEL);
        centro.setBorder(BorderFactory.createEmptyBorder(22,18,22,18));
        centro.add(pregunta, BorderLayout.NORTH);
        centro.add(opciones, BorderLayout.CENTER);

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
        b.setBorder(BorderFactory.createEmptyBorder(13,10,13,10));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }
}
