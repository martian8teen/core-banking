package com.btfd.core;


import com.btfd.common.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:coretest;MODE=MySQL;DB_CLOSE_DELAY=-1","spring.datasource.password=","server.port=0","eureka.client.enabled=false","app.outbox.enabled=false"})
@Transactional
class PaymentServiceTest {
    @Autowired org.springframework.jdbc.core.JdbcTemplate db;@Autowired PaymentService service;@Autowired BankingRepository repo;@MockitoBean FraudClient fraud;
    private final Actor teller=new Actor("EMP001","TELLER","BR001");
    private final Actor manager=new Actor("EMP002","MANAGER","BR001");
    private void approve(){when(fraud.evaluate(any())).thenReturn(new FraudResult(FraudResult.Decision.APPROVE,0,List.of()));}
    private PaymentRequest req(String id,String amount,PaymentChannel channel,Operation op,String target,String card){return new PaymentRequest(id,"ACC1001",target,card,new BigDecimal(amount),channel,op,false,false,true);}
    @Test void transferIsAtomicAndIdempotent(){approve();var r=req("TEST-T1","5000",PaymentChannel.BRANCH,Operation.TRANSFER,"ACC1002",null);assertEquals("POSTED",service.submit(r,teller).status());assertEquals("POSTED",service.submit(r,teller).status());assertEquals(0,new BigDecimal("95000").compareTo(repo.account("ACC1001").balance()));assertEquals(0,new BigDecimal("25000").compareTo(repo.account("ACC1002").balance()));assertEquals(2,repo.ledger(r.reference()).size());assertEquals(1,db.queryForObject("SELECT COUNT(*) FROM banking_outbox WHERE reference=?",Integer.class,r.reference()));}
    @Test void approvalDoesNotPostUntilChecker(){approve();var r=req("TEST-T2","50000",PaymentChannel.BRANCH,Operation.WITHDRAWAL,null,null);assertEquals("PENDING_APPROVAL",service.submit(r,teller).status());assertEquals(0,new BigDecimal("100000").compareTo(repo.account("ACC1001").balance()));assertEquals("POSTED",service.decide(r.reference(),manager,true,false).status());}
    @Test void blockedPaymentDoesNotDebit(){when(fraud.evaluate(any())).thenReturn(new FraudResult(FraudResult.Decision.BLOCK,100,List.of("TEST")));var r=req("TEST-T3","5000",PaymentChannel.UPI,Operation.EXTERNAL_DEBIT,null,null);assertEquals("BLOCKED",service.submit(r,Actor.network()).status());assertEquals(0,new BigDecimal("100000").compareTo(repo.account("ACC1001").balance()));assertTrue(repo.ledger(r.reference()).isEmpty());}
    @Test void creditCardDoesNotDebitSavings(){approve();var r=req("TEST-T4","3000",PaymentChannel.CREDIT_CARD,Operation.CREDIT_PURCHASE,null,"CREDIT1001");assertEquals("POSTED",service.submit(r,Actor.network()).status());assertEquals(0,new BigDecimal("100000").compareTo(repo.account("ACC1001").balance()));assertEquals(0,new BigDecimal("3000").compareTo(repo.card("CREDIT1001").used()));}
    @Test void insufficientBalanceRejected(){approve();var r=req("TEST-T5","200000",PaymentChannel.UPI,Operation.EXTERNAL_DEBIT,null,null);assertEquals("REJECTED",service.submit(r,Actor.network()).status());assertTrue(repo.ledger(r.reference()).isEmpty());}
    @Test void branchIsolation(){approve();var r=req("TEST-T6","1000",PaymentChannel.BRANCH,Operation.WITHDRAWAL,null,null);assertThrows(org.springframework.web.server.ResponseStatusException.class,()->service.submit(r,new Actor("EMP006","TELLER","BR002")));}
}
