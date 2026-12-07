package com.eventmgmt.model;
import org.json.JSONObject;
public class Event {
    private int id, capacity, registered;
    private String name, date, venue, createdAt;
    public int getId() { return id; }                 public void setId(int v) { id = v; }
    public String getName() { return name; }          public void setName(String v) { name = v; }
    public String getDate() { return date; }          public void setDate(String v) { date = v; }
    public String getVenue() { return venue; }        public void setVenue(String v) { venue = v; }
    public int getCapacity() { return capacity; }     public void setCapacity(int v) { capacity = v; }
    public int getRegistered() { return registered; } public void setRegistered(int v) { registered = v; }
    public String getCreatedAt() { return createdAt; } public void setCreatedAt(String v) { createdAt = v; }
    public JSONObject toJson() {
        return new JSONObject().put("id", id).put("name", name).put("date", date).put("venue", venue)
            .put("capacity", capacity).put("registered", registered).put("createdAt", createdAt);
    }
    @Override public String toString() { return "Event{id=" + id + ", name='" + name + "', date='" + date + "', venue='" + venue + "', capacity=" + capacity + "}"; }
}
