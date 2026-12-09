package com.btfd.card;
import com.btfd.common.CardRequest;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import org.springframework.web.server.ResponseStatusException;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
class CardServiceTest {
    @Test void debitCardCannotHaveCreditLimit(){var client=mock(AccountClient.class);var service=new CardService(client);assertThrows(ResponseStatusException.class,()->service.issue("Bearer demo",new CardRequest("C1","A1","DEBIT",BigDecimal.ONE)));verifyNoInteractions(client);}
}
