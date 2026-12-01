
package com.mycompany.control_asistencia.mx.pitalla.controldeasistencia.entities;

//Me falta importar "Carrera" y "Lista"!!

public class CarreraModel {
    
    private final QueryRunner runner = new QueryRunner();
    
    // Obtenemos todas las carreras de la tabla carreras
public List<Carrera> listar() {
    String sql = "SELECT * FROM carreras";
    try (Connection con = ConexionDB.getConnection()) {
        return runner.query(con, sql, new BeanListHandler<>(Carrera.class));
    } catch (SQLException e) {
        System.err.println("Error al listar carreras: " + e.getMessage());
        return null; // O Collections.emptyList() si prefieres evitar NullPointerException
    }
}
    
}


