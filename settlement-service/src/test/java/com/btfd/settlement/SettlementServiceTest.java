package com.btfd.settlement;
import com.btfd.common.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest(properties={"spring.datasource.url=jdbc:h2:mem:settlementtest;MODE=MySQL;DB_CLOSE_DELAY=-1","spring.datasource.password=","eureka.client.enabled=false"})
class SettlementServiceTest {
    @Autowired SettlementService service;
    @Test void cancelIsIdempotentAndTerminal(){var request=new SettlementReservation("TEST-CANCEL",new BigDecimal("100"),PaymentChannel.UPI);assertEquals("RESERVED",service.reserve(request).state());assertEquals("RESERVED",service.reserve(request).state());assertEquals("CANCELLED",service.finish(request.reference(),false).state());assertEquals("CANCELLED",service.finish(request.reference(),false).state());assertThrows(org.springframework.web.server.ResponseStatusException.class,()->service.finish(request.reference(),true));}
}
