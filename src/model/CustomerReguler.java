package model;

public class CustomerReguler extends User {
    public CustomerReguler(int id, String username, String nama, String noHp) { super(id, username, nama, noHp); }
    @Override public String getRole() { return "REGULER"; }
    @Override public double getDiskon() { return 0; }
}
