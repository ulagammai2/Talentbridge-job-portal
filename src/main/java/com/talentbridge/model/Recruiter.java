package com.talentbridge.model;

import java.sql.Timestamp;

public class Recruiter {
    private int recruiterId;
    private String recruiterName, email, password, phoneNo, designation;
    private String companyName, companyEmail, address, status;
    private Timestamp createdAt;

    public Recruiter() {}

    public int getRecruiterId()                { return recruiterId; }
    public void setRecruiterId(int v)          { recruiterId = v; }
    public String getRecruiterName()           { return recruiterName; }
    public void setRecruiterName(String v)     { recruiterName = v; }
    public String getEmail()                   { return email; }
    public void setEmail(String v)             { email = v; }
    public String getPassword()                { return password; }
    public void setPassword(String v)          { password = v; }
    public String getPhoneNo()                 { return phoneNo; }
    public void setPhoneNo(String v)           { phoneNo = v; }
    public String getDesignation()             { return designation; }
    public void setDesignation(String v)       { designation = v; }
    public String getCompanyName()             { return companyName; }
    public void setCompanyName(String v)       { companyName = v; }
    public String getCompanyEmail()            { return companyEmail; }
    public void setCompanyEmail(String v)      { companyEmail = v; }
    public String getAddress()                 { return address; }
    public void setAddress(String v)           { address = v; }
    public String getStatus()                  { return status; }
    public void setStatus(String v)            { status = v; }
    public Timestamp getCreatedAt()            { return createdAt; }
    public void setCreatedAt(Timestamp v)      { createdAt = v; }
}
