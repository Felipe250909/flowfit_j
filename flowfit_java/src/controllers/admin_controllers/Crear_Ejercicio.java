package controllers;

import models.Conexion;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;

import java.io.File;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.UUID;

@WebServlet("/CrearEjercicio")
@MultipartConfig // Necesario para manejar archivos
public class Crear_Ejercicio extends HttpServlet {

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

        String nombre = request.getParameter("nombre") != null ? request.getParameter("nombre") : "";
        String descripcion = request.getParameter("descripcion") != null ? request.getParameter("descripcion") : "";
        String imagenNombre = null;

        // Procesar archivo subido
        Part filePart = request.getPart("imagen");
        if (filePart != null && filePart.getSize() > 0) {
            String nombreOriginal = new File(filePart.getSubmittedFileName()).getName();
            imagenNombre = UUID.randomUUID().toString() + "_" + nombreOriginal;

            // Ruta destino (debes ajustarla a tu servidor real)
            String rutaDestino = getServletContext().getRealPath("/views/ejercicio_image_uploads/") 
                                + File.separator + imagenNombre;

            File destino = new File(rutaDestino);
            destino.getParentFile().mkdirs(); // Crear carpeta si no existe

            filePart.write(destino.getAbsolutePath());
        } else {
            response.setContentType("text/html;charset=UTF-8");
            response.getWriter().println("<script>alert('Debe seleccionar una imagen válida.');"
                    + "window.location.href='" + request.getContextPath() + "/views/administrador/crear_ejercicio.jsp';</script>");
            return;
        }

        // Insertar en la base de datos
        String sql = "INSERT INTO ejercicio_catalogo (nombre, descripcion, imagen, creado_por) VALUES (?, ?, ?, NULL)";

        try (Connection conn = Conexion.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, nombre);
            stmt.setString(2, descripcion);
            stmt.setString(3, imagenNombre);
            stmt.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
            response.getWriter().println("<script>alert('Error al guardar en la base de datos.');"
                    + "window.location.href='" + request.getContextPath() + "/views/administrador/crear_ejercicio.jsp';</script>");
            return;
        }

        // Confirmación al usuario
        response.setContentType("text/html;charset=UTF-8");
        response.getWriter().println("<script>alert('¡Ejercicio creado con éxito!');"
                + "window.location.href='" + request.getContextPath() + "/views/administrador/crear_ejercicio_global.jsp';</script>");
    }
}
