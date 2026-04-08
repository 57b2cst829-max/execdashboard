package com.mil.dashboard.execdashboard.service;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * One-time form tokens bound to the HTTP session to mitigate duplicate POST / double-submit.
 */
@Service
public class FormTokenService {

    public static final String SESSION_ATTR = "BDF_TASK_FORM_TOKEN";

    public String ensureToken(HttpSession session) {
        String t = peekToken(session);
        if (t == null) {
            t = UUID.randomUUID().toString();
            session.setAttribute(SESSION_ATTR, t);
        }
        return t;
    }

    public String peekToken(HttpSession session) {
        Object v = session.getAttribute(SESSION_ATTR);
        return v instanceof String ? (String) v : null;
    }

    public String issueFreshToken(HttpSession session) {
        String t = UUID.randomUUID().toString();
        session.setAttribute(SESSION_ATTR, t);
        return t;
    }

    /**
     * @return true if the submitted token matched the session token and was consumed
     */
    public boolean validateAndConsume(HttpSession session, String submitted) {
        if (submitted == null || submitted.isBlank()) {
            return false;
        }
        String expected = peekToken(session);
        if (expected == null || !expected.equals(submitted)) {
            return false;
        }
        session.removeAttribute(SESSION_ATTR);
        return true;
    }
}
