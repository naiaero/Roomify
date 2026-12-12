package model;

public class CustomerMember extends User {
    public CustomerMember(int id, String username, String nama, String noHp) { super(id, username, nama, noHp); }
    @Override public String getRole() { return "MEMBER"; }
    @Override public double getDiskon() { return 0.15; }
}