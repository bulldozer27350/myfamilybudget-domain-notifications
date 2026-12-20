package com.moe.myfamilybudget.domain.notifications.core.channel;

import java.util.Map;

import com.moe.myfamilybudget.domain.notifications.model.NotificationRuleKeys;

/**
 * Catalogue fermé des libellés de mail par type d'alerte — charte
 * {@code back/doc/architecture/34-charte-contenu-mails-notifications.md} du dépôt MyFamilyBudget
 * (DA-17, {@code 23-registre-decisions-actives.md}).
 *
 * <p>Volontairement une correspondance {@code ruleKey -> texte FIXE}, sans aucun paramètre
 * interpolé : c'est la garantie structurelle qu'aucune donnée chiffrée (montant, seuil, solde) ni
 * nommée (compte, objectif, utilisateur) ne peut transiter par le canal mail, quel que soit le
 * contenu de {@code NotificationMessage#title()}/{@code #body()} — ces deux champs restent utilisés
 * tels quels par les canaux d'affichage (ex. {@code WebPushNotificationChannel}), où le détail
 * chiffré/nommé reste légitime.
 *
 * <p>Une clé de règle absente de ce catalogue (nouvelle règle pas encore revue au regard de la
 * charte) ne produit aucun texte : {@link EmailNotificationChannel} doit alors s'abstenir d'envoyer
 * plutôt que de se rabattre sur un contenu par défaut qui pourrait, à tort, être pris pour un texte
 * validé — voir {@code EmailAlertCatalogTest#everyRuleKeyHasExactlyOneCatalogEntry} pour le
 * verrou qui empêche d'oublier d'étendre ce catalogue en ajoutant une règle.
 */
public final class EmailAlertCatalog {

    private static final String SUBJECT = "MyFamilyBudget — nouvelle alerte";

    private static final String SIGNATURE = " Merci de votre confiance.";

    private static final Map<String, String> BODY_BY_RULE_KEY = Map.of(
            NotificationRuleKeys.DEBIT_THRESHOLD,
            "L'application MyFamilyBudget vous informe qu'un débit a dépassé le seuil configuré "
                    + "sur un de vos comptes." + SIGNATURE,
            NotificationRuleKeys.BALANCE_FLOOR,
            "L'application MyFamilyBudget vous informe qu'un de vos comptes est en dessous du "
                    + "seuil critique configuré." + SIGNATURE,
            NotificationRuleKeys.OBJECTIF_REACHABLE,
            "L'application MyFamilyBudget vous informe qu'un objectif configuré est désormais "
                    + "atteignable." + SIGNATURE,
            NotificationRuleKeys.PERIODIC_EXPENSE_DUE,
            "L'application MyFamilyBudget vous informe qu'une échéance périodique configurée "
                    + "approche." + SIGNATURE);

    private EmailAlertCatalog() {
    }

    /** Objet du mail, identique pour toute alerte (pas d'information sur le type dans l'objet). */
    public static String subject() {
        return SUBJECT;
    }

    /**
     * @return le corps fixe associé à cette clé de règle (voir {@code NotificationRuleKeys}), ou
     *         {@code null} si cette clé n'est pas (encore) revue au regard de la charte.
     */
    public static String bodyFor(String ruleKey) {
        return BODY_BY_RULE_KEY.get(ruleKey);
    }
}
