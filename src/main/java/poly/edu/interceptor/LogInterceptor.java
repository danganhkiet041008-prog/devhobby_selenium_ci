package poly.edu.interceptor;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import poly.edu.entity.Account;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedDeque;

@Slf4j
@Component
public class LogInterceptor implements HandlerInterceptor {

    private static final int MAX_LOGS = 50;
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm:ss dd/MM");
    private static final Deque<Map<String, String>> RECENT_LOGS = new ConcurrentLinkedDeque<>();

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        String uri = request.getRequestURI();
        if (uri.startsWith("/css/") || uri.startsWith("/js/") || uri.startsWith("/images/")) {
            return true;
        }

        HttpSession session = request.getSession(false);
        Account user = (session != null) ? (Account) session.getAttribute(AuthInterceptor.AUTH_SESSION_KEY) : null;

        String username = (user != null) ? user.getUsername() : "guest";
        String role = (user != null) ? user.getRole() : "GUEST";
        String method = request.getMethod();

        boolean blockedByGuest = (uri.startsWith("/orders") || uri.startsWith("/checkout")
                || uri.startsWith("/account") || uri.startsWith("/admin")) && user == null;
        boolean blockedByRole = uri.startsWith("/admin") && user != null
                && !"ADMIN".equalsIgnoreCase(user.getRole());

        String accessStatus = (blockedByGuest || blockedByRole) ? "BLOCKED" : "ALLOWED";

        Map<String, String> entry = new LinkedHashMap<>();
        entry.put("time", LocalDateTime.now().format(TIME_FMT));
        entry.put("method", method);
        entry.put("uri", uri);
        entry.put("username", username);
        entry.put("role", role);
        entry.put("status", accessStatus);

        RECENT_LOGS.addFirst(entry);
        while (RECENT_LOGS.size() > MAX_LOGS) {
            RECENT_LOGS.pollLast();
        }

        log.info("[REQ-LOG] time={} | method={} | uri={} | user={} | role={} | status={}",
                entry.get("time"), method, uri, username, role, accessStatus);
        return true;
    }

    public static List<Map<String, String>> getRecentLogs() {
        return new ArrayList<>(RECENT_LOGS);
    }
}