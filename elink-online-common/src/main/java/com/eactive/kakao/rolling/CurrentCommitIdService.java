package com.eactive.kakao.rolling;

import com.eactive.eai.data.jpa.AbstractDataService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityNotFoundException;

@Service
@Transactional
public class CurrentCommitIdService extends AbstractDataService<CurrentCommitId, Long, CurrentCommitIdRepository> {

	@Value("#{systemEnvironment['COMMIT_ID'] ?: systemProperties['COMMIT_ID']}")
	private String systemCommitId;

	public CurrentCommitId currentCommitId() {
		return repository.findById(CurrentCommitId.CURRENT_COMMIT_ID_ID)
				.orElseThrow(() -> new EntityNotFoundException("CurrentCommitId가 없습니다."));
	}

	public String getCurrentSuffix() {
		return currentCommitId().getRollingSuffix().getSuffix();
	}

	public String getCurrentCommitId() {
		return currentCommitId().getRollingSuffix().getCommitId();
	}

	public CurrentCommitId previousCommitId() {
		return repository.findById(CurrentCommitId.PREVIOUS_COMMIT_ID_ID)
				.orElseThrow(() -> new EntityNotFoundException("PreviousCommitId가 없습니다."));
	}

	public String getPreviousSuffix() {
		return previousCommitId().getRollingSuffix().getSuffix();
	}

	public String getPreviousCommitId() {
		return previousCommitId().getRollingSuffix().getCommitId();
	}

	public String getSystemCommitId() {
		return systemCommitId;
	}

}
