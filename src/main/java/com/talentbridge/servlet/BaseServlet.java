package com.talentbridge.servlet;

import com.google.gson.Gson;
import com.talentbridge.dao.PortalDAO;
import javax.servlet.*;
import javax.servlet.http.*;
import javax.servlet.annotation.WebServlet;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.*;

// ══════════════════════════════════════════════════════════════════════════
//  Base helper
// ══════════════════════════════════════════════════════════════════════════
public abstract class BaseServlet extends HttpServlet {
    protected final PortalDAO dao = new PortalDAO();
    protected final Gson gson     = new Gson();

    protected void json(HttpServletResponse res, Object data) throws IOException {
        res.setContentType("application/json;charset=UTF-8");
        try (PrintWriter pw = res.getWriter()) {
            pw.print(gson.toJson(data));
        }
    }

    protected void ok(HttpServletResponse res, String msg) throws IOException {
        Map<String,Object> m = new HashMap<>(); m.put("success",true); m.put("message",msg);
        json(res, m);
    }

    protected void err(HttpServletResponse res, String msg) throws IOException {
        res.setStatus(400);
        Map<String,Object> m = new HashMap<>(); m.put("success",false); m.put("message",msg);
        json(res, m);
    }

    protected boolean isLoggedIn(HttpServletRequest req, String... roles) {
        HttpSession s = req.getSession(false);
        if (s == null || s.getAttribute("userId") == null) return false;
        if (roles.length == 0) return true;
        String userType = (String) s.getAttribute("userType");
        for (String r : roles) if (r.equals(userType)) return true;
        return false;
    }

    protected int sessionInt(HttpServletRequest req, String key) {
        Object v = req.getSession().getAttribute(key);
        if (v == null) return 0;
        return ((Number) v).intValue();
    }
}