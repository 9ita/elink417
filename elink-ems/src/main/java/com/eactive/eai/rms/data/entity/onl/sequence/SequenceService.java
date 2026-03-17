package com.eactive.eai.rms.data.entity.onl.sequence;

import com.eactive.eai.data.jpa.AbstractDataService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class SequenceService extends AbstractDataService<SequenceEntity, String, SequenceRepository> {

}