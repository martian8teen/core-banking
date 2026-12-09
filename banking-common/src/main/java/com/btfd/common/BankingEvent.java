package com.btfd.common;
import java.math.BigDecimal;
import java.util.List;
public record BankingEvent(String eventId,String reference,String accountNumber,BigDecimal amount,String channel,String status,String branch,List<JournalLine> journal) {}
