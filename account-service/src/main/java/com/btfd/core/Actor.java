package com.btfd.core;


import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
public record Actor(String id,String role,String branch) {
    public static Actor from(Jwt jwt){return new Actor(jwt.getSubject(),jwt.getClaimAsString("role"),jwt.getClaimAsString("branch"));}
    public static Actor network(){return new Actor("PAYMENT_SWITCH","NETWORK","*");}
    public boolean global(){return "AUDITOR".equals(role)||"FRAUD_ANALYST".equals(role)||"NETWORK".equals(role);}
    public void requireBranch(String accountBranch){if(!global()&&!accountBranch.equals(branch))throw new ResponseStatusException(HttpStatus.FORBIDDEN,"Outside assigned branch");}
}
