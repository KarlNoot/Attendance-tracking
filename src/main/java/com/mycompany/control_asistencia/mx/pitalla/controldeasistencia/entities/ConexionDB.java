//clase Conexion  dentro de  carpeta models

 
package com.mycompany.control_asistencia.mx.pitalla.controldeasistencia.entities;
 
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import java.sql.Connection;
import java.sql.SQLException;

public class ConexionDB {

    private static final HikariDataSource dataSource;

    static {
        HikariConfig config = new HikariConfig();
        // Si tu BD está en un servidor remoto, cambia "localhost:3306" por la IP/host y puerto correspondientes
       // config.setJdbcUrl("jdbc:mysql:/46.225.62.138:3306/pitalla-itson?useSSL=false&serverTimezone=America/Hermosillo");
       // config.setUsername("pitalla-itson");
        //config.setPassword("Canica09.");
       
        config.setJdbcUrl("jdbc:mysql://46.225.62.138:3306/pitalla-itson?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Hermosillo");
        config.setUsername("pitalla-itson");
        config.setPassword("Canica09.");
       
        config.setMaximumPoolSize(10);
        config.setMinimumIdle(2);
       
        dataSource = new HikariDataSource(config);
    }

    public static Connection getConnection() throws SQLException {
        return dataSource.getConnection();
    }
}

    

