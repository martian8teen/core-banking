package com.btfd.customer;
import com.btfd.common.CustomerProfile;
import java.util.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
@Repository
public class CustomerRepository {
    private final JdbcTemplate db;
    public CustomerRepository(JdbcTemplate db){this.db=db;}
    public CustomerProfile get(String id){return db.query("SELECT * FROM customers WHERE id=?",(r,i)->new CustomerProfile(r.getString("id"),r.getString("full_name"),r.getString("branch"),r.getString("kyc_status")),id).stream().findFirst().orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Customer not found"));}
    public List<Map<String,Object>> list(String branch,boolean global){return global?db.queryForList("SELECT * FROM customers ORDER BY id"):db.queryForList("SELECT * FROM customers WHERE branch=? ORDER BY id",branch);}
    public void create(String id,String name,String branch,String kyc){db.update("INSERT INTO customers VALUES(?,?,?,?)",id,name,branch,kyc);}
    public void verify(String id){db.update("UPDATE customers SET kyc_status='VERIFIED' WHERE id=?",id);}
    public void audit(String id,String actor,String action){db.update("INSERT INTO customer_audit(id,customer_id,actor,action) VALUES(?,?,?,?)",UUID.randomUUID().toString(),id,actor,action);}
    public void seed(String id,String name,String branch){if(db.queryForObject("SELECT COUNT(*) FROM customers WHERE id=?",Integer.class,id)==0)create(id,name,branch,"VERIFIED");}
}
