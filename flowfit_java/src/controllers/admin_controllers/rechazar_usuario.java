package controllers;

import models.Conexion;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

@WebServlet("/RechazarUsuario")
public class Rechazar_Usuario extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        String adminId = (session != null) ? (String) session.getAttribute("id") : null;

        if (adminId == null) {
            response.setContentType("text/html;charset=UTF-8");
            response.getWriter().println("<script>alert('Sesión de administrador no iniciada.');"
                    + "window.location.href='" + request.getContextPath() + "/views/Inicio/inicio.html';</script>");
            return;
        }

        String usuarioId = request.getParameter("id");

        if (usuarioId == null || usuarioId.isEmpty()) {
            response.getWriter().println("<script>alert('ID de usuario no válido.');"
                    + "window.location.href='" + request.getContextPath() + "/views/administrador/usuarios_pendientes.jsp';</script>");
            return;
        }

        // Rechazar usuario (cambiar estado)
        try (Connection conn = Conexion.getConnection()) {
            String sql = "UPDATE usuario SET estado = 'R' WHERE id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, usuarioId);
                stmt.executeUpdate();
            }

            // Registrar en historial
            sql = "INSERT INTO registro_aprobaciones (usuario_id, admin_id, accion) VALUES (?, ?, 'Rechazado')";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, usuarioId);
                stmt.setString(2, adminId);
                stmt.executeUpdate();
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        // Confirmar al usuario
        response.setContentType("text/html;charset=UTF-8");
        response.getWriter().println("<script>alert('Usuario rechazado correctamente.');"
                + "window.location.href='" + request.getContextPath() + "/views/administrador/usuarios_pendientes.jsp';</script>");
    }
}
