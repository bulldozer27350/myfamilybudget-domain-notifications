package com.moe.myfamilybudget.domain.notifications.core.channel;

import static org.assertj.core.api.Assertions.assertThatCode;

import org.junit.jupiter.api.Test;

import com.moe.myfamilybudget.domain.notifications.calculation.NotificationSettingsService;
import com.moe.myfamilybudget.domain.notifications.model.NotificationMessage;
import com.moe.myfamilybudget.domain.notifications.rules.NotificationSettingsParameters;

/**
 * Ne teste que la dégradation gracieuse (aucun appel réseau réel : {@code key()} n'est pas censé
 * joindre un serveur SMTP tant que l'un des trois garde-fous — hôte, adresse, catalogue — n'est pas
 * franchi). La construction du corps du mail est verrouillée séparément par
 * {@link EmailAlertCatalogTest}, sans dépendance à un canal.
 */
class EmailNotificationChannelTest {

    @Test
    void doesNothingWithoutSmtpHost() {
        EmailNotificationChannel channel = new EmailNotificationChannel(
                fixedSettingsService("destinataire@exemple.fr"), "", 587, "", "", "");
        NotificationMessage message = new NotificationMessage(
                "balance-floor", null, "Solde bas", "Compte courant : 12,34 € le 2026-12-01");

        assertThatCode(() -> channel.send(message)).doesNotThrowAnyException();
    }

    @Test
    void doesNothingWithoutRecipientAddress() {
        EmailNotificationChannel channel = new EmailNotificationChannel(
                fixedSettingsService(null), "smtp.example.org", 587, "", "", "notifications@example.org");
        NotificationMessage message = new NotificationMessage(
                "objectif-reachable", "goal-1", "Objectif atteignable", "Vacances : 2 400,00 €");

        assertThatCode(() -> channel.send(message)).doesNotThrowAnyException();
    }

    @Test
    void doesNothingForARuleKeyAbsentFromTheCatalog() {
        EmailNotificationChannel channel = new EmailNotificationChannel(
                fixedSettingsService("destinataire@exemple.fr"), "smtp.example.org", 587, "", "",
                "notifications@example.org");
        NotificationMessage message = new NotificationMessage(
                "une-regle-pas-encore-revue", null, "Titre", "Corps");

        // N'atteint jamais Transport.send (hôte factice, pas de serveur réel à ce port) : la clé est
        // absente du catalogue, donc le canal s'arrête avant toute tentative d'envoi.
        assertThatCode(() -> channel.send(message)).doesNotThrowAnyException();
    }

    @Test
    void keyIsStableForLogging() {
        EmailNotificationChannel channel = new EmailNotificationChannel(
                fixedSettingsService(null), "", 587, "", "", "");
        org.assertj.core.api.Assertions.assertThat(channel.key()).isEqualTo("email");
    }

    private static NotificationSettingsService fixedSettingsService(String email) {
        NotificationSettingsParameters current = new NotificationSettingsParameters(
                false, java.math.BigDecimal.ZERO, false, java.math.BigDecimal.ZERO, false,
                false, "22:00", "07:00", false, 1, email);
        return new NotificationSettingsService() {
            @Override
            public NotificationSettingsParameters current() {
                return current;
            }

            @Override
            public NotificationSettingsParameters defaults() {
                return NotificationSettingsParameters.defaults();
            }

            @Override
            public NotificationSettingsParameters save(NotificationSettingsParameters parameters) {
                throw new UnsupportedOperationException("non utilisé par ce test");
            }
        };
    }
}
