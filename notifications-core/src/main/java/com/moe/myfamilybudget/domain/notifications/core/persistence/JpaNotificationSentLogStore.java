package com.moe.myfamilybudget.domain.notifications.core.persistence;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import com.moe.myfamilybudget.infra.jpa.workspace.WorkspaceContext;

import org.springframework.stereotype.Component;

import com.moe.myfamilybudget.domain.notifications.port.NotificationSentLogStore;

/**
 * Implémentation JPA de {@link NotificationSentLogStore} : une ligne par clé de déduplication, remplacée à
 * chaque envoi (même table qu'avant SILO-180).
 */
@Component
public class JpaNotificationSentLogStore implements NotificationSentLogStore {

    private final NotificationSentLogRepository repository;

    public JpaNotificationSentLogStore(NotificationSentLogRepository repository) {
        this.repository = repository;
    }

    @Override
    public Optional<Instant> findLastSentAt(String dedupKey) {
        UUID workspaceId = WorkspaceContext.requireCurrentWorkspaceId();
        return repository.findByWorkspaceIdAndDedupKey(workspaceId, dedupKey)
                .map(NotificationSentLogEntity::getLastSentAt);
    }

    @Override
    public void markSent(String dedupKey, Instant sentAt) {
        UUID workspaceId = WorkspaceContext.requireCurrentWorkspaceId();
        NotificationSentLogEntity entity = new NotificationSentLogEntity(dedupKey, sentAt);
        entity.setWorkspaceId(workspaceId);
        repository.save(entity);
    }
}
