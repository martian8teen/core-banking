package com.btfd.common;


import java.util.List;
public record FraudResult(Decision decision,int score,List<String> reasons) {
    public enum Decision { APPROVE, REVIEW_REQUIRED, BLOCK }
}
