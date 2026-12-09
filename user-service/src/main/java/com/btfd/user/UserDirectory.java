package com.btfd.user;
import java.util.Optional;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.boot.CommandLineRunner;
@Service
public class UserDirectory implements CommandLineRunner {
    private final UserRepository users;
    private final BCryptPasswordEncoder encoder=new BCryptPasswordEncoder();
    public UserDirectory(UserRepository users){this.users=users;}
    public Optional<UserAccount> authenticate(String username,String password){return users.findById(username).filter(user->encoder.matches(password,user.passwordHash()));}
    public void run(String... args){
        seed("teller","EMP001","TELLER","BR001");seed("manager","EMP002","MANAGER","BR001");
        seed("manager2","EMP003","MANAGER","BR001");seed("fraud","EMP004","FRAUD_ANALYST","HO001");
        seed("auditor","EMP005","AUDITOR","HO001");seed("teller2","EMP006","TELLER","BR002");
    }
    private void seed(String username,String id,String role,String branch){if(!users.existsById(username))users.save(new UserAccount(username,id,encoder.encode("Demo@12345"),role,branch));}
}
