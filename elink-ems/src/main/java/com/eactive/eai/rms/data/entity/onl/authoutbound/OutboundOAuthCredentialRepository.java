package com.eactive.eai.rms.data.entity.onl.authoutbound;

import com.eactive.eai.data.entity.onl.authoutbound.OutboundOAuthCredential;
import com.eactive.eai.data.entity.onl.messagekey.MessageKey;
import com.eactive.eai.data.entity.onl.messagekey.MessageKeyId;
import com.eactive.eai.data.jpa.BaseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
interface OutboundOAuthCredentialRepository extends BaseRepository<OutboundOAuthCredential, String> {
}
