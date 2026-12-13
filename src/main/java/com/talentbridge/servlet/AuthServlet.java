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
//  AUTH  — /api/auth
// ══════════════════════════════════════════════════════════════════════════
@WebServlet("/api/auth")
public class AuthServlet extends BaseServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws IOException {
        String action = req.getParameter("action");
        System.out.println("AuthServlet: Received action = '" + action + "'");
        System.out.println("AuthServlet: Content-Type = " + req.getContentType());
        System.out.println("AuthServlet: All parameters:");
        for (String param : java.util.Collections.list(req.getParameterNames())) {
            System.out.println("  " + param + " = '" + req.getParameter(param) + "'");
        }
        try {
            switch (action == null ? "" : action) {
                case "login": {
                    String email    = req.getParameter("email");
                    String password = req.getParameter("password");
                    String type     = req.getParameter("type");
                    Map<String,String> user = dao.authenticate(email, password, type);
                    if (user == null) { err(res, "Invalid credentials"); return; }
                    if ("suspended".equals(user.get("status"))) {
                        err(res, "Account suspended. Contact admin."); return;
                    }
                    HttpSession session = req.getSession(true);
                    session.setAttribute("userId",   Integer.parseInt(user.get("id")));
                    session.setAttribute("userType", user.get("type"));
                    session.setAttribute("userName", user.get("name"));
                    session.setAttribute("userEmail",user.get("email"));
                    
                    // Return response with JavaScript-expected property names
                    Map<String,Object> response = new HashMap<>();
                    response.put("userType", user.get("type"));
                    response.put("userId", user.get("id"));
                    response.put("userName", user.get("name"));
                    response.put("userEmail", user.get("email"));
                    response.put("status", user.get("status"));
                    json(res, response);
                    break;
                }
                case "register": {
                    String type = req.getParameter("type");
                    if (type == null || type.isBlank()) type = "jobseeker";
                    Map<String,String> data = new HashMap<>();
                    data.put("fullName", req.getParameter("fullName"));
                    data.put("email", req.getParameter("email"));
                    data.put("password", req.getParameter("password"));
                    data.put("phoneNo", req.getParameter("phoneNo"));
                    if (!dao.emailExists(type, data.get("email"))) {
                        boolean created;
                        switch (type) {
                            case "recruiter":
                                data.put("designation", req.getParameter("designation"));
                                data.put("companyName", req.getParameter("companyName"));
                                data.put("companyEmail", req.getParameter("companyEmail"));
                                data.put("address", req.getParameter("address"));
                                created = dao.registerRecruiter(data);
                                break;
                            case "admin":
                                created = dao.registerAdmin(data);
                                break;
                            default:
                                data.put("education", req.getParameter("education"));
                                data.put("experience", req.getParameter("experience"));
                                data.put("skills", req.getParameter("skills"));
                                data.put("resumeLink", req.getParameter("resumeLink"));
                                created = dao.registerSeeker(data);
                                break;
                        }
                        if (created) {
                            ok(res, "Registration successful! Please log in.");
                        } else {
                            err(res, "Unable to create account. Please try again.");
                        }
                    } else {
                        err(res, "An account with that email already exists.");
                    }
                    break;
                }
                case "logout": {
                    HttpSession s = req.getSession(false);
                    if (s != null) s.invalidate();
                    ok(res, "Logged out");
                    break;
                }
                default: err(res, "Unknown action");
                    break;
            }
        } catch (Exception e) {
            e.printStackTrace();
            err(res, "Server error: " + e.getMessage());
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            json(res, Map.of("loggedIn", false));
            return;
        }
        Map<String,Object> info = new HashMap<>();
        info.put("loggedIn",  true);
        info.put("userId",    session.getAttribute("userId"));
        info.put("userType",  session.getAttribute("userType"));
        info.put("userName",  session.getAttribute("userName"));
        info.put("userEmail", session.getAttribute("userEmail"));
        json(res, info);
    }
}
