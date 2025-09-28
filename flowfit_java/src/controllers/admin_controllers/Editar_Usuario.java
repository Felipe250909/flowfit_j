package controllers;

import models.Administrador;
import models.Conexion;
import models.Usuario;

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

@WebServlet("/EditarUsuario")
public class Editar_Usuario extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        // Verificar sesión y perfil
        if (session == null || session.getAttribute("id") == null 
                || !"Administrador".equals(session.getAttribute("perfil"))) {
            response.sendRedirect(request.getContextPath() + "/views/Inicio/inicio.html");
            return;
        }

        // Capturar parámetros del formulario
        String id = request.getParameter("id");
        String nombre = request.getParameter("nombre");
        String correo = request.getParameter("correo");
        String telefono = request.getParameter("telefono");
        String perfil = request.getParameter("perfil_usuario");
        String estado = request.getParameter("estado");
        String documento = request.getParameter("numero_documento");

        Administrador admin = new Administrador();
        Usuario usuarioActual = admin.buscarPorId(id);

        if (usuarioActual == null) {
            response.setContentType("text/html;charset=UTF-8");
            response.getWriter().println("<script>alert('Usuario no encontrado');"
                    + "window.location.href='" + request.getContextPath() + "/views/administrador/editar_usuarios.jsp';</script>");
            return;
        }

        // Validar que no se cambie estado/perfil del Administrador
        if ("Administrador".equals(usuarioActual.getPerfilUsuario())) {
            if ("P".equals(estado) || "R".equals(estado)) {
                response.getWriter().println("<script>alert('Mano que estas haciendo?');"
                        + "window.location.href='" + request.getContextPath() + "/views/administrador/editar_usuarios.jsp';</script>");
                return;
            }

            if (!"Administrador".equalsIgnoreCase(perfil.trim())) {
                response.getWriter().println("<script>alert('Mano que estas haciendo?');"
                        + "window.location.href='" + request.getContextPath() + "/views/administrador/editar_usuarios.jsp';</script>");
                return;
            }
        }

        // Ejecutar actualización
        String sql = "UPDATE usuario SET numero_documento = ?, nombre = ?, correo = ?, telefono = ?, perfil_usuario = ?, estado = ? WHERE id = ?";

        try (Connection conn = Conexion.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, documento);
            stmt.setString(2, nombre);
            stmt.setString(3, correo);
            stmt.setString(4, telefono);
            stmt.setString(5, perfil);
            stmt.setString(6, estado);
            stmt.setString(7, id);

            stmt.executeUpdate();

            response.getWriter().println("<script>alert('Usuario actualizado correctamente');"
                    + "window.location.href='" + request.getContextPath() + "/views/administrador/editar_usuarios.jsp';</script>");

        } catch (SQLException e) {
            response.getWriter().println("<script>alert('Error al actualizar: " + e.getMessage() + "');"
                    + "window.location.href='" + request.getContextPath() + "/views/administrador/editar_usuarios.jsp';</script>");
        }
    }
}
