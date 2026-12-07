package com.eventmgmt.model;
import org.json.JSONObject;
public class Student {
    private int id;
    private String name, email, department;
    public int getId() { return id; }                  public void setId(int v) { id = v; }
    public String getName() { return name; }           public void setName(String v) { name = v; }
    public String getEmail() { return email; }         public void setEmail(String v) { email = v; }
    public String getDepartment() { return department; } public void setDepartment(String v) { department = v; }
    public JSONObject toJson() { return new JSONObject().put("id", id).put("name", name).put("email", email).put("department", department); }
}
