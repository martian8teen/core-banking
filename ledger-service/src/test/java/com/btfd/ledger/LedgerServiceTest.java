package com.btfd.ledger;
import com.btfd.common.*;
import org.junit.jupiter.api.Test;
import org.springframework.jdbc.core.JdbcTemplate;
import java.math.BigDecimal;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class LedgerServiceTest {
    @Test void invalidJournalNeverWritesProjection(){
        var db=mock(JdbcTemplate.class);var service=new LedgerService(db);
        when(db.queryForObject("SELECT COUNT(*) FROM ledger_projection WHERE reference=?",Integer.class,"REF1")).thenReturn(0);
        var event=new BankingEvent("E1","REF1","ACC1",new BigDecimal("100"),"UPI","POSTED","BR001",List.of(new JournalLine("A","DEBIT",new BigDecimal("100"))));
        assertThrows(IllegalArgumentException.class,()->service.project(event));
        verify(db).queryForObject("SELECT COUNT(*) FROM ledger_projection WHERE reference=?",Integer.class,"REF1");verifyNoMoreInteractions(db);
    }
    @Test void duplicateReferenceDoesNotWriteAgain(){
        var db=mock(JdbcTemplate.class);var service=new LedgerService(db);
        when(db.queryForObject("SELECT COUNT(*) FROM ledger_projection WHERE reference=?",Integer.class,"REF1")).thenReturn(1);
        service.project(new BankingEvent("E1","REF1","ACC1",BigDecimal.ONE,"UPI","POSTED","BR001",List.of()));
        verify(db).queryForObject("SELECT COUNT(*) FROM ledger_projection WHERE reference=?",Integer.class,"REF1");verifyNoMoreInteractions(db);
    }
}
