package com.COFREM.reqflow.service;

import com.COFREM.reqflow.entity.RequirementStatusHistory;
import com.COFREM.reqflow.enums.InternalStatus;
import com.COFREM.reqflow.repository.RequirementStatusHistoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RequirementStatusHistoryService {

    private final RequirementStatusHistoryRepository historyRepository;

    public RequirementStatusHistoryService(RequirementStatusHistoryRepository historyRepository) {
        this.historyRepository = historyRepository;
    }

    public RequirementStatusHistory create(Long requirementId,
                                           InternalStatus previousStatus,
                                           InternalStatus newStatus,
                                           String changedBy,
                                           String changeComment) {
        RequirementStatusHistory history = RequirementStatusHistory.builder()
                .requirementId(requirementId)
                .previousStatus(previousStatus)
                .newStatus(newStatus)
                .changedBy(changedBy)
                .changeComment(changeComment)
                .build();

        return historyRepository.save(history);
    }

    public List<RequirementStatusHistory> findByRequirementId(Long requirementId) {
        return historyRepository.findByRequirementIdOrderByChangedAtAsc(requirementId);
    }
}