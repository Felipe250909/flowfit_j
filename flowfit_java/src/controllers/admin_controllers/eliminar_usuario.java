package controllers;

import models.Administrador;
import models.Usuario;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet("/EliminarUsuario")
public class Eliminar_Usuario extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        // Verificar sesión y rol
        if (session == null || session.getAttribute("id") == null 
                || !"Administrador".equals(session.getAttribute("perfil"))) {
            response.sendRedirect(request.getContextPath() + "/views/Inicio/inicio.html");
            return;
        }

        String id = request.getParameter("id");

        if (id == null || id.isEmpty()) {
            response.setContentType("text/html;charset=UTF-8");
            response.getWriter().println("<script>alert('ID no proporcionado');"
                    + "window.location.href='" + request.getContextPath() + "/views/administrador/editar_usuarios.jsp';</script>");
            return;
        }

        Administrador admin = new Administrador();
        Usuario usuario = admin.buscarPorId(id);

        if (usuario == null) {
            response.getWriter().println("<script>alert('Usuario no encontrado');"
                    + "window.location.href='" + request.getContextPath() + "/views/administrador/editar_usuarios.jsp';</script>");
            return;
        }

        // Evitar eliminar administradores
        if ("Administrador".equals(usuario.getPerfilUsuario())) {
            response.getWriter().println("<script>alert('Mano ni lo intentes');"
                    + "window.location.href='" + request.getContextPath() + "/views/administrador/editar_usuarios.jsp';</script>");
            return;
        }

        // Intentar eliminar
        boolean eliminado = admin.eliminar(usuario.getId());

        if (eliminado) {
            response.getWriter().println("<script>alert('Usuario eliminado correctamente');"
                    + "window.location.href='" + request.getContextPath() + "/views/administrador/editar_usuarios.jsp';</script>");
        } else {
            response.getWriter().println("<script>alert('Error al eliminar el usuario');"
                    + "window.location.href='" + request.getContextPath() + "/views/administrador/editar_usuarios.jsp';</script>");
        }
    }
}
