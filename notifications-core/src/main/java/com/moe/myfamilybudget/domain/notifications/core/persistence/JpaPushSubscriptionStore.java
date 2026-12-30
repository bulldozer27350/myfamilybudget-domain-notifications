package com.moe.myfamilybudget.domain.notifications.core.persistence;

import java.util.List;
import java.util.UUID;

import com.moe.myfamilybudget.infra.jpa.workspace.WorkspaceContext;

import org.springframework.stereotype.Component;

import com.moe.myfamilybudget.domain.notifications.model.PushSubscriptionModel;
import com.moe.myfamilybudget.domain.notifications.port.PushSubscriptionStore;

/**
 * Implémentation JPA de {@link PushSubscriptionStore} (même table qu'avant SILO-180).
 */
@Component
public class JpaPushSubscriptionStore implements PushSubscriptionStore {

    private final PushSubscriptionRepository repository;

    public JpaPushSubscriptionStore(PushSubscriptionRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<PushSubscriptionModel> findAll() {
        UUID workspaceId = WorkspaceContext.requireCurrentWorkspaceId();
        return repository.findAllByWorkspaceId(workspaceId).stream()
                .map(e -> new PushSubscriptionModel(e.getId(), e.getEndpoint(), e.getP256dh(), e.getAuth(),
                        e.getCreatedAt()))
                .toList();
    }

    @Override
    public boolean existsByEndpoint(String endpoint) {
        UUID workspaceId = WorkspaceContext.requireCurrentWorkspaceId();
        return repository.findByWorkspaceIdAndEndpoint(workspaceId, endpoint).isPresent();
    }

    @Override
    public void save(PushSubscriptionModel subscription) {
        UUID workspaceId = WorkspaceContext.requireCurrentWorkspaceId();
        PushSubscriptionEntity entity = new PushSubscriptionEntity(subscription.id(), subscription.endpoint(),
                subscription.p256dh(), subscription.auth(), subscription.createdAt());
        entity.setWorkspaceId(workspaceId);
        repository.save(entity);
    }

    @Override
    public void deleteById(String id) {
        UUID workspaceId = WorkspaceContext.requireCurrentWorkspaceId();
        repository.deleteByWorkspaceIdAndId(workspaceId, id);
    }

    @Override
    public void deleteByEndpoint(String endpoint) {
        UUID workspaceId = WorkspaceContext.requireCurrentWorkspaceId();
        repository.deleteByWorkspaceIdAndEndpoint(workspaceId, endpoint);
    }
}
