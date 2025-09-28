package controllers;

import models.Conexion;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

@WebServlet("/AsignarRutina")
public class Asignar_Rutina extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String accion     = request.getParameter("accion");
        String rutinaId   = request.getParameter("rutina_id");
        String usuarioId  = request.getParameter("usuario_id");
        String modo       = "modo=asignar";

        if ("eliminar".equals(request.getParameter("modo"))) {
            modo = "modo=eliminar";
        }

        if (accion == null || rutinaId == null || usuarioId == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return;
        }

        try (Connection conn = Conexion.getConnection()) {

            if ("asignar".equals(accion)) {
                // Verificar si ya existe esa asignación
                String sqlCheck = "SELECT * FROM rutina_asignada WHERE rutina_id = ? AND usuario_id = ?";
                try (PreparedStatement stmt = conn.prepareStatement(sqlCheck)) {
                    stmt.setString(1, rutinaId);
                    stmt.setString(2, usuarioId);
                    try (ResultSet rs = stmt.executeQuery()) {
                        if (rs.next()) {
                            response.sendRedirect(request.getContextPath() + "/views/entrenador/asignar_rutina.jsp?error=ya_asignada&" + modo);
                            return;
                        }
                    }
                }

                // Insertar nueva asignación
                String sqlInsert = "INSERT INTO rutina_asignada (rutina_id, usuario_id, fecha_asignacion) VALUES (?, ?, ?)";
                try (PreparedStatement stmt = conn.prepareStatement(sqlInsert)) {
                    stmt.setString(1, rutinaId);
                    stmt.setString(2, usuarioId);
                    stmt.setString(3, LocalDate.now().toString());
                    stmt.executeUpdate();
                }

                response.sendRedirect(request.getContextPath() + "/views/entrenador/asignar_rutina.jsp?success=asignada&" + modo);
                return;

            } else if ("desasignar".equals(accion)) {
                // Eliminar asignación
                String sqlDelete = "DELETE FROM rutina_asignada WHERE rutina_id = ? AND usuario_id = ?";
                try (PreparedStatement stmt = conn.prepareStatement(sqlDelete)) {
                    stmt.setString(1, rutinaId);
                    stmt.setString(2, usuarioId);
                    stmt.executeUpdate();
                }

                response.sendRedirect(request.getContextPath() + "/views/entrenador/asignar_rutina.jsp?success=desasignada&modo=eliminar");
                return;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }

        // Si no se cumplió ninguna condición
        response.sendError(HttpServletResponse.SC_BAD_REQUEST);
    }
}
