
package pe.edu.juegaya.dao;

import pe.edu.juegaya.config.ConexionBD;
import org.springframework.stereotype.Repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Repository
public class CatalogoDAO {

    public List<Map<String, Object>> listarDeportes() {

        List<Map<String, Object>> deportes = new ArrayList<>();
        String sql = "SELECT * FROM deporte";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Map<String, Object> deporte = new LinkedHashMap<>();
                ResultSetMetaData meta = rs.getMetaData();

                for (int i = 1; i <= meta.getColumnCount(); i++) {
                    deporte.put(meta.getColumnLabel(i), rs.getObject(i));
                }

                deportes.add(deporte);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al listar deportes: " + e.getMessage(), e);
        }

        return deportes;
    }

    public List<Map<String, Object>> listarPuestos() {

        List<Map<String, Object>> puestos = new ArrayList<>();
        String sql = "SELECT * FROM puesto";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Map<String, Object> puesto = new LinkedHashMap<>();
                ResultSetMetaData meta = rs.getMetaData();

                for (int i = 1; i <= meta.getColumnCount(); i++) {
                    puesto.put(meta.getColumnLabel(i), rs.getObject(i));
                }

                puestos.add(puesto);
            }

        } catch (SQLException e) {
            throw new RuntimeException("Error al listar puestos: " + e.getMessage(), e);
        }

        return puestos;
    }
}
