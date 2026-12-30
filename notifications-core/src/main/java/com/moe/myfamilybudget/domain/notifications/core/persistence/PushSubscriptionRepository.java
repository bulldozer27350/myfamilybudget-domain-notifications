package com.moe.myfamilybudget.domain.notifications.core.persistence;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PushSubscriptionRepository extends JpaRepository<PushSubscriptionEntity, String> {

    Optional<PushSubscriptionEntity> findByEndpoint(String endpoint);

    void deleteByEndpoint(String endpoint);

    List<PushSubscriptionEntity> findAllByWorkspaceId(UUID workspaceId);

    Optional<PushSubscriptionEntity> findByWorkspaceIdAndEndpoint(UUID workspaceId, String endpoint);

    void deleteByWorkspaceIdAndId(UUID workspaceId, String id);

    void deleteByWorkspaceIdAndEndpoint(UUID workspaceId, String endpoint);
}
