package com.btfd.transaction;
import com.btfd.common.*;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class TransactionServiceTest {
    @Test void forwardsSameReferenceAndIdentity(){
        var client=mock(AccountClient.class);var service=new TransactionService(client);
        var request=new PaymentRequest("REF1","ACC1001","ACC1002",null,new BigDecimal("100"),PaymentChannel.BRANCH,Operation.TRANSFER,false,false,true);
        service.branch("Bearer demo",request);verify(client).submit("Bearer demo",request);
    }
    @Test void rejectsExternalChannelOnEmployeeRoute(){
        var client=mock(AccountClient.class);var service=new TransactionService(client);
        var request=new PaymentRequest("REF1","ACC1001",null,null,new BigDecimal("100"),PaymentChannel.UPI,Operation.EXTERNAL_DEBIT,false,false,true);
        assertThrows(ResponseStatusException.class,()->service.branch("Bearer demo",request));verifyNoInteractions(client);
    }
}
