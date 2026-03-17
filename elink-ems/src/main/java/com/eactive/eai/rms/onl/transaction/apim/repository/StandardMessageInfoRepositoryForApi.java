package com.eactive.eai.rms.onl.transaction.apim.repository;

import java.util.Optional;

import com.eactive.eai.data.entity.onl.stdmessage.StandardMessageInfo;
import com.eactive.eai.data.jpa.BaseRepository;


public interface StandardMessageInfoRepositoryForApi extends BaseRepository<StandardMessageInfo, String> {
    Optional<StandardMessageInfo> findByEaisvcname(String eaiSvcName);

    void deleteByEaisvcname(String eaiSvcName);
}
