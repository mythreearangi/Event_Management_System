package com.eventmgmt.model;
import org.json.JSONObject;
public class Registration {
    private int id, eventId, studentId;
    private String registrationDate, status, studentName, studentEmail, eventName; // last three: join columns
    public int getId() { return id; }                 public void setId(int v) { id = v; }
    public int getEventId() { return eventId; }       public void setEventId(int v) { eventId = v; }
    public int getStudentId() { return studentId; }   public void setStudentId(int v) { studentId = v; }
    public String getRegistrationDate() { return registrationDate; } public void setRegistrationDate(String v) { registrationDate = v; }
    public String getStatus() { return status; }      public void setStatus(String v) { status = v; }
    public String getStudentName() { return studentName; }   public void setStudentName(String v) { studentName = v; }
    public String getStudentEmail() { return studentEmail; } public void setStudentEmail(String v) { studentEmail = v; }
    public String getEventName() { return eventName; }       public void setEventName(String v) { eventName = v; }
    public JSONObject toJson() {
        return new JSONObject().put("id", id).put("eventId", eventId).put("studentId", studentId)
            .put("registrationDate", registrationDate).put("status", status)
            .put("studentName", studentName).put("studentEmail", studentEmail).put("eventName", eventName);
    }
}
