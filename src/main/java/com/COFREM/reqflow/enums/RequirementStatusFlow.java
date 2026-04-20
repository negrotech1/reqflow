package com.COFREM.reqflow.enums;

import java.util.Map;
import java.util.Set;

public class RequirementStatusFlow {

    private static final Map<InternalStatus, Set<InternalStatus>> allowedTransitions = Map.of(

            InternalStatus.GLPI_IMPORTED,
            Set.of(InternalStatus.PENDING_REQUESTER_SIGNATURE),

            InternalStatus.PENDING_REQUESTER_SIGNATURE,
            Set.of(InternalStatus.PENDING_MANAGER_SIGNATURE),

            // 🔥 CAMBIO AQUÍ: ya no va a analyst_review
            InternalStatus.PENDING_MANAGER_SIGNATURE,
            Set.of(InternalStatus.PENDING_COMMITTEE_DECISION),

            // 🔥 NUEVO: decisiones del comité
            InternalStatus.PENDING_COMMITTEE_DECISION,
            Set.of(
                    InternalStatus.COMMITTEE_APPROVED,
                    InternalStatus.COMMITTEE_REJECTED,
                    InternalStatus.RETURNED_FOR_ADJUSTMENT),

            // 🔥 flujo después de comité
            InternalStatus.COMMITTEE_APPROVED,
            Set.of(InternalStatus.PENDING_DEVELOPER_ASSIGNMENT),

            InternalStatus.PENDING_DEVELOPER_ASSIGNMENT,
            Set.of(InternalStatus.FORMALIZED_ASSIGNED));

    public static boolean isValidTransition(InternalStatus from, InternalStatus to) {
        return allowedTransitions.getOrDefault(from, Set.of()).contains(to);
    }
}
