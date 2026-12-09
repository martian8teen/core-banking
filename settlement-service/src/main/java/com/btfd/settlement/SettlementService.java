package com.btfd.settlement;
import com.btfd.common.SettlementReservation;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
@Service
public class SettlementService {
    public record Reservation(String reference,BigDecimal amount,String channel,String state) {}
    private final JdbcTemplate db;public SettlementService(JdbcTemplate db){this.db=db;}
    @Transactional public Reservation reserve(SettlementReservation request){
        // A repeated reference is safe; the payload must remain unchanged.
        try {db.update("INSERT INTO settlement_reservations VALUES(?,?,?,?)",request.reference(),request.amount(),request.channel().name(),"RESERVED");}
        catch(org.springframework.dao.DuplicateKeyException ignored){}
        var row=get(request.reference(),true);
        if(row.amount().compareTo(request.amount())!=0||!row.channel().equals(request.channel().name()))throw conflict("Reservation payload mismatch");
        return row;
    }
    @Transactional public Reservation finish(String ref,boolean confirm){
        var row=get(ref,true);String target=confirm?"CONFIRMED":"CANCELLED";
        if(row.state().equals(target))return row;
        if(!row.state().equals("RESERVED"))throw conflict("Terminal reservation cannot change");
        db.update("UPDATE settlement_reservations SET state=? WHERE reference=?",target,ref);return get(ref,false);
    }
    private Reservation get(String ref,boolean lock){return db.query("SELECT * FROM settlement_reservations WHERE reference=?"+(lock?" FOR UPDATE":""),(r,i)->new Reservation(r.getString("reference"),r.getBigDecimal("amount"),r.getString("channel"),r.getString("state")),ref).stream().findFirst().orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Reservation not found"));}
    private ResponseStatusException conflict(String message){return new ResponseStatusException(HttpStatus.CONFLICT,message);}
}
