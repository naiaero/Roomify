package model;

public class Admin extends User {
    public Admin(int id, String username, String nama, String noHp) { super(id, username, nama, noHp); }
    @Override public String getRole() { return "ADMIN"; }
    @Override public double getDiskon() { return 0; }
}
