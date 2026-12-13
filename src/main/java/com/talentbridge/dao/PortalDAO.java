package com.talentbridge.dao;

import com.talentbridge.util.DBConnection;
import java.sql.*;
import java.util.*;

/**
 * Central DAO — all database operations for TalentBridge.
 * Each method opens its own connection (fine for a servlet app;
 * swap to a connection pool like HikariCP for production).
 */
public class PortalDAO {

    // ══════════════════════════════════════════════════════════════
    //  AUTH
    // ══════════════════════════════════════════════════════════════

    /** Returns a Map with keys: type, id, name, email, status */
    public Map<String,String> authenticate(String email, String password, String type)
            throws SQLException {
        String sql;
        switch (type) {
            case "admin":
                sql = "SELECT admin_id AS id, admin_name AS name, email, 'active' AS status FROM admin WHERE email=? AND password=?";
                break;
            case "recruiter":
                sql = "SELECT recruiter_id AS id, recruiter_name AS name, email, status FROM recruiter WHERE email=? AND password=?";
                break;
            case "jobseeker":
                sql = "SELECT user_id AS id, full_name AS name, email, status FROM job_seekers WHERE email=? AND password=?";
                break;
            default:
                throw new IllegalArgumentException("Unknown type");
        }
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Map<String,String> m = new HashMap<>();
                    m.put("type",   type);
                    m.put("id",     rs.getString("id"));
                    m.put("name",   rs.getString("name"));
                    m.put("email",  rs.getString("email"));
                    m.put("status", rs.getString("status"));
                    return m;
                }
            }
        }
        return null;
    }

    // ══════════════════════════════════════════════════════════════
    //  ADMIN
    // ══════════════════════════════════════════════════════════════

    public Map<String,Object> getDashboardStats() throws SQLException {
        Map<String,Object> stats = new HashMap<>();
        try (Connection c = DBConnection.getConnection()) {
            stats.put("recruiters",   queryInt(c, "SELECT COUNT(*) FROM recruiter"));
            stats.put("seekers",      queryInt(c, "SELECT COUNT(*) FROM job_seekers"));
            stats.put("jobs",         queryInt(c, "SELECT COUNT(*) FROM job_listings WHERE is_active=1"));
            stats.put("applications", queryInt(c, "SELECT COUNT(*) FROM application"));
            stats.put("reports",      queryInt(c, "SELECT COUNT(*) FROM report WHERE status='open'"));
            stats.put("pendingVerif", queryInt(c, "SELECT COUNT(*) FROM verification WHERE verification_status='pending'"));
        }
        return stats;
    }

    // ══════════════════════════════════════════════════════════════
    //  RECRUITER CRUD
    // ══════════════════════════════════════════════════════════════

    public List<Map<String,Object>> getAllRecruiters(String search) throws SQLException {
        String sql = "SELECT r.*, v.verification_status, v.verification_id " +
                     "FROM recruiter r LEFT JOIN verification v ON r.recruiter_id=v.recruiter_id";
        if (search != null && !search.trim().isEmpty()) {
            sql += " WHERE r.recruiter_name LIKE ? OR r.email LIKE ? OR r.company_name LIKE ?";
        }
        sql += " ORDER BY r.created_at DESC";
        if (search != null && !search.trim().isEmpty()) {
            String like = "%" + search.trim() + "%";
            return queryList(sql, like, like, like);
        } else {
            return queryList(sql);
        }
    }

    public boolean addRecruiter(Map<String,String> data) throws SQLException {
        String sql = "INSERT INTO recruiter (recruiter_name,email,password,phone_no,designation,company_name,company_email,address,status) VALUES(?,?,?,?,?,?,?,?,?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, data.get("recruiterName"));
            ps.setString(2, data.get("email"));
            ps.setString(3, data.getOrDefault("password","rec123"));
            ps.setString(4, data.get("phoneNo"));
            ps.setString(5, data.get("designation"));
            ps.setString(6, data.get("companyName"));
            ps.setString(7, data.get("companyEmail"));
            ps.setString(8, data.get("address"));
            ps.setString(9, "pending");
            ps.executeUpdate();

            // create pending verification record
            try (ResultSet gk = ps.getGeneratedKeys()) {
                if (gk.next()) {
                    int newId = gk.getInt(1);
                    createVerification(c, newId, 1,
                            data.get("licenseId"), data.get("comEmail"), data.get("comWebsite"),
                            data.get("cin"), data.get("incorporationDate"), data.get("companyStatus"),
                            data.get("registeredOffice"), data.get("directorDetails"), data.get("capitalDetails"),
                            data.get("charges"));
                }
            }
            return true;
        }
    }

    private void createVerification(Connection c, int recruiterId, int adminId,
                                    String licenseId, String comEmail, String comWebsite,
                                    String cin, String incorporationDate, String companyStatus,
                                    String registeredOffice, String directorDetails, String capitalDetails,
                                    String charges)
            throws SQLException {
        String sql = "INSERT INTO verification (recruiter_id,admin_id,license_id,com_email,com_website,cin,incorporation_date,company_status,registered_office,director_details,capital_details,charges) VALUES(?,?,?,?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, recruiterId);
            ps.setInt(2, adminId);
            ps.setString(3, licenseId);
            ps.setString(4, comEmail);
            ps.setString(5, comWebsite);
            ps.setString(6, cin);
            ps.setString(7, incorporationDate);
            ps.setString(8, companyStatus);
            ps.setString(9, registeredOffice);
            ps.setString(10, directorDetails);
            ps.setString(11, capitalDetails);
            ps.setString(12, charges);
            ps.executeUpdate();
        }
    }

    public boolean updateRecruiterStatus(int id, String status) throws SQLException {
        String sql = "UPDATE recruiter SET status=? WHERE recruiter_id=?";
        return executeUpdate(sql, status, id);
    }

    public boolean deleteRecruiter(int id) throws SQLException {
        return executeUpdate("DELETE FROM recruiter WHERE recruiter_id=?", id);
    }

    // ══════════════════════════════════════════════════════════════
    //  JOB SEEKER CRUD
    // ══════════════════════════════════════════════════════════════

    public List<Map<String,Object>> getAllSeekers(String search) throws SQLException {
        String sql = "SELECT * FROM job_seekers";
        if (search != null && !search.trim().isEmpty()) {
            sql += " WHERE full_name LIKE ? OR email LIKE ?";
        }
        sql += " ORDER BY created_at DESC";
        if (search != null && !search.trim().isEmpty()) {
            String like = "%" + search.trim() + "%";
            return queryList(sql, like, like);
        } else {
            return queryList(sql);
        }
    }

    public Map<String,Object> getSeekerById(int id) throws SQLException {
        List<Map<String,Object>> r = queryList(
            "SELECT * FROM job_seekers WHERE user_id=?", id);
        return r.isEmpty() ? null : r.get(0);
    }

    public boolean registerSeeker(Map<String,String> data) throws SQLException {
        String sql = "INSERT INTO job_seekers(full_name,email,password,phone_no,education,experience,skills,resume_link) VALUES(?,?,?,?,?,?,?,?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, data.get("fullName"));
            ps.setString(2, data.get("email"));
            ps.setString(3, data.get("password"));
            ps.setString(4, data.get("phoneNo"));
            ps.setString(5, data.get("education"));
            ps.setString(6, data.get("experience"));
            ps.setString(7, data.get("skills"));
            ps.setString(8, data.get("resumeLink"));
            ps.executeUpdate();
            return true;
        }
    }

    public boolean registerRecruiter(Map<String,String> data) throws SQLException {
        String sql = "INSERT INTO recruiter (recruiter_name,email,password,phone_no,designation,company_name,company_email,address,status) VALUES(?,?,?,?,?,?,?,?,?)";
        return executeUpdate(sql,
            data.get("fullName"), data.get("email"), data.get("password"), data.get("phoneNo"),
            data.get("designation"), data.get("companyName"), data.get("companyEmail"), data.get("address"),
            "pending");
    }

    public boolean registerAdmin(Map<String,String> data) throws SQLException {
        String sql = "INSERT INTO admin (admin_name,email,password,phone_no) VALUES(?,?,?,?)";
        return executeUpdate(sql,
            data.get("fullName"), data.get("email"), data.get("password"), data.get("phoneNo"));
    }

    public boolean emailExists(String type, String email) throws SQLException {
        String sql;
        switch (type) {
            case "admin":
                sql = "SELECT COUNT(*) FROM admin WHERE email=?";
                break;
            case "recruiter":
                sql = "SELECT COUNT(*) FROM recruiter WHERE email=?";
                break;
            default:
                sql = "SELECT COUNT(*) FROM job_seekers WHERE email=?";
                break;
        }
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public boolean updateSeekerProfile(int id, Map<String,String> data) throws SQLException {
        String sql = "UPDATE job_seekers SET full_name=?,phone_no=?,education=?,experience=?,skills=?,resume_link=? WHERE user_id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, data.get("fullName"));
            ps.setString(2, data.get("phoneNo"));
            ps.setString(3, data.get("education"));
            ps.setString(4, data.get("experience"));
            ps.setString(5, data.get("skills"));
            ps.setString(6, data.get("resumeLink"));
            ps.setInt(7, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateSeekerStatus(int id, String status) throws SQLException {
        return executeUpdate("UPDATE job_seekers SET status=? WHERE user_id=?", status, id);
    }

    public boolean deleteSeeker(int id) throws SQLException {
        return executeUpdate("DELETE FROM job_seekers WHERE user_id=?", id);
    }

    // ══════════════════════════════════════════════════════════════
    //  JOB LISTINGS
    // ══════════════════════════════════════════════════════════════

    public List<Map<String,Object>> getAllJobs(String search, String type) throws SQLException {
        StringBuilder sb = new StringBuilder(
            "SELECT j.*, r.recruiter_name, r.status AS rec_status FROM job_listings j " +
            "JOIN recruiter r ON j.recruiter_id=r.recruiter_id WHERE j.is_active=1 ");
        List<Object> params = new ArrayList<>();
        if (search != null && !search.isBlank()) {
            sb.append("AND (j.title LIKE ? OR j.company_name LIKE ? OR j.location LIKE ?) ");
            params.add("%" + search + "%");
            params.add("%" + search + "%");
            params.add("%" + search + "%");
        }
        if (type != null && !type.isBlank() && !type.equals("all")) {
            sb.append("AND j.job_type=? ");
            params.add(type);
        }
        sb.append("ORDER BY j.posted_at DESC");
        return queryList(sb.toString(), params.toArray());
    }

    public List<Map<String,Object>> getJobsByRecruiter(int recruiterId) throws SQLException {
        return queryList(
            "SELECT j.*, " +
            "(SELECT COUNT(*) FROM application a WHERE a.job_id=j.job_id) AS app_count " +
            "FROM job_listings j WHERE j.recruiter_id=? AND j.is_active=1 ORDER BY j.posted_at DESC",
            recruiterId);
    }

    public boolean addJob(int recruiterId, Map<String,String> data) throws SQLException {
        String sql = "INSERT INTO job_listings(recruiter_id,title,company_name,company_email,location,salary,job_type,job_description,skills_required) VALUES(?,?,?,?,?,?,?,?,?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, recruiterId);
            ps.setString(2, data.get("title"));
            ps.setString(3, data.get("companyName"));
            ps.setString(4, data.get("companyEmail"));
            ps.setString(5, data.get("location"));
            ps.setString(6, data.get("salary"));
            ps.setString(7, data.get("jobType"));
            ps.setString(8, data.get("jobDescription"));
            ps.setString(9, data.get("skillsRequired"));
            return ps.executeUpdate() > 0;
        }
    }

    public boolean deleteJob(int jobId) throws SQLException {
        return executeUpdate("UPDATE job_listings SET is_active=0 WHERE job_id=?", jobId);
    }

    // ══════════════════════════════════════════════════════════════
    //  APPLICATION
    // ══════════════════════════════════════════════════════════════

    public boolean applyJob(int userId, int jobId, String resumeLink) throws SQLException {
        // prevent duplicate
        List<Map<String,Object>> existing = queryList(
            "SELECT application_id FROM application WHERE user_id=? AND job_id=?", userId, jobId);
        if (!existing.isEmpty()) return false;
        return executeUpdate(
            "INSERT INTO application(user_id,job_id,resume_link) VALUES(?,?,?)",
            userId, jobId, resumeLink);
    }

    public List<Map<String,Object>> getApplicationsBySeeker(int userId) throws SQLException {
        return queryList(
            "SELECT a.*, j.title AS job_title, j.company_name, j.location " +
            "FROM application a JOIN job_listings j ON a.job_id=j.job_id " +
            "WHERE a.user_id=? ORDER BY a.applied_at DESC", userId);
    }

    public List<Map<String,Object>> getApplicationsByJob(int jobId) throws SQLException {
        return queryList(
            "SELECT a.*, s.full_name AS applicant_name, s.email AS applicant_email, s.skills " +
            "FROM application a JOIN job_seekers s ON a.user_id=s.user_id " +
            "WHERE a.job_id=? ORDER BY a.applied_at DESC", jobId);
    }

    public List<Map<String,Object>> getAllApplications() throws SQLException {
        return queryList(
            "SELECT a.*, j.title AS job_title, j.company_name, s.full_name AS applicant_name " +
            "FROM application a " +
            "JOIN job_listings j ON a.job_id=j.job_id " +
            "JOIN job_seekers s ON a.user_id=s.user_id " +
            "ORDER BY a.applied_at DESC");
    }

    public boolean updateApplicationStatus(int appId, String status) throws SQLException {
        return executeUpdate("UPDATE application SET status=? WHERE application_id=?", status, appId);
    }

    public boolean withdrawApplication(int appId, int userId) throws SQLException {
        return executeUpdate(
            "UPDATE application SET status='Withdrawn' WHERE application_id=? AND user_id=?",
            appId, userId);
    }

    // ══════════════════════════════════════════════════════════════
    //  VERIFICATION
    // ══════════════════════════════════════════════════════════════

    public List<Map<String,Object>> getAllVerifications() throws SQLException {
        return queryList(
            "SELECT v.*, r.recruiter_name, r.company_name, r.email AS recruiter_email, r.status AS recruiter_status " +
            "FROM verification v JOIN recruiter r ON v.recruiter_id=r.recruiter_id " +
            "ORDER BY v.created_at DESC");
    }

    public Map<String,Object> getVerificationById(int id) throws SQLException {
        List<Map<String,Object>> r = queryList(
            "SELECT v.*, r.recruiter_name, r.company_name, r.email AS recruiter_email " +
            "FROM verification v JOIN recruiter r ON v.recruiter_id=r.recruiter_id " +
            "WHERE v.verification_id=?", id);
        return r.isEmpty() ? null : r.get(0);
    }

    public boolean updateVerification(int verificationId, int adminId,
                                       String status, String remarks) throws SQLException {
        String sql = "UPDATE verification SET verification_status=?, remarks=?, admin_id=?, " +
                     "verified_at=? WHERE verification_id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setString(2, remarks);
            ps.setInt(3, adminId);
            ps.setTimestamp(4, status.equals("pending") ? null : new Timestamp(System.currentTimeMillis()));
            ps.setInt(5, verificationId);
            int rows = ps.executeUpdate();
            // sync recruiter status
            if (rows > 0) {
                // get recruiter_id first
                List<Map<String,Object>> v = queryList(
                    "SELECT recruiter_id FROM verification WHERE verification_id=?", verificationId);
                if (!v.isEmpty()) {
                    int rId = ((Number)v.get(0).get("recruiter_id")).intValue();
                    String rStatus = status.equals("verified") ? "active"
                                   : status.equals("rejected") ? "suspended" : "pending";
                    updateRecruiterStatus(rId, rStatus);
                }
            }
            return rows > 0;
        }
    }

    public boolean submitVerification(int recruiterId, Map<String,String> data) throws SQLException {
        // upsert
        List<Map<String,Object>> existing = queryList(
            "SELECT verification_id FROM verification WHERE recruiter_id=?", recruiterId);
        if (existing.isEmpty()) {
            String sql = "INSERT INTO verification(recruiter_id,admin_id,license_id,com_email,com_website,cin,incorporation_date,company_status,registered_office,director_details,capital_details,charges) VALUES(?,1,?,?,?,?,?,?,?,?,?,?)";
            return executeUpdate(sql, recruiterId,
                data.get("licenseId"), data.get("comEmail"), data.get("comWebsite"),
                data.get("cin"), data.get("incorporationDate"), data.get("companyStatus"),
                data.get("registeredOffice"), data.get("directorDetails"), data.get("capitalDetails"),
                data.get("charges"));
        } else {
            String sql = "UPDATE verification SET license_id=?,com_email=?,com_website=?,cin=?,incorporation_date=?,company_status=?,registered_office=?,director_details=?,capital_details=?,charges=?,verification_status='pending',remarks=NULL WHERE recruiter_id=?";
            return executeUpdate(sql,
                data.get("licenseId"), data.get("comEmail"), data.get("comWebsite"),
                data.get("cin"), data.get("incorporationDate"), data.get("companyStatus"),
                data.get("registeredOffice"), data.get("directorDetails"), data.get("capitalDetails"),
                data.get("charges"), recruiterId);
        }
    }

    // ══════════════════════════════════════════════════════════════
    //  REPORTS
    // ══════════════════════════════════════════════════════════════

    public boolean reportJob(int userId, int jobId, String reason, String description)
            throws SQLException {
        return executeUpdate(
            "INSERT INTO report(job_id,user_id,report_type,reason,description) VALUES(?,?,?, ?,?)",
            jobId, userId, "job", reason, description);
    }

    public boolean reportResume(int recruiterId, int jobId, int reportedUserId, String reason, String description)
            throws SQLException {
        return executeUpdate(
            "INSERT INTO report(job_id,recruiter_id,reported_user_id,report_type,reason,description) VALUES(?,?,?,?,?,?)",
            jobId, recruiterId, reportedUserId, "resume", reason, description);
    }

    public List<Map<String,Object>> getAllReports() throws SQLException {
        return queryList(
            "SELECT r.*, j.title AS job_title, " +
            "COALESCE(rs.full_name, rec.recruiter_name) AS reporter_name, " +
            "COALESCE(rc.full_name, '') AS reported_candidate " +
            "FROM report r " +
            "JOIN job_listings j ON r.job_id=j.job_id " +
            "LEFT JOIN job_seekers rs ON r.user_id=rs.user_id " +
            "LEFT JOIN recruiter rec ON r.recruiter_id=rec.recruiter_id " +
            "LEFT JOIN job_seekers rc ON r.reported_user_id=rc.user_id " +
            "ORDER BY r.reported_at DESC");
    }

    public boolean updateReportStatus(int reportId, String status) throws SQLException {
        return executeUpdate("UPDATE report SET status=? WHERE report_id=?", status, reportId);
    }

    // ══════════════════════════════════════════════════════════════
    //  HELPERS
    // ══════════════════════════════════════════════════════════════

    private int queryInt(Connection c, String sql) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private List<Map<String,Object>> queryList(String sql, Object... params) throws SQLException {
        List<Map<String,Object>> results = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                ResultSetMetaData md = rs.getMetaData();
                int cols = md.getColumnCount();
                while (rs.next()) {
                    Map<String,Object> row = new LinkedHashMap<>();
                    for (int i = 1; i <= cols; i++) {
                        row.put(md.getColumnLabel(i), rs.getObject(i));
                    }
                    results.add(row);
                }
            }
        }
        return results;
    }

    private boolean executeUpdate(String sql, Object... params) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            return ps.executeUpdate() > 0;
        }
    }
}
