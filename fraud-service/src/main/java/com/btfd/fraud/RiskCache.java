package com.btfd.fraud;
import com.btfd.common.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.HexFormat;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
@Service
public class RiskCache {
    private final RiskEngine engine;private final StringRedisTemplate redis;private final ObjectMapper mapper;private final String policy;
    public RiskCache(RiskEngine engine,StringRedisTemplate redis,ObjectMapper mapper,@Value("${app.high-amount:100000}") String policy){this.engine=engine;this.redis=redis;this.mapper=mapper;this.policy=policy;}
    public FraudResult evaluate(FraudRequest request){
        String key;
        try {key="btfd:v6:risk:v1:"+HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest((policy+":"+mapper.writeValueAsString(request)).getBytes(StandardCharsets.UTF_8)));}
        catch(Exception ex){return engine.evaluate(request);}
        try {String cached=redis.opsForValue().get(key);if(cached!=null){var result=mapper.readValue(cached,FraudResult.class);if(result.decision()!=null&&result.reasons()!=null)return result;}}catch(Exception ex){org.slf4j.LoggerFactory.getLogger(getClass()).debug("Redis read failed; evaluating directly",ex);}
        var result=engine.evaluate(request);
        try {redis.opsForValue().set(key,mapper.writeValueAsString(result),Duration.ofSeconds(30));}catch(Exception ex){org.slf4j.LoggerFactory.getLogger(getClass()).debug("Redis write failed",ex);}
        return result;
    }
}
