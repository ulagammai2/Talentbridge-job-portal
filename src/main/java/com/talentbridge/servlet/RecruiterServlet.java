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
//  RECRUITER  — /api/recruiter
// ══════════════════════════════════════════════════════════════════════════
@WebServlet("/api/recruiter")
public class RecruiterServlet extends BaseServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws IOException {
        if (!isLoggedIn(req, "recruiter")) { err(res,"Unauthorized"); return; }
        int recruiterId = sessionInt(req, "userId");
        String action = req.getParameter("action");
        try {
            switch (action == null ? "" : action) {
                case "jobs": json(res, dao.getJobsByRecruiter(recruiterId)); break;
                case "applications": {
                    int jobId = Integer.parseInt(req.getParameter("jobId"));
                    json(res, dao.getApplicationsByJob(jobId));
                } break;
                case "allApplications": {
                    List<Map<String,Object>> myJobs = dao.getJobsByRecruiter(recruiterId);
                    List<Map<String,Object>> all = new ArrayList<>();
                    for (Map<String,Object> j : myJobs) {
                        int jid = ((Number)j.get("job_id")).intValue();
                        all.addAll(dao.getApplicationsByJob(jid));
                    }
                    json(res, all);
                } break;
                case "verificationStatus": {
                    List<Map<String,Object>> v = dao.getAllVerifications();
                    v.removeIf(row -> ((Number)row.get("recruiter_id")).intValue() != recruiterId);
                    json(res, v.isEmpty() ? Map.of() : v.get(0));
                } break;
                default: err(res, "Unknown action"); break;
            }
        } catch (Exception e) { e.printStackTrace(); err(res, e.getMessage()); }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws IOException {
        if (!isLoggedIn(req, "recruiter")) { err(res,"Unauthorized"); return; }
        int recruiterId = sessionInt(req, "userId");
        String action   = req.getParameter("action");
        try {
            switch (action == null ? "" : action) {
                case "addJob": {
                    Map<String,String> d = new HashMap<>();
                    for (String k : new String[]{"title","companyName","companyEmail",
                                                  "location","salary","jobType",
                                                  "jobDescription","skillsRequired"})
                        d.put(k, req.getParameter(k));
                    dao.addJob(recruiterId, d);
                    ok(res, "Job posted successfully");
                } break;
                case "deleteJob": {
                    dao.deleteJob(Integer.parseInt(req.getParameter("id")));
                    ok(res, "Job removed");
                } break;
                case "updateAppStatus": {
                    dao.updateApplicationStatus(
                        Integer.parseInt(req.getParameter("appId")),
                        req.getParameter("status"));
                    ok(res, "Application status updated");
                } break;
                case "submitVerification": {
                    Map<String,String> d = new HashMap<>();
                    d.put("licenseId",       req.getParameter("licenseId"));
                    d.put("comEmail",        req.getParameter("comEmail"));
                    d.put("comWebsite",      req.getParameter("comWebsite"));
                    d.put("cin",             req.getParameter("cin"));
                    d.put("incorporationDate", req.getParameter("incorporationDate"));
                    d.put("companyStatus",   req.getParameter("companyStatus"));
                    d.put("registeredOffice", req.getParameter("registeredOffice"));
                    d.put("directorDetails",  req.getParameter("directorDetails"));
                    d.put("capitalDetails",   req.getParameter("capitalDetails"));
                    d.put("charges",          req.getParameter("charges"));
                    dao.submitVerification(recruiterId, d);
                    ok(res, "Verification request submitted");
                } break;
                case "reportCandidate": {
                    int jobId = Integer.parseInt(req.getParameter("jobId"));
                    int userId = Integer.parseInt(req.getParameter("userId"));
                    dao.reportResume(recruiterId, jobId, userId,
                        req.getParameter("reason"), req.getParameter("description"));
                    ok(res, "Candidate report submitted");
                } break;
                default: err(res, "Unknown action"); break;
            }
        } catch (Exception e) { e.printStackTrace(); err(res, e.getMessage()); }
    }
}