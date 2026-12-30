package com.moe.myfamilybudget.domain.notifications.core.persistence;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface NotificationSentLogRepository extends JpaRepository<NotificationSentLogEntity, String> {

    Optional<NotificationSentLogEntity> findByWorkspaceIdAndDedupKey(UUID workspaceId, String dedupKey);
}
