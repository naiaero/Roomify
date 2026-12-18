package model;

public abstract class User {
    private final int id;
    private final String username;
    private String nama;
    private String noHp;

    protected User(int id, String username, String nama, String noHp) {
        this.id = id;
        this.username = username;
        this.nama = nama;
        this.noHp = noHp;
    }

    public abstract String getRole();
    public abstract double getDiskon();

    public int getId() { return id; }
    public String getUsername() { return username; }
    public String getNama() { return nama; }
    public String getNoHp() { return noHp; }
    public void setNama(String nama) { this.nama = nama; }
    public void setNoHp(String noHp) { this.noHp = noHp; }
}