package com.mycompany.control_asistencia.mx.pitalla.controldeasistencia.entities;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.handlers.BeanListHandler;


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