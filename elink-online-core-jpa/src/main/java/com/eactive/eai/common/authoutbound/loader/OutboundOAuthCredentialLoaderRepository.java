package com.eactive.eai.common.authoutbound.loader;

import com.eactive.eai.data.DataLoaderRepository;
import com.eactive.eai.data.entity.onl.authoutbound.OutboundOAuthCredential;
import com.eactive.eai.data.jpa.BaseRepository;

import java.util.List;

public interface OutboundOAuthCredentialLoaderRepository extends DataLoaderRepository<OutboundOAuthCredential>, BaseRepository<OutboundOAuthCredential, String> {

    List<OutboundOAuthCredential>findAllByUseYn(String useYn);
}