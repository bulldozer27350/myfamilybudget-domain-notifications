package com.moe.myfamilybudget.domain.notifications.rules;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

import com.moe.myfamilybudget.domain.notifications.model.NotificationRule;
import com.moe.myfamilybudget.domain.notifications.model.NotificationRuleKeys;

/**
 * Paramètres de notification modifiables depuis l'onglet "Notifications" des paramètres. Sans
 * enregistrement, {@link #defaults()} s'applique (toutes les sections désactivées).
 *
 * @param debitThresholdEnabled    section "débit au-delà d'un seuil" activée
 * @param debitThresholdAmount     seuil de débit (euros, valeur absolue)
 * @param balanceFloorEnabled      section "solde sous un seuil" activée
 * @param balanceFloorAmount       seuil plancher (euros)
 * @param objectifReachableEnabled section "objectif atteignable" activée
 * @param quietHoursEnabled        plage horaire silencieuse activée (aucun envoi automatique
 *                                 pendant cette plage ; un déclenchement manuel via le bouton
 *                                 "Vérifier" l'ignore toujours)
 * @param quietHoursStart          début de la plage silencieuse, format "HH:mm"
 * @param quietHoursEnd            fin de la plage silencieuse, format "HH:mm" ; peut être
 *                                 antérieure à {@code quietHoursStart} (plage chevauchant minuit,
 *                                 ex. 22:00 → 07:00)
 * @param periodicExpenseDueEnabled section "échéance périodique à venir" activée (PROV-09)
 * @param periodicExpenseDueMonthsAhead nombre de mois d'anticipation pour l'alerte d'échéance (1 ou 2, défaut 1)
 * @param notificationEmailAddress adresse mail de destination des alertes par mail (DA-17,
 *                                 back/doc/architecture/34-charte-contenu-mails-notifications.md du dépôt
 *                                 MyFamilyBudget) ; {@code null}/vide désactive le canal mail, quel que
 *                                 soit l'état des sections ci-dessus — voir {@code EmailNotificationChannel}
 *                                 (module {@code notifications-core})
 */
public record NotificationSettingsParameters(
        Boolean debitThresholdEnabled,
        BigDecimal debitThresholdAmount,
        Boolean balanceFloorEnabled,
        BigDecimal balanceFloorAmount,
        Boolean objectifReachableEnabled,
        Boolean quietHoursEnabled,
        String quietHoursStart,
        String quietHoursEnd,
        Boolean periodicExpenseDueEnabled,
        Integer periodicExpenseDueMonthsAhead,
        String notificationEmailAddress) {

    private static final BigDecimal MAX_AMOUNT = new BigDecimal("10000000");

    // Volontairement permissive (pas de RFC 5322 complète) : seul un format grossièrement valide
    // est exigé, la vérification réelle étant le premier mail reçu ou non par le destinataire.
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    public NotificationSettingsParameters(
            Boolean debitThresholdEnabled,
            BigDecimal debitThresholdAmount,
            Boolean balanceFloorEnabled,
            BigDecimal balanceFloorAmount,
            Boolean objectifReachableEnabled,
            Boolean quietHoursEnabled,
            String quietHoursStart,
            String quietHoursEnd,
            Boolean periodicExpenseDueEnabled,
            Integer periodicExpenseDueMonthsAhead) {
        this(debitThresholdEnabled, debitThresholdAmount, balanceFloorEnabled, balanceFloorAmount,
                objectifReachableEnabled, quietHoursEnabled, quietHoursStart, quietHoursEnd,
                periodicExpenseDueEnabled, periodicExpenseDueMonthsAhead, null);
    }

    public NotificationSettingsParameters(
            Boolean debitThresholdEnabled,
            BigDecimal debitThresholdAmount,
            Boolean balanceFloorEnabled,
            BigDecimal balanceFloorAmount,
            Boolean objectifReachableEnabled,
            Boolean quietHoursEnabled,
            String quietHoursStart,
            String quietHoursEnd) {
        this(debitThresholdEnabled, debitThresholdAmount, balanceFloorEnabled, balanceFloorAmount,
                objectifReachableEnabled, quietHoursEnabled, quietHoursStart, quietHoursEnd,
                false, 1, null);
    }

    public static NotificationSettingsParameters defaults() {
        return new NotificationSettingsParameters(
                false, BigDecimal.valueOf(500), false, BigDecimal.ZERO, false,
                false, "22:00", "07:00", false, 1, null);
    }

    /** Section active pour la clé de règle donnée (voir {@link NotificationRule#key()}). */
    public boolean isEnabled(String ruleKey) {
        return switch (ruleKey) {
            case NotificationRuleKeys.DEBIT_THRESHOLD -> Boolean.TRUE.equals(debitThresholdEnabled);
            case NotificationRuleKeys.BALANCE_FLOOR -> Boolean.TRUE.equals(balanceFloorEnabled);
            case NotificationRuleKeys.OBJECTIF_REACHABLE -> Boolean.TRUE.equals(objectifReachableEnabled);
            case NotificationRuleKeys.PERIODIC_EXPENSE_DUE -> Boolean.TRUE.equals(periodicExpenseDueEnabled);
            default -> false;
        };
    }

    /**
     * @return {@code true} si un déclenchement automatique doit être suspendu à l'instant présent
     *         (heure du serveur). Ne s'applique jamais à un déclenchement manuel (bouton
     *         "Vérifier"), qui l'ignore toujours — voir {@code NotificationDispatchService}.
     */
    public boolean isWithinQuietHours(LocalTime now) {
        if (!Boolean.TRUE.equals(quietHoursEnabled)) {
            return false;
        }
        LocalTime start = parseTime(quietHoursStart);
        LocalTime end = parseTime(quietHoursEnd);
        if (start == null || end == null || start.equals(end)) {
            return false;
        }
        if (start.isBefore(end)) {
            return !now.isBefore(start) && now.isBefore(end);
        }
        // Plage chevauchant minuit (ex. 22:00 -> 07:00).
        return !now.isBefore(start) || now.isBefore(end);
    }

    private static LocalTime parseTime(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        try {
            return LocalTime.parse(raw);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    /**
     * @throws IllegalArgumentException si un seuil est négatif ou invraisemblable, si une heure de
     *                                   plage silencieuse est fournie dans un format invalide, ou si
     *                                   l'adresse mail est renseignée mais grossièrement invalide
     *                                   (traduit en 400)
     */
    public void validate() {
        requireInRange(debitThresholdAmount, "debitThresholdAmount");
        requireInRange(balanceFloorAmount, "balanceFloorAmount");
        requireValidTime(quietHoursStart, "quietHoursStart");
        requireValidTime(quietHoursEnd, "quietHoursEnd");
        requireValidEmail(notificationEmailAddress);
    }

    private static void requireInRange(BigDecimal value, String field) {
        BigDecimal v = value != null ? value : BigDecimal.ZERO;
        if (v.signum() < 0 || v.compareTo(MAX_AMOUNT) > 0) {
            throw new IllegalArgumentException(
                    "Le champ " + field + " doit être compris entre 0 et 10 000 000 €.");
        }
    }

    private static void requireValidTime(String value, String field) {
        if (value == null || value.isBlank()) {
            return;
        }
        if (parseTime(value) == null) {
            throw new IllegalArgumentException(
                    "Le champ " + field + " doit être au format HH:mm (ex. 22:00).");
        }
    }

    private static void requireValidEmail(String value) {
        if (value == null || value.isBlank()) {
            return;
        }
        if (!EMAIL_PATTERN.matcher(value.trim()).matches()) {
            throw new IllegalArgumentException(
                    "Le champ notificationEmailAddress doit être une adresse mail valide.");
        }
    }
}
