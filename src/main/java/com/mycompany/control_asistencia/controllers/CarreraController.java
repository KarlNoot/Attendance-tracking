package com.mycompany.control_asistencia.controllers;
 
import com.mycompany.control_asistencia.entities.Carrera;
import com.mycompany.control_asistencia.models.CarreraModel;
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




    
//obtenemos un registro por su id
public Carrera obtenerPorId(int id){
        return carreraModel.obtenerPorId(id);
    }
   
    //actualizamos la informacion de una carrera
public boolean actualizar(Carrera carrera){
        return carreraModel.actualizar(carrera);
    }

public List<Carrera>  listar(){  
       return  carreraModel.listar();
    }


}
