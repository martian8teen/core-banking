package com.btfd.common;
import java.math.BigDecimal;
public record JournalLine(String ledgerAccount,String side,BigDecimal amount) {}
