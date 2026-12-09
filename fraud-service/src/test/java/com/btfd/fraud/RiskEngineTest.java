package com.btfd.fraud;


import com.btfd.common.*;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
class RiskEngineTest {
    private final RiskEngine engine=new RiskEngine(new BigDecimal("100000"));
    @Test void normalPayment(){assertEquals(FraudResult.Decision.APPROVE,engine.evaluate(new FraudRequest(new BigDecimal("5000"),PaymentChannel.UPI,false,false,true,0)).decision());}
    @Test void reviewPayment(){assertEquals(FraudResult.Decision.REVIEW_REQUIRED,engine.evaluate(new FraudRequest(new BigDecimal("5000"),PaymentChannel.UPI,true,true,true,0)).decision());}
    @Test void blockPayment(){assertEquals(FraudResult.Decision.BLOCK,engine.evaluate(new FraudRequest(new BigDecimal("100000"),PaymentChannel.UPI,true,true,false,0)).decision());}
}
