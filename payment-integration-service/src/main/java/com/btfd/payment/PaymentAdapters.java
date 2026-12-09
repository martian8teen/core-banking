package com.btfd.payment;


import com.btfd.common.*;
import java.util.EnumMap;
import java.util.Map;
import org.springframework.stereotype.Component;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
@Component
public class PaymentAdapters {
    private final Map<PaymentChannel,ChannelAdapter> adapters=new EnumMap<>(PaymentChannel.class);
    public PaymentAdapters(){
        for(var channel:PaymentChannel.values())if(channel!=PaymentChannel.BRANCH){
            // Each registered strategy normalizes a simulated channel into the common banking contract.
            adapters.put(channel,r->new PaymentRequest(r.reference(),r.accountNumber(),null,r.cardId(),r.amount(),channel,
                channel==PaymentChannel.CREDIT_CARD?Operation.CREDIT_PURCHASE:Operation.EXTERNAL_DEBIT,r.newBeneficiary(),r.unusualLocation(),r.recognizedDevice()));
        }
    }
    public PaymentRequest normalize(PaymentChannel channel,SimulatorRequest request){
        var adapter=adapters.get(channel);if(adapter==null)throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Unsupported simulator channel");return adapter.adapt(request);
    }
}
