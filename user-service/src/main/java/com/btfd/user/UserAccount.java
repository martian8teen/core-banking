package com.btfd.user;
import jakarta.persistence.*;
@Entity @Table(name="bank_users")
public class UserAccount {
    @Id private String username;
    @Column(nullable=false,unique=true) private String userId;
    @Column(nullable=false) private String passwordHash;
    @Column(nullable=false) private String role;
    @Column(nullable=false) private String branch;
    protected UserAccount() {}
    public UserAccount(String username,String userId,String passwordHash,String role,String branch){this.username=username;this.userId=userId;this.passwordHash=passwordHash;this.role=role;this.branch=branch;}
    public String id(){return userId;}
    public String passwordHash(){return passwordHash;}
    public String role(){return role;}
    public String branch(){return branch;}
}
