package com.eactive.kakao.rolling;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.eactive.eai.data.jpa.AbstractDataService;

@Service
@Transactional
public class RollingSuffixService extends AbstractDataService<RollingSuffix, Long, RollingSuffixRepository> {

    @Autowired
    private CurrentCommitIdService currentCommitIdService;

	@Autowired
    private CurrentCommitIdRepository currentCommitIdRepository;

    public String getCurrentSuffixByCommitId(String currentCommitId) {
		return repository
				.findOne(QRollingSuffix.rollingSuffix.commitId.eq(currentCommitId))
				.map(r -> r.getSuffix())
				.orElseThrow(() -> new EntityNotFoundException("commit id를 찾을 수 없습니다 : " + currentCommitId));
	}

    public void insertRollingSuffixAndUpdateCurrentCommitId(String newCommitId) {
        RollingSuffix newRollingSuffix = createNewRollingSuffix(newCommitId);
        RollingSuffix savedRollingSuffix = repository.save(newRollingSuffix);
        updateCurrentCommitId(savedRollingSuffix);
    }

    private RollingSuffix createNewRollingSuffix(String commitId) {

        RollingSuffix lastRollingSuffix = repository.findTopByOrderByIdDesc().orElse(new RollingSuffix());

        String previousSuffix = currentCommitIdService.previousCommitId().getRollingSuffix().getSuffix();

        String newSuffix = calculateNextSuffix(currentCommitIdService.getCurrentSuffix(), previousSuffix, lastRollingSuffix.getSuffix());

        RollingSuffix newRollingSuffix = new RollingSuffix();
        newRollingSuffix.setSuffix(newSuffix);
        newRollingSuffix.setCommitId(commitId);
        return newRollingSuffix;
    }

    private void updateCurrentCommitId(RollingSuffix rollingSuffix) {
        CurrentCommitId currentCommitId = currentCommitIdRepository.findById(CurrentCommitId.CURRENT_COMMIT_ID_ID)
                .orElseThrow(() -> new RuntimeException("CurrentCommitId not found"));
        currentCommitId.setRollingSuffix(rollingSuffix);
        currentCommitIdRepository.save(currentCommitId);
    }

    private String calculateNextSuffix(String currentUsingSuffix, String previousSuffix, String lastSuffix) {
        // Current Number
        int currentUsingNumber = (currentUsingSuffix == null || currentUsingSuffix.isEmpty())
                ? -1
                : Integer.parseInt(currentUsingSuffix.replace("_", ""));

        // Previous Number
        int previousNumber = (previousSuffix == null || previousSuffix.isEmpty())
                ? -1
                : Integer.parseInt(previousSuffix.replace("_", ""));

        // LastNumber
        int lastNumber = (lastSuffix == null || lastSuffix.isEmpty())
                ? 0
                : Integer.parseInt(lastSuffix.replace("_", ""));

        // 1~5 순환하면서 current 또는 previous 와 같지 않은 첫 번호 반환
        for (int i = 1; i <= 5; i++) {
            int nextNumber = (lastNumber % 5) + 1; // 1 ~ 5 순환
            if (nextNumber != currentUsingNumber && nextNumber != previousNumber) {
                return String.format("_%02d", nextNumber);
            }
            lastNumber++; // 다음 숫자 시도
        }

        throw new IllegalStateException("Unable to calculate next suffix");
    }
    
    public String insertRollingSuffix(String newCommitId) {
        RollingSuffix newRollingSuffix = createNewRollingSuffix(newCommitId);
        return repository.save(newRollingSuffix).getSuffix();
    }
    
    public void changeCurrentCommitId(String commitId) {
        changeCurrentCommitId(commitId, false);
    }

    public void changeCurrentCommitId(String commitId, boolean rollback) {

        // Current Validation
        CurrentCommitId currentCommitId = currentCommitIdService.currentCommitId();
        if (currentCommitId.getRollingSuffix().getCommitId().equals(commitId)) {
            // 같은 commitId 재배포
            return;
        }

        // Rollback Validation
        if (rollback) {
            boolean isPreviousCommitId = currentCommitIdService.previousCommitId().getRollingSuffix().getCommitId().equals(commitId);
            if (!isPreviousCommitId) {
                throw new RuntimeException("직전 배포버전이 아닙니다.");
            }
        }

        // Previous Backup
        CurrentCommitId previousCommitId = currentCommitIdService.previousCommitId();
        previousCommitId.setRollingSuffix(currentCommitId.getRollingSuffix());
        currentCommitIdService.save(previousCommitId);

        // Latest Validation
        if (!rollback && !isLatestRollingSuffix(commitId)) {
            throw new RuntimeException("최신 배포버전이 아닙니다.");
        }

        // Change
        RollingSuffix targetRollingSuffix = repository.findOne(QRollingSuffix.rollingSuffix.commitId.eq(commitId))
                .orElseThrow(() -> new EntityNotFoundException("RollingSuffix not found with commitId: " + commitId));
        updateCurrentCommitId(targetRollingSuffix);
    }

    private boolean isLatestRollingSuffix(String commitId) {

        RollingSuffix findByCommitId = repository.findOne(QRollingSuffix.rollingSuffix.commitId.eq(commitId))
                .orElse(null);

        if (findByCommitId == null) {
            return false;
        }

        RollingSuffix latest = repository.findTopByOrderByIdDesc()
                .orElseThrow(() -> new EntityNotFoundException("Top ID RollingSuffix was not found"));

        return latest.getId().equals(findByCommitId.getId());
    }

}
