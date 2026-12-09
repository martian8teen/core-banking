package com.btfd.user;


import com.btfd.common.JwtSupport;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserDirectory directory;
    private final String secret;
    public AuthController(UserDirectory directory,@Value("${app.jwt-secret}") String secret) {this.directory=directory;this.secret=secret;}
    public record Login(@NotBlank @Size(max=50) String username,@NotBlank @Size(max=72) String password) {}
    public record Token(String accessToken,String userId,String role,String branch,int expiresIn) {}
    @PostMapping("/login") public Token login(@Valid @RequestBody Login request) {
        var e=directory.authenticate(request.username(),request.password()).orElseThrow(()->new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Invalid login"));
        return new Token(JwtSupport.issue(secret,e.id(),e.role(),e.branch()),e.id(),e.role(),e.branch(),1800);
    }
}
