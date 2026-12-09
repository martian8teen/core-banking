package com.btfd.fraud;


import com.btfd.common.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
@Service
public class RiskEngine {
    private final BigDecimal highAmount;
    public RiskEngine(@Value("${app.high-amount:100000}") BigDecimal highAmount) { this.highAmount=highAmount; }
    public FraudResult evaluate(FraudRequest request) {
        int score=0; var reasons=new ArrayList<String>();
        if(request.amount().compareTo(highAmount)>=0){score+=30;reasons.add("HIGH_AMOUNT");}
        if(request.newBeneficiary()){score+=20;reasons.add("NEW_BENEFICIARY");}
        if(request.unusualLocation()){score+=35;reasons.add("UNUSUAL_LOCATION");}
        if(!request.recognizedDevice()){score+=35;reasons.add("UNKNOWN_DEVICE");}
        if(request.recentCount()>=5){score+=30;reasons.add("VELOCITY");}
        var decision=score>=80?FraudResult.Decision.BLOCK:score>=40?FraudResult.Decision.REVIEW_REQUIRED:FraudResult.Decision.APPROVE;
        return new FraudResult(decision,score,reasons);
    }
}
