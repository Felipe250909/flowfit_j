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

@WebServlet("/CrearEjercicio")
@MultipartConfig // necesario para manejar archivos
public class Crear_Ejercicio extends HttpServlet {

    private static final String UPLOAD_DIR = "views/ejercicio_image_uploads/user_uploads";

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        // Validar sesión y rol
        if (session == null || session.getAttribute("id") == null ||
                !"Entrenador".equals(session.getAttribute("perfil"))) {
            response.sendRedirect(request.getContextPath() + "/views/Inicio/inicio.html");
            return;
        }

        String nombre = request.getParameter("nombre");
        String descripcion = request.getParameter("descripcion");
        int creadoPor = (int) session.getAttribute("id");

        // Verificar archivo
        Part filePart = request.getPart("imagen");
        if (filePart == null || filePart.getSize() == 0) {
            response.getWriter().println("<script>alert('Faltan datos o imagen'); history.back();</script>");
            return;
        }

        String fileName = filePart.getSubmittedFileName();

        // Ruta absoluta en el servidor
        String uploadPath = getServletContext().getRealPath("") + File.separator + UPLOAD_DIR;
        File uploadDir = new File(uploadPath);
        if (!uploadDir.exists()) {
            uploadDir.mkdirs();
        }

        File destino = new File(uploadPath, fileName);

        try {
            // Guardar imagen en disco
            filePart.write(destino.getAbsolutePath());

            // Insertar en la BD
            try (Connection conn = Conexion.getConnection()) {
                String sql = "INSERT INTO ejercicio_catalogo (nombre, descripcion, imagen, creado_por) VALUES (?, ?, ?, ?)";
                try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                    stmt.setString(1, nombre);
                    stmt.setString(2, descripcion);
                    stmt.setString(3, fileName); // solo guardamos el nombre, no la ruta absoluta
                    stmt.setInt(4, creadoPor);
                    stmt.executeUpdate();
                }
            }

            response.getWriter().println("<script>alert('Ejercicio creado correctamente'); window.location.href='" 
                    + request.getContextPath() + "/views/Entrenador/ejercicios_entrenador.jsp';</script>");

        } catch (SQLException e) {
            e.printStackTrace();
            response.getWriter().println("<script>alert('Error al guardar en la base de datos'); history.back();</script>");
        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().println("<script>alert('Error al subir la imagen'); history.back();</script>");
        }
    }
}
