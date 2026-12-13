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
//  JOB SEEKER  — /api/seeker
// ══════════════════════════════════════════════════════════════════════════
@WebServlet("/api/seeker")
public class SeekerServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws IOException {
        if (!isLoggedIn(req, "jobseeker")) { err(res,"Unauthorized"); return; }
        int userId  = sessionInt(req, "userId");
        String action = req.getParameter("action");
        try {
            switch (action == null ? "" : action) {
                case "jobs": json(res, dao.getAllJobs(
                    req.getParameter("search"), req.getParameter("type"))); break;
                case "applications": json(res, dao.getApplicationsBySeeker(userId)); break;
                case "profile": json(res, dao.getSeekerById(userId)); break;
                default: err(res, "Unknown action"); break;
            }
        } catch (Exception e) { e.printStackTrace(); err(res, e.getMessage()); }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws IOException {
        if (!isLoggedIn(req, "jobseeker")) { err(res,"Unauthorized"); return; }
        int userId  = sessionInt(req, "userId");
        String action = req.getParameter("action");
        try {
            switch (action == null ? "" : action) {
                case "apply": {
                    int jobId = Integer.parseInt(req.getParameter("jobId"));
                    String rl = req.getParameter("resumeLink");
                    boolean ok = dao.applyJob(userId, jobId, rl);
                    if (ok) ok(res, "Application submitted!");
                    else    err(res, "Already applied to this job.");
                } break;
                case "withdraw": {
                    dao.withdrawApplication(
                        Integer.parseInt(req.getParameter("appId")), userId);
                    ok(res, "Application withdrawn");
                } break;
                case "report": {
                    dao.reportJob(userId,
                        Integer.parseInt(req.getParameter("jobId")),
                        req.getParameter("reason"),
                        req.getParameter("description"));
                    ok(res, "Report submitted");
                } break;
                case "updateProfile": {
                    Map<String,String> d = new HashMap<>();
                    for (String k : new String[]{"fullName","phoneNo","education",
                                                  "experience","skills","resumeLink"})
                        d.put(k, req.getParameter(k));
                    dao.updateSeekerProfile(userId, d);
                    req.getSession().setAttribute("userName", d.get("fullName"));
                    ok(res, "Profile updated");
                } break;
                default: err(res, "Unknown action"); break;
            }
        } catch (Exception e) { e.printStackTrace(); err(res, e.getMessage()); }
    }
}