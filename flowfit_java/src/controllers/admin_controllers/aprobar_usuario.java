package controllers;

import models.Administrador;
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

@WebServlet("/AprobarUsuario")
public class Aprobar_usuario extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        HttpSession session = request.getSession(false); // no crear si no existe

        // Verificar sesión
        String adminId = (session != null) ? (String) session.getAttribute("id") : null;

        if (adminId == null) {
            // No hay sesión → redirigir con mensaje
            response.setContentType("text/html;charset=UTF-8");
            response.getWriter().println("<script>alert('Sesión de administrador no iniciada.');"
                    + "window.location.href='" + request.getContextPath() + "/views/Inicio/inicio.html';</script>");
            return;
        }

        String usuarioId = request.getParameter("id");

        if (usuarioId == null || usuarioId.isEmpty()) {
            response.setContentType("text/html;charset=UTF-8");
            response.getWriter().println("<script>alert('ID de usuario no válido.');"
                    + "window.location.href='" + request.getContextPath() + "/views/administrador/usuarios_pendientes.jsp';</script>");
            return;
        }

        // Aprobar al usuario
        Administrador admin = new Administrador();
        admin.aprobar(usuarioId);

        // Registrar en la tabla registro_aprobaciones
        try (Connection conn = Conexion.getConnection()) {
            String sql = "INSERT INTO registro_aprobaciones (usuario_id, admin_id, accion) VALUES (?, ?, 'Aprobado')";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setString(1, usuarioId);
                stmt.setString(2, adminId);
                stmt.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace(); // log al servidor
        }

        // Confirmar al usuario
        response.setContentType("text/html;charset=UTF-8");
        response.getWriter().println("<script>alert('Usuario aprobado exitosamente.');"
                + "window.location.href='" + request.getContextPath() + "/views/administrador/usuarios_pendientes.jsp';</script>");
    }
}
