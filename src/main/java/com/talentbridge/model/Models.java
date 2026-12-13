package com.talentbridge.model;

import java.sql.Timestamp;

// ─── JobSeeker ─────────────────────────────────────────────────────────────
class JobSeeker {
    private int userId;
    private String fullName, email, password, phoneNo, education, experience, skills, resumeLink, status;
    private Timestamp createdAt;

    public JobSeeker() {}
    public int getUserId()              { return userId; }
    public void setUserId(int v)        { userId = v; }
    public String getFullName()         { return fullName; }
    public void setFullName(String v)   { fullName = v; }
    public String getEmail()            { return email; }
    public void setEmail(String v)      { email = v; }
    public String getPassword()         { return password; }
    public void setPassword(String v)   { password = v; }
    public String getPhoneNo()          { return phoneNo; }
    public void setPhoneNo(String v)    { phoneNo = v; }
    public String getEducation()        { return education; }
    public void setEducation(String v)  { education = v; }
    public String getExperience()       { return experience; }
    public void setExperience(String v) { experience = v; }
    public String getSkills()           { return skills; }
    public void setSkills(String v)     { skills = v; }
    public String getResumeLink()       { return resumeLink; }
    public void setResumeLink(String v) { resumeLink = v; }
    public String getStatus()           { return status; }
    public void setStatus(String v)     { status = v; }
    public Timestamp getCreatedAt()     { return createdAt; }
    public void setCreatedAt(Timestamp v){ createdAt = v; }
}

// ─── JobListing ────────────────────────────────────────────────────────────
class JobListing {
    private int jobId, recruiterId;
    private String title, companyName, companyEmail, location, salary, jobType, jobDescription, skillsRequired;
    private boolean isActive;
    private Timestamp postedAt;

    public JobListing() {}
    public int getJobId()                   { return jobId; }
    public void setJobId(int v)             { jobId = v; }
    public int getRecruiterId()             { return recruiterId; }
    public void setRecruiterId(int v)       { recruiterId = v; }
    public String getTitle()                { return title; }
    public void setTitle(String v)          { title = v; }
    public String getCompanyName()          { return companyName; }
    public void setCompanyName(String v)    { companyName = v; }
    public String getCompanyEmail()         { return companyEmail; }
    public void setCompanyEmail(String v)   { companyEmail = v; }
    public String getLocation()             { return location; }
    public void setLocation(String v)       { location = v; }
    public String getSalary()               { return salary; }
    public void setSalary(String v)         { salary = v; }
    public String getJobType()              { return jobType; }
    public void setJobType(String v)        { jobType = v; }
    public String getJobDescription()       { return jobDescription; }
    public void setJobDescription(String v) { jobDescription = v; }
    public String getSkillsRequired()       { return skillsRequired; }
    public void setSkillsRequired(String v) { skillsRequired = v; }
    public boolean isActive()               { return isActive; }
    public void setActive(boolean v)        { isActive = v; }
    public Timestamp getPostedAt()          { return postedAt; }
    public void setPostedAt(Timestamp v)    { postedAt = v; }
}

// ─── Application ───────────────────────────────────────────────────────────
class Application {
    private int applicationId, userId, jobId;
    private String resumeLink, status;
    private Timestamp appliedAt;
    // joined fields for display
    private String jobTitle, companyName, applicantName, applicantEmail;

    public Application() {}
    public int getApplicationId()               { return applicationId; }
    public void setApplicationId(int v)         { applicationId = v; }
    public int getUserId()                      { return userId; }
    public void setUserId(int v)                { userId = v; }
    public int getJobId()                       { return jobId; }
    public void setJobId(int v)                 { jobId = v; }
    public String getResumeLink()               { return resumeLink; }
    public void setResumeLink(String v)         { resumeLink = v; }
    public String getStatus()                   { return status; }
    public void setStatus(String v)             { status = v; }
    public Timestamp getAppliedAt()             { return appliedAt; }
    public void setAppliedAt(Timestamp v)       { appliedAt = v; }
    public String getJobTitle()                 { return jobTitle; }
    public void setJobTitle(String v)           { jobTitle = v; }
    public String getCompanyName()              { return companyName; }
    public void setCompanyName(String v)        { companyName = v; }
    public String getApplicantName()            { return applicantName; }
    public void setApplicantName(String v)      { applicantName = v; }
    public String getApplicantEmail()           { return applicantEmail; }
    public void setApplicantEmail(String v)     { applicantEmail = v; }
}

// ─── Verification ──────────────────────────────────────────────────────────
class Verification {
    private int verificationId, recruiterId, adminId;
    private String licenseId, comEmail, comWebsite, verificationStatus, remarks;
    private Timestamp verifiedAt, createdAt;
    // joined
    private String recruiterName, companyName;

    public Verification() {}
    public int getVerificationId()              { return verificationId; }
    public void setVerificationId(int v)        { verificationId = v; }
    public int getRecruiterId()                 { return recruiterId; }
    public void setRecruiterId(int v)           { recruiterId = v; }
    public int getAdminId()                     { return adminId; }
    public void setAdminId(int v)               { adminId = v; }
    public String getLicenseId()                { return licenseId; }
    public void setLicenseId(String v)          { licenseId = v; }
    public String getComEmail()                 { return comEmail; }
    public void setComEmail(String v)           { comEmail = v; }
    public String getComWebsite()               { return comWebsite; }
    public void setComWebsite(String v)         { comWebsite = v; }
    public String getVerificationStatus()       { return verificationStatus; }
    public void setVerificationStatus(String v) { verificationStatus = v; }
    public String getRemarks()                  { return remarks; }
    public void setRemarks(String v)            { remarks = v; }
    public Timestamp getVerifiedAt()            { return verifiedAt; }
    public void setVerifiedAt(Timestamp v)      { verifiedAt = v; }
    public Timestamp getCreatedAt()             { return createdAt; }
    public void setCreatedAt(Timestamp v)       { createdAt = v; }
    public String getRecruiterName()            { return recruiterName; }
    public void setRecruiterName(String v)      { recruiterName = v; }
    public String getCompanyName()              { return companyName; }
    public void setCompanyName(String v)        { companyName = v; }
}

// ─── Report ────────────────────────────────────────────────────────────────
class Report {
    private int reportId, jobId, userId;
    private String reason, description, status;
    private Timestamp reportedAt;
    private String jobTitle, reporterName;

    public Report() {}
    public int getReportId()            { return reportId; }
    public void setReportId(int v)      { reportId = v; }
    public int getJobId()               { return jobId; }
    public void setJobId(int v)         { jobId = v; }
    public int getUserId()              { return userId; }
    public void setUserId(int v)        { userId = v; }
    public String getReason()           { return reason; }
    public void setReason(String v)     { reason = v; }
    public String getDescription()      { return description; }
    public void setDescription(String v){ description = v; }
    public String getStatus()           { return status; }
    public void setStatus(String v)     { status = v; }
    public Timestamp getReportedAt()    { return reportedAt; }
    public void setReportedAt(Timestamp v){ reportedAt = v; }
    public String getJobTitle()         { return jobTitle; }
    public void setJobTitle(String v)   { jobTitle = v; }
    public String getReporterName()     { return reporterName; }
    public void setReporterName(String v){ reporterName = v; }
}
