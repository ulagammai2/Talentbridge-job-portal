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
//  ADMIN  — /api/admin
// ══════════════════════════════════════════════════════════════════════════
@WebServlet("/api/admin")
public class AdminServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws IOException {
        if (!isLoggedIn(req, "admin")) { err(res,"Unauthorized"); return; }
        String action = req.getParameter("action");
        try {
            switch (action == null ? "" : action) {
                case "dashboard": json(res, dao.getDashboardStats()); break;
                case "recruiters": json(res, dao.getAllRecruiters(req.getParameter("search"))); break;
                case "seekers": json(res, dao.getAllSeekers(req.getParameter("search"))); break;
                case "jobs": json(res, dao.getAllJobs(null,null)); break;
                case "applications": json(res, dao.getAllApplications()); break;
                case "reports": json(res, dao.getAllReports()); break;
                case "verifications": json(res, dao.getAllVerifications()); break;
                case "verification": {
                    int id = Integer.parseInt(req.getParameter("id"));
                    json(res, dao.getVerificationById(id));
                } break;
                default: err(res, "Unknown action"); break;
            }
        } catch (Exception e) { e.printStackTrace(); err(res, e.getMessage()); }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws IOException {
        if (!isLoggedIn(req, "admin")) { err(res,"Unauthorized"); return; }
        String action = req.getParameter("action");
        int adminId = sessionInt(req, "userId");
        try {
            switch (action == null ? "" : action) {
                case "updateRecruiterStatus": {
                    int id = Integer.parseInt(req.getParameter("id"));
                    dao.updateRecruiterStatus(id, req.getParameter("status"));
                    ok(res, "Status updated");
                } break;
                case "deleteRecruiter": {
                    dao.deleteRecruiter(Integer.parseInt(req.getParameter("id")));
                    ok(res, "Recruiter removed");
                } break;
                case "updateSeekerStatus": {
                    dao.updateSeekerStatus(
                        Integer.parseInt(req.getParameter("id")), req.getParameter("status"));
                    ok(res, "Status updated");
                } break;
                case "deleteSeeker": {
                    dao.deleteSeeker(Integer.parseInt(req.getParameter("id")));
                    ok(res, "Seeker removed");
                } break;
                case "deleteJob": {
                    dao.deleteJob(Integer.parseInt(req.getParameter("id")));
                    ok(res, "Job removed");
                } break;
                case "updateReport": {
                    dao.updateReportStatus(
                        Integer.parseInt(req.getParameter("id")), req.getParameter("status"));
                    ok(res, "Report updated");
                } break;
                case "verify": {
                    int verificationId = Integer.parseInt(req.getParameter("verificationId"));
                    String status      = req.getParameter("status");
                    String remarks     = req.getParameter("remarks");
                    dao.updateVerification(verificationId, adminId, status, remarks);
                    ok(res, "Verification updated");
                } break;
                default: err(res, "Unknown action"); break;
            }
        } catch (Exception e) { e.printStackTrace(); err(res, e.getMessage()); }
    }
}
