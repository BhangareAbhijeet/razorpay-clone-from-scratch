package com.knk.RozarPayDummy.common;

public class Idempotency {
    private Idempotency(){}
    public static void validate(String key){
        if(key==null||!key.matches("[A-Za-z0-9_-]{8,100}")){
            throw ApiException.bad("idenmpotency must be contains 8-100 digit underscore hyphens");
        }
    }
}
