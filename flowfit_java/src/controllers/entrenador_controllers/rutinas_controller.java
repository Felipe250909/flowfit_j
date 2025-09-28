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
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;

@WebServlet("/Rutina")
public class Rutina extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("id") == null ||
                !"Entrenador".equals(session.getAttribute("perfil"))) {
            response.sendRedirect(request.getContextPath() + "/views/Inicio/inicio.html");
            return;
        }

        String accion = request.getParameter("accion") != null ? request.getParameter("accion") : "crear";

        if ("crear".equals(accion)) {
            crearRutina(request, response, session);
        } else if ("editar".equals(accion)) {
            editarRutina(request, response);
        } else {
            response.getWriter().println("<script>alert('Acción inválida'); history.back();</script>");
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("id") == null ||
                !"Entrenador".equals(session.getAttribute("perfil"))) {
            response.sendRedirect(request.getContextPath() + "/views/Inicio/inicio.html");
            return;
        }

        String accion = request.getParameter("accion");
        if ("eliminar".equals(accion) && request.getParameter("id") != null) {
            eliminarRutina(request, response);
        } else {
            response.getWriter().println("<script>alert('Acceso no permitido'); history.back();</script>");
        }
    }

    private void crearRutina(HttpServletRequest request, HttpServletResponse response, HttpSession session)
            throws IOException {
        String nombre = request.getParameter("nombre");
        String descripcion = request.getParameter("descripcion");
        int entrenadorId = (int) session.getAttribute("id");

        String[] ejercicios = request.getParameterValues("ejercicios");
        Map<String, String[]> params = request.getParameterMap();

        if (nombre == null || nombre.trim().isEmpty() || ejercicios == null || ejercicios.length == 0) {
            response.getWriter().println("<script>alert('Debes ingresar un nombre y al menos un ejercicio'); history.back();</script>");
            return;
        }

        try (Connection conn = Conexion.getConnection()) {
            conn.setAutoCommit(false);

            String sqlRutina = "INSERT INTO rutina (nombre, descripcion, entrenador_id) VALUES (?, ?, ?)";
            try (PreparedStatement stmt = conn.prepareStatement(sqlRutina, PreparedStatement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, nombre);
                stmt.setString(2, descripcion);
                stmt.setInt(3, entrenadorId);
                stmt.executeUpdate();

                int rutinaId = 0;
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        rutinaId = rs.getInt(1);
                    }
                }

                String sqlEj = "INSERT INTO rutina_ejercicio (rutina_id, ejercicio_id, sets, repeticiones) VALUES (?, ?, ?, ?)";
                try (PreparedStatement stmtEj = conn.prepareStatement(sqlEj)) {
                    for (String ejId : ejercicios) {
                        int sets = params.containsKey("sets[" + ejId + "]") ?
                                Integer.parseInt(params.get("sets[" + ejId + "]")[0]) : 1;
                        int reps = params.containsKey("reps[" + ejId + "]") ?
                                Integer.parseInt(params.get("reps[" + ejId + "]")[0]) : 1;

                        stmtEj.setInt(1, rutinaId);
                        stmtEj.setInt(2, Integer.parseInt(ejId));
                        stmtEj.setInt(3, sets);
                        stmtEj.setInt(4, reps);
                        stmtEj.addBatch();
                    }
                    stmtEj.executeBatch();
                }
            }

            conn.commit();
            response.getWriter().println("<script>alert('Rutina creada con éxito'); window.location.href='" +
                    request.getContextPath() + "/views/Entrenador/rutinas_entrenador.jsp';</script>");

        } catch (SQLException e) {
            e.printStackTrace();
            response.getWriter().println("<script>alert('Error al crear rutina: " + e.getMessage() + "'); history.back();</script>");
        }
    }

    private void editarRutina(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        int rutinaId = Integer.parseInt(request.getParameter("rutina_id"));
        String nombre = request.getParameter("nombre");
        String descripcion = request.getParameter("descripcion");

        String[] eliminarIds = request.getParameterValues("eliminar_ejercicios");
        String[] nuevos = request.getParameterValues("nuevos_ejercicios");
        Map<String, String[]> params = request.getParameterMap();

        try (Connection conn = Conexion.getConnection()) {
            conn.setAutoCommit(false);

            // Actualizar datos básicos
            String sqlUpdate = "UPDATE rutina SET nombre = ?, descripcion = ? WHERE id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(sqlUpdate)) {
                stmt.setString(1, nombre);
                stmt.setString(2, descripcion);
                stmt.setInt(3, rutinaId);
                stmt.executeUpdate();
            }

            // Eliminar ejercicios seleccionados
            if (eliminarIds != null) {
                String sqlDel = "DELETE FROM rutina_ejercicio WHERE rutina_id = ? AND ejercicio_id = ?";
                try (PreparedStatement stmt = conn.prepareStatement(sqlDel)) {
                    for (String id : eliminarIds) {
                        stmt.setInt(1, rutinaId);
                        stmt.setInt(2, Integer.parseInt(id));
                        stmt.addBatch();
                    }
                    stmt.executeBatch();
                }
            }

            // Nuevos ejercicios
            if (nuevos != null) {
                String sqlAdd = "INSERT INTO rutina_ejercicio (rutina_id, ejercicio_id, sets, repeticiones) VALUES (?, ?, ?, ?)";
                try (PreparedStatement stmt = conn.prepareStatement(sqlAdd)) {
                    for (String id : nuevos) {
                        int sets = params.containsKey("nuevos_sets[" + id + "]") ?
                                Integer.parseInt(params.get("nuevos_sets[" + id + "]")[0]) : 1;
                        int reps = params.containsKey("nuevos_reps[" + id + "]") ?
                                Integer.parseInt(params.get("nuevos_reps[" + id + "]")[0]) : 1;

                        stmt.setInt(1, rutinaId);
                        stmt.setInt(2, Integer.parseInt(id));
                        stmt.setInt(3, sets);
                        stmt.setInt(4, reps);
                        stmt.addBatch();
                    }
                    stmt.executeBatch();
                }
            }

            conn.commit();
            response.getWriter().println("<script>alert('Rutina actualizada con éxito'); window.location.href='" +
                    request.getContextPath() + "/views/Entrenador/rutinas_entrenador.jsp';</script>");

        } catch (SQLException e) {
            e.printStackTrace();
            response.getWriter().println("<script>alert('Error al editar rutina: " + e.getMessage() + "'); history.back();</script>");
        }
    }

    private void eliminarRutina(HttpServletRequest request, HttpServletResponse response)
            throws IOException {
        int id = Integer.parseInt(request.getParameter("id"));

        try (Connection conn = Conexion.getConnection()) {
            String sql = "DELETE FROM rutina WHERE id = ?";
            try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                stmt.setInt(1, id);
                stmt.executeUpdate();
            }

            response.getWriter().println("<script>alert('Rutina eliminada con éxito'); window.location.href='" +
                    request.getContextPath() + "/views/Entrenador/rutinas_entrenador.jsp';</script>");

        } catch (SQLException e) {
            e.printStackTrace();
            response.getWriter().println("<script>alert('Error al eliminar rutina: " + e.getMessage() + "'); history.back();</script>");
        }
    }
}
