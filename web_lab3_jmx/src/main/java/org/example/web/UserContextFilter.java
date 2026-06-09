package org.example.web;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.example.model.User;
import org.example.repository.UserRepository;

import java.io.IOException;
import java.util.Arrays;
import java.util.Optional;
import java.util.UUID;

@WebFilter("/*")
public class UserContextFilter implements Filter {
    public static final String USER_ID_SESSION_KEY = "currentUserId";
    public static final String USER_TOKEN_SESSION_KEY = "currentUserToken";
    private static final String TOKEN_COOKIE = "user_token";
    private static final int INITIAL_BALANCE = 5;

    private final UserRepository userRepository = new UserRepository();

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        if (request instanceof HttpServletRequest req && response instanceof HttpServletResponse resp) {
            HttpSession session = req.getSession(true);
            Object userIdAttr = session.getAttribute(USER_ID_SESSION_KEY);
            if (userIdAttr == null) {
                String token = readToken(req);
                if (token == null) {
                    token = UUID.randomUUID().toString();
                    Cookie cookie = new Cookie(TOKEN_COOKIE, token);
                    cookie.setPath(req.getContextPath().isEmpty() ? "/" : req.getContextPath());
                    cookie.setHttpOnly(true);
                    cookie.setMaxAge(60 * 60 * 24 * 365);
                    resp.addCookie(cookie);
                }
                User user = userRepository.findByToken(token);
                if (user == null) {
                    user = userRepository.create(token, INITIAL_BALANCE);
                }
                session.setAttribute(USER_ID_SESSION_KEY, user.getId());
                session.setAttribute(USER_TOKEN_SESSION_KEY, token);
            }
        }
        chain.doFilter(request, response);
    }

    private String readToken(HttpServletRequest req) {
        Cookie[] cookies = req.getCookies();
        if (cookies == null) {
            return null;
        }
        Optional<Cookie> tokenCookie = Arrays.stream(cookies)
                .filter(c -> TOKEN_COOKIE.equals(c.getName()))
                .findFirst();
        return tokenCookie.map(Cookie::getValue).orElse(null);
    }
}
