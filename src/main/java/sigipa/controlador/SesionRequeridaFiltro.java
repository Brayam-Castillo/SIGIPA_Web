
package sigipa.controlador;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

@WebFilter(urlPatterns = {"/pages/*", "/inventario"})
public class SesionRequeridaFiltro implements Filter {

    @Override
    public void doFilter(ServletRequest entrada,
            ServletResponse salida, FilterChain cadena)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) entrada;
        HttpServletResponse response = (HttpServletResponse) salida;

        response.setHeader("Cache-Control", "no-store");

        HttpSession sesion = request.getSession(false);
        String ruta = request.getServletPath();

        // Verificar autenticación.
        if (sesion == null || sesion.getAttribute("idUsuario") == null) {

            if ("/inventario".equals(ruta)) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                response.setContentType("application/json;charset=UTF-8");
                response.getWriter().write(
                        "{\"mensaje\":\"Inicie sesión para continuar.\"}");
                return;
            }

            response.sendRedirect(
                    request.getContextPath() + "/index.html");
            return;
        }

        // Obtener el rol desde la sesión del servidor.
        Object rol = sesion.getAttribute("idRol");

        // Verificar autorización de las páginas protegidas.
        if (ruta.startsWith("/pages/")) {

            boolean autorizado =
                    (ruta.startsWith("/pages/administrador/")
                        && Integer.valueOf(1).equals(rol))
                    || (ruta.startsWith("/pages/supervisor/")
                        && Integer.valueOf(2).equals(rol))
                    || (ruta.startsWith("/pages/operario/")
                        && Integer.valueOf(3).equals(rol));

            if (!autorizado) {
                response.sendError(
                        HttpServletResponse.SC_FORBIDDEN,
                        "No tiene permisos para acceder a este recurso.");
                return;
            }
        }

        cadena.doFilter(entrada, salida);
    }
}
