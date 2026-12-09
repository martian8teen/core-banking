package com.btfd.deposit;
import com.btfd.common.*;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.mockito.Mockito.*;
class DepositServiceTest {
    @Test void depositAndWithdrawalMapToDistinctOperations(){
        var client=mock(TransactionClient.class);var service=new DepositService(client);
        var request=new CashRequest("REF1","ACC1001",new BigDecimal("1000"));
        service.deposit("Bearer demo",request);service.withdraw("Bearer demo",request);
        verify(client).submit("Bearer demo",new PaymentRequest("REF1","ACC1001",null,null,request.amount(),PaymentChannel.BRANCH,Operation.DEPOSIT,false,false,true));
        verify(client).submit("Bearer demo",new PaymentRequest("REF1","ACC1001",null,null,request.amount(),PaymentChannel.BRANCH,Operation.WITHDRAWAL,false,false,true));
    }
}
