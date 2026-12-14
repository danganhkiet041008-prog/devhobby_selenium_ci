package poly.edu.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import poly.edu.entity.Account;

@Component
public class AuthInterceptor implements HandlerInterceptor {

    public static final String AUTH_SESSION_KEY = "CURRENT_ACCOUNT";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler)
            throws Exception {
        String uri = request.getRequestURI();
        HttpSession session = request.getSession(false);
        Account user = (session != null) ? (Account) session.getAttribute(AUTH_SESSION_KEY) : null;

        boolean requiresLogin = uri.startsWith("/orders")
                || uri.startsWith("/checkout")
                || uri.startsWith("/account")
                || uri.startsWith("/cart");

        boolean requiresStaff = uri.startsWith("/staff");
        boolean requiresAdmin = uri.startsWith("/admin");

        if (requiresLogin || requiresStaff || requiresAdmin) {
            if (user == null) {
                if (session != null) {
                    session.setAttribute("REDIRECT_AFTER_LOGIN", uri);
                }
                response.sendRedirect(request.getContextPath() + "/auth/login");
                return false;
            }
            String role = user.getRole() != null ? user.getRole().toUpperCase() : "";
            if (requiresAdmin && !"ADMIN".equals(role)) {
                response.sendRedirect(request.getContextPath() + "/auth/access-denied");
                return false;
            }
            if (requiresStaff && !"ADMIN".equals(role) && !"STAFF".equals(role)) {
                response.sendRedirect(request.getContextPath() + "/auth/access-denied");
                return false;
            }
        }
        return true;
    }
}