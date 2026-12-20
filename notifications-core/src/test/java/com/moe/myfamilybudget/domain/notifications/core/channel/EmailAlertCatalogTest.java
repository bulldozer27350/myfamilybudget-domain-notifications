package com.moe.myfamilybudget.domain.notifications.core.channel;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;

import com.moe.myfamilybudget.domain.notifications.model.NotificationRuleKeys;

/**
 * Verrou de la charte {@code back/doc/architecture/34-charte-contenu-mails-notifications.md} du
 * dépôt MyFamilyBudget (DA-17) : tant que ce test passe, aucune clé de règle connue ne peut
 * produire, par accident, un corps de mail contenant un chiffre (montant, seuil, solde...).
 *
 * <p>Si ce test échoue après l'ajout d'une nouvelle {@code NotificationRule}, c'est le signal que
 * la charte n'a pas encore été étendue à cette nouvelle alerte — pas une raison d'assouplir le
 * test.
 */
class EmailAlertCatalogTest {

    // Tenue à jour manuellement (et non par réflexion) : toute nouvelle clé dans
    // NotificationRuleKeys doit être ajoutée ici ET à EmailAlertCatalog dans le même patch.
    private static final List<String> KNOWN_RULE_KEYS = List.of(
            NotificationRuleKeys.DEBIT_THRESHOLD,
            NotificationRuleKeys.BALANCE_FLOOR,
            NotificationRuleKeys.OBJECTIF_REACHABLE,
            NotificationRuleKeys.PERIODIC_EXPENSE_DUE);

    @Test
    void everyKnownRuleKeyHasACatalogEntry() {
        for (String ruleKey : KNOWN_RULE_KEYS) {
            assertThat(EmailAlertCatalog.bodyFor(ruleKey))
                    .as("corps de mail pour la règle '%s'", ruleKey)
                    .isNotNull()
                    .isNotBlank();
        }
    }

    @Test
    void noCatalogBodyContainsADigit() {
        for (String ruleKey : KNOWN_RULE_KEYS) {
            String body = EmailAlertCatalog.bodyFor(ruleKey);
            assertThat(body)
                    .as("corps de mail pour la règle '%s' ne doit contenir aucun chiffre", ruleKey)
                    .doesNotMatch(".*\\d.*");
        }
    }

    @Test
    void subjectContainsNoDigitEither() {
        assertThat(EmailAlertCatalog.subject()).doesNotMatch(".*\\d.*");
    }

    @Test
    void unknownRuleKeyHasNoEntry() {
        assertThat(EmailAlertCatalog.bodyFor("une-cle-qui-n-existe-pas")).isNull();
    }
}
