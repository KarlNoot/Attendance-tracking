package com.mycompany.control_asistencia.mx.pitalla.controldeasistencia.entities;

import java.util.List;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;


public class CarreraController {

    private CarreraModel carreraModel;

    // Constructor para inicializar el modelo
    public CarreraController() {
        this.carreraModel = new CarreraModel();
    }

    public void llenarTabla(JTable tabla) {
        List<Carrera> carreras = this.carreraModel.listar();

        DefaultTableModel datosTabla = new DefaultTableModel();
        datosTabla.addColumn("ID");
        datosTabla.addColumn("Nombre");
        datosTabla.addColumn("Campus");
        datosTabla.addColumn("Telefono");

        if (carreras != null) {
            for (Carrera c : carreras) {
                datosTabla.addRow(new Object[]{
                    c.getId(),
                    c.getNombre(),
                    c.getCampus(),
                    c.getTelefono()
                });
            }
        }

        tabla.setModel(datosTabla);
    }
    
    public boolean insertar(Carrera carrera) {
        return carreraModel.insertar(carrera);
    }

    public boolean eliminar(int id) {
        return carreraModel.eliminar(id);
    }
}


