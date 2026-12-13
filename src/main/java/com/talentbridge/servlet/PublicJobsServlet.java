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
//  PUBLIC JOBS (no auth needed)  — /api/jobs
// ══════════════════════════════════════════════════════════════════════════
@WebServlet("/api/jobs")
public class PublicJobsServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws IOException {
        try {
            json(res, dao.getAllJobs(req.getParameter("search"), req.getParameter("type")));
        } catch (Exception e) { err(res, e.getMessage()); }
    }
}