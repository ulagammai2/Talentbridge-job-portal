package com.talentbridge.model;

import java.sql.Timestamp;

// ─── Admin ────────────────────────────────────────────────────────────────
public class Admin {
    private int adminId;
    private String adminName, email, password, phoneNo, role;
    private Timestamp createdAt;

    public Admin() {}
    public int getAdminId()              { return adminId; }
    public void setAdminId(int v)        { adminId = v; }
    public String getAdminName()         { return adminName; }
    public void setAdminName(String v)   { adminName = v; }
    public String getEmail()             { return email; }
    public void setEmail(String v)       { email = v; }
    public String getPassword()          { return password; }
    public void setPassword(String v)    { password = v; }
    public String getPhoneNo()           { return phoneNo; }
    public void setPhoneNo(String v)     { phoneNo = v; }
    public String getRole()              { return role; }
    public void setRole(String v)        { role = v; }
    public Timestamp getCreatedAt()      { return createdAt; }
    public void setCreatedAt(Timestamp v){ createdAt = v; }
}
