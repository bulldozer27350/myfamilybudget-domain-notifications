package com.moe.myfamilybudget.domain.notifications.core.persistence;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.moe.myfamilybudget.infra.jpa.workspace.MissingWorkspaceContextException;
import com.moe.myfamilybudget.infra.jpa.workspace.WorkspaceContext;
import java.lang.reflect.Proxy;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class JpaNotificationSentLogStoreWorkspaceIsolationTest {

    @Test
    void scopesSentLogReadsAndWritesBetweenWorkspaces() {
        Map<String, NotificationSentLogEntity> storeMap = new HashMap<>();
        NotificationSentLogRepository repo = (NotificationSentLogRepository) Proxy.newProxyInstance(
                NotificationSentLogRepository.class.getClassLoader(),
                new Class<?>[]{NotificationSentLogRepository.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "findByWorkspaceIdAndDedupKey" ->
                            Optional.ofNullable(storeMap.get(args[0] + "|" + args[1]));
                    case "save" -> {
                        NotificationSentLogEntity e = (NotificationSentLogEntity) args[0];
                        storeMap.put(e.getWorkspaceId() + "|" + e.getDedupKey(), e);
                        yield e;
                    }
                    default -> throw new UnsupportedOperationException(method.getName());
                });
        JpaNotificationSentLogStore store = new JpaNotificationSentLogStore(repo);
        UUID wsA = UUID.randomUUID();
        UUID wsB = UUID.randomUUID();
        Instant now = Instant.parse("2026-12-30T09:00:00Z");

        WorkspaceContext.runInWorkspace(wsA, () -> store.markSent("alert-1", now));

        WorkspaceContext.runInWorkspace(wsB, () ->
                assertThat(store.findLastSentAt("alert-1")).isEmpty());

        WorkspaceContext.runInWorkspace(wsA, () ->
                assertThat(store.findLastSentAt("alert-1")).contains(now));
    }

    @Test
    void failsFastWithoutWorkspaceContext() {
        NotificationSentLogRepository repo = (NotificationSentLogRepository) Proxy.newProxyInstance(
                NotificationSentLogRepository.class.getClassLoader(),
                new Class<?>[]{NotificationSentLogRepository.class},
                (proxy, method, args) -> {
                    throw new AssertionError("Ne doit pas interroger la base sans WorkspaceContext");
                });
        JpaNotificationSentLogStore store = new JpaNotificationSentLogStore(repo);

        assertThatThrownBy(() -> store.findLastSentAt("alert-1"))
                .isInstanceOf(MissingWorkspaceContextException.class);
    }
}
