package com.btfd.payment;
import com.btfd.common.*;
import com.fasterxml.jackson.databind.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.Set;
@Service
public class PaymentSaga {
    private final SagaRepository repo;private final CorePaymentClient core;private final SettlementClient settlement;private final ObjectMapper json;private final String secret;
    public PaymentSaga(SagaRepository repo,CorePaymentClient core,SettlementClient settlement,ObjectMapper json,@Value("${app.internal-secret}")String secret){this.repo=repo;this.core=core;this.settlement=settlement;this.json=json;this.secret=secret;}
    // Demo uses one orchestrator instance. Synchronization coordinates HTTP and scheduled retry in this JVM.
    public synchronized JsonNode start(PaymentRequest request){
        if((request.channel()==PaymentChannel.CREDIT_CARD||request.channel()==PaymentChannel.DEBIT_CARD)!=(request.cardId()!=null))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Card ID required only for card channels");
        var normalized=new PaymentRequest(request.reference(),request.accountNumber(),request.targetAccount(),request.cardId(),request.amount().stripTrailingZeros(),request.channel(),request.operation(),request.newBeneficiary(),request.unusualLocation(),request.recognizedDevice());
        var row=repo.create(request.reference(),encode(normalized));
        if(!row.requestJson().equals(encode(normalized)))throw new ResponseStatusException(HttpStatus.CONFLICT,"Reference already used with different request");
        return advance(row.reference());
    }
    public synchronized JsonNode status(String ref){return advance(ref);}
    @Scheduled(initialDelayString="${app.saga.initial-delay:5000}",fixedDelayString="${app.saga.retry-delay:5000}") public void retry(){for(String ref:repo.pending())try{status(ref);}catch(RuntimeException ignored){/* Error persisted per saga. */}}
    private JsonNode advance(String ref){
        var row=repo.get(ref);
        if(Set.of("COMPLETED","COMPENSATED","MANUAL_REVIEW").contains(row.state()))return response(row);
        try {
            var request=json.readValue(row.requestJson(),PaymentRequest.class);
            if(row.state().equals("NEW")){
                var reservation=settlement.reserve(secret,new SettlementReservation(ref,request.amount(),request.channel()));
                if(!"RESERVED".equals(reservation.path("state").asText()))throw new IllegalStateException("Unexpected reservation state");
                repo.advance(ref,"RESERVED",null);row=repo.get(ref);
            }
            if(row.state().equals("RESERVED")||row.state().equals("WAITING_CORE")){
                // Repeating an identical command is safe even if the prior HTTP response was lost.
                JsonNode result=core.submit(secret,request);
                String status=result.path("status").asText();
                String next=switch(status){case "POSTED"->"CONFIRM_PENDING";case "BLOCKED","REJECTED"->"CANCEL_PENDING";case "FRAUD_REVIEW","PENDING_APPROVAL"->"WAITING_CORE";default->throw new IllegalStateException("Unknown core state");};
                repo.advance(ref,next,result.toString());row=repo.get(ref);
            }
            if(row.state().equals("CONFIRM_PENDING")){
                if(!"CONFIRMED".equals(settlement.confirm(secret,ref).path("state").asText()))throw new IllegalStateException("Confirmation not acknowledged");
                repo.advance(ref,"COMPLETED",row.coreResponse());
            } else if(row.state().equals("CANCEL_PENDING")){
                if(!"CANCELLED".equals(settlement.cancel(secret,ref).path("state").asText()))throw new IllegalStateException("Compensation not acknowledged");
                repo.advance(ref,"COMPENSATED",row.coreResponse());
            }
        } catch(Exception ex){
            // Never cancel on a timeout or an ambiguous posting result. A confirmed debit must not be lost.
            repo.error(ref,ex.getClass().getSimpleName());
            var current=repo.get(ref);
            if(current.state().equals("RESERVED") && definiteClientError(ex)){repo.advance(ref,"MANUAL_REVIEW",current.coreResponse());repo.error(ref,"Definite client error; inspect core and reservation before manual resolution");}
        }
        return response(repo.get(ref));
    }
    private boolean definiteClientError(Throwable ex){for(Throwable t=ex;t!=null;t=t.getCause())if(t instanceof feign.FeignException f && Set.of(400,404,409).contains(f.status()))return true;return false;}
    private JsonNode response(SagaRepository.Saga row){
        var result=json.createObjectNode();
        if(row.coreResponse()!=null)try{result.setAll((com.fasterxml.jackson.databind.node.ObjectNode)json.readTree(row.coreResponse()));}catch(Exception ex){throw new IllegalStateException(ex);}
        if(!result.has("status"))result.put("status","PENDING");result.put("reference",row.reference());result.put("sagaState",row.state());if(row.lastError()!=null)result.put("lastError",row.lastError());return result;
    }
    private String encode(PaymentRequest request){try{return json.writeValueAsString(request);}catch(Exception ex){throw new IllegalStateException(ex);}}
}
