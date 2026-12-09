package com.btfd.payment;
import com.btfd.common.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:sagatest;MODE=MySQL;DB_CLOSE_DELAY=-1","spring.datasource.password=","eureka.client.enabled=false","app.saga.initial-delay=3600000"})
class PaymentSagaTest {
    @Autowired PaymentSaga saga; @Autowired SagaRepository repo; @Autowired ObjectMapper json;
    @MockitoBean CorePaymentClient core; @MockitoBean SettlementClient settlement;
    PaymentRequest request(String ref){return new PaymentRequest(ref,"ACC1001",null,null,new BigDecimal("5000"),PaymentChannel.UPI,Operation.EXTERNAL_DEBIT,false,false,true);}
    void reserved() throws Exception {when(settlement.reserve(anyString(),any())).thenReturn(json.readTree("{\"state\":\"RESERVED\"}"));}
    @Test void blockedPaymentCompensatesReservation() throws Exception {
        reserved();when(core.submit(anyString(),any())).thenReturn(json.readTree("{\"status\":\"BLOCKED\"}"));when(settlement.cancel(anyString(),anyString())).thenReturn(json.readTree("{\"state\":\"CANCELLED\"}"));
        assertEquals("COMPENSATED",saga.start(request("SAGA-BLOCK")).path("sagaState").asText());
        assertEquals("COMPENSATED",saga.start(request("SAGA-BLOCK")).path("sagaState").asText());verify(settlement,times(1)).cancel(anyString(),anyString());verify(core,times(1)).submit(anyString(),any());
    }
    @Test void ambiguousTimeoutDoesNotCancelAndRetries() throws Exception {
        reserved();when(core.submit(anyString(),any())).thenThrow(new IllegalStateException("simulated timeout")).thenReturn(json.readTree("{\"status\":\"POSTED\"}"));when(settlement.confirm(anyString(),anyString())).thenReturn(json.readTree("{\"state\":\"CONFIRMED\"}"));
        assertEquals("RESERVED",saga.start(request("SAGA-TIMEOUT")).path("sagaState").asText());verify(settlement,never()).cancel(anyString(),anyString());
        assertEquals("COMPLETED",saga.status("SAGA-TIMEOUT").path("sagaState").asText());verify(settlement,times(1)).confirm(anyString(),anyString());
    }
    @Test void reviewRemainsPendingUntilCorePosts() throws Exception {
        reserved();when(core.submit(anyString(),any())).thenReturn(json.readTree("{\"status\":\"FRAUD_REVIEW\"}"),json.readTree("{\"status\":\"POSTED\"}"));when(settlement.confirm(anyString(),anyString())).thenReturn(json.readTree("{\"state\":\"CONFIRMED\"}"));
        assertEquals("WAITING_CORE",saga.start(request("SAGA-REVIEW")).path("sagaState").asText());verify(settlement,never()).confirm(anyString(),anyString());assertEquals("COMPLETED",saga.status("SAGA-REVIEW").path("sagaState").asText());
    }
}
