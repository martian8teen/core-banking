package com.btfd.payment;
import java.util.*;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
@Repository
public class SagaRepository {
    public record Saga(String reference,String requestJson,String state,String coreResponse,String lastError) {}
    private final JdbcTemplate db;public SagaRepository(JdbcTemplate db){this.db=db;}
    public Saga create(String ref,String request){
        try {db.update("INSERT INTO payment_sagas(reference,request_json,state) VALUES(?,?,?)",ref,request,"NEW");}catch(DuplicateKeyException ignored){}
        return get(ref);
    }
    private Saga map(java.sql.ResultSet r,int i)throws java.sql.SQLException{return new Saga(r.getString("reference"),r.getString("request_json"),r.getString("state"),r.getString("core_response"),r.getString("last_error"));}
    public Saga get(String ref){return db.query("SELECT * FROM payment_sagas WHERE reference=?",this::map,ref).stream().findFirst().orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Saga not found"));}
    public void advance(String ref,String state,String response){db.update("UPDATE payment_sagas SET state=?,core_response=?,last_error=NULL,updated_at=CURRENT_TIMESTAMP WHERE reference=?",state,response,ref);}
    public void error(String ref,String message){db.update("UPDATE payment_sagas SET last_error=?,updated_at=CURRENT_TIMESTAMP WHERE reference=?",message,ref);}
    public List<String> pending(){return db.queryForList("SELECT reference FROM payment_sagas WHERE state NOT IN ('COMPLETED','COMPENSATED','MANUAL_REVIEW') ORDER BY updated_at LIMIT 25",String.class);}
}
