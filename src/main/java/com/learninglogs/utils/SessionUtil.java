package com.learninglogs.utils;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/**
 * SessionUtil — utility class for session management.
 *
 * Wraps HttpSession operations into clean, reusable static methods.
 * Used by LoginServlet (create session), LogoutServlet (destroy session),
 * TopicServlet (read session), and AuthenticationFilter (check session).
 *
 * Complete from Week 7 tutorial.
 */
public class SessionUtil {

    public static void setAttribute(HttpServletRequest request,
                                    String key, Object value) {
        HttpSession session = request.getSession();
        session.setMaxInactiveInterval(30 * 60);
        session.setAttribute(key, value);
    }

    public static Object getAttribute(HttpServletRequest request,
                                      String key) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            return session.getAttribute(key);
        }
        return null;
    }

    public static void invalidateSession(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }

    // ============================================================
    // TODO 1: Add removeAttribute() Method
    // ============================================================
    // Add a new static method that removes an attribute from the
    // session. Same safety pattern as getAttribute — use
    // getSession(false) so we never create a new session.
    //
    // This method is needed to clean up flash messages after
    // displaying them once. Without it, the success message would
    // persist in the session and show on every page load.
    //
    // The complete code:
    //
    //   public static void removeAttribute(HttpServletRequest request, String key) {
    //       HttpSession session = request.getSession(false);
    //       if (session != null) {
    //           session.removeAttribute(key);
    //       }
    //   }
    //
    // ============================================================
}
