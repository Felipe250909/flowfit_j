package controllers;

import models.Administrador;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet("/ActualizarUsuario")
public class Actualizar_usuario extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        // Recuperar parámetros del formulario
        String id = request.getParameter("id");
        String numeroDocumento = request.getParameter("numero_documento") != null 
                ? request.getParameter("numero_documento") : "";
        String nombre = request.getParameter("nombre");
        String telefono = request.getParameter("telefono");
        String correo = request.getParameter("correo");
        String perfilUsuario = request.getParameter("perfil_usuario");
        String estado = request.getParameter("estado");

        // Llamar al modelo
        Administrador admin = new Administrador();
        admin.actualizar(id, numeroDocumento, nombre, telefono, correo, perfilUsuario, estado);

        // Redirigir a la vista
        response.sendRedirect(request.getContextPath() + "/views/administrador/usuarios_pendientes.jsp");
    }
}
