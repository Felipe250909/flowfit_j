package models;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class Administrador {

    public void actualizar(String id, String numeroDocumento, String nombre, 
                           String telefono, String correo, 
                           String perfilUsuario, String estado) {
        String sql = "UPDATE usuarios SET numero_documento=?, nombre=?, telefono=?, correo=?, perfil_usuario=?, estado=? WHERE id=?";

        try (Connection conn = Conexion.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, numeroDocumento);
            stmt.setString(2, nombre);
            stmt.setString(3, telefono);
            stmt.setString(4, correo);
            stmt.setString(5, perfilUsuario);
            stmt.setString(6, estado);
            stmt.setString(7, id);

            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
