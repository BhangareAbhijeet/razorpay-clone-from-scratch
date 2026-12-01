package com.knk.RozarPayDummy.merchant;

import com.knk.RozarPayDummy.common.ApiException;
import com.knk.RozarPayDummy.common.Ids;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Set;

@Service
public class MerchantService {
    private final MerchantRepository merchantRepository;
    private final Set<String> allowedHosts;

    public MerchantService(MerchantRepository merchantRepository, @Value("${app.webhook-hosts}") String hosts) {
        this.merchantRepository = merchantRepository;
        this.allowedHosts = Set.of(hosts.split(","));
    }

    public static String hash(String value){
        try{
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8)));

        }catch (NoSuchAlgorithmException e){
            throw new IllegalStateException(e);
        }
    }
    @Transactional
    public MerchantDtos.Registered register(MerchantDtos.Register r){
        Merchant m=new Merchant();
        m.id= Ids.next("mer");
        m.name=r.name();
        m.email=r.email();
        String key=Ids.next("fp_test");
        m.apiKeyHash=hash(key);
        m.webhookSecret=Ids.next("whsec");
        merchantRepository.save(m);
        return new MerchantDtos.Registered(m,key,m.webhookSecret);
    }

    public Merchant authenticate(String key){
        if(key==null||key.isBlank()){
            throw new ApiException(HttpStatus.UNAUTHORIZED,"A valid x-api-key is required");
        }
        return merchantRepository.findByApiKeyHash(hash(key)).orElseThrow(()->new ApiException(HttpStatus.UNAUTHORIZED,"invalid api keys"));
    }

    public Merchant lock(String id){
        return merchantRepository.lockById(id).orElseThrow(()-> ApiException.missing("missing"));
    }
    public Merchant update(String id,MerchantDtos.Update u){
        Merchant m=lock(id);
        validate(u.webhookUrl());
        m.name=u.name();
        m.email=u.email();
        m.webhookUrl=u.webhookUrl();
        return m;
    }
    public void validate(String value){
        if(value==null||value.isBlank()) return;
        try{
            URI u= URI.create(value);
            if(!Set.of("http","https").contains(u.getScheme())
            ||!allowedHosts.contains(u.getHost()) ||
             u.getUserInfo()!=null
            ||u.getFragment()!=null
            ){
                throw new IllegalStateException();
            }

        }catch (Exception e){
            throw ApiException.bad("webhook must be http(s) and allowed host");
        }
    }
}
