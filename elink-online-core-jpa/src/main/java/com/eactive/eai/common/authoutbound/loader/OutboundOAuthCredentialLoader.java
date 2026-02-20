package com.eactive.eai.common.authoutbound.loader;

import com.eactive.eai.data.entity.onl.authoutbound.OutboundOAuthCredential;
import com.eactive.eai.data.jpa.AbstractDataLoader;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class OutboundOAuthCredentialLoader extends AbstractDataLoader<OutboundOAuthCredential, String, OutboundOAuthCredentialLoaderRepository> {

    public List<OutboundOAuthCredential> findAllByUseYn(String useYn){
        return this.repository.findAllByUseYn(useYn);
    }
}