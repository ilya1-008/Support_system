package net.iot_systems.support_system;

import java.util.Date;

public class Ticket {

    private static int current = 0;

    int id;
    int priority;
    boolean status;
    String user;
    String[] text;
    Date creation_date;

    public Ticket(String user, String message) {
        this.id = ++current;
        this.priority = 0;
        this.status = true;
        this.user = user;
        this.text = new String[]{ message + ";;;USER" };
        this.creation_date = new Date();
    }

    Ticket(int id, int priority, boolean status, String user, String[] text, Date date) {
        this.id = id;
        this.priority = priority;
        this.status = status;
        this.user = user;
        this.text = (text == null) ? new String[0] : text;
        this.creation_date = date;
    }

    public int GetId()       { return id; }
    public int GetPriority() { return priority; }
    public void SetPriority(int priority) { this.priority = priority; }
    public boolean GetStatus() { return status; }
    public void SetStatus(boolean status) { this.status = status; }
    public String GetUser()  { return user; }
    public String[] GetText() { return text; }
    public void SetText(String[] text) { this.text = text; }
    public Date GetCreationDate() { return creation_date; }
}