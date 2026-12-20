package com.moe.myfamilybudget.domain.notifications.rules;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

/** Couvre uniquement l'ajout de {@code notificationEmailAddress} (DA-17) : le reste de validate() est inchangé. */
class NotificationSettingsParametersTest {

    @Test
    void defaultsHaveNoEmailAddress() {
        assertThat(NotificationSettingsParameters.defaults().notificationEmailAddress()).isNull();
    }

    @Test
    void validateAcceptsABlankOrNullEmailAddress() {
        assertThatCode(() -> withEmail(null).validate()).doesNotThrowAnyException();
        assertThatCode(() -> withEmail("").validate()).doesNotThrowAnyException();
        assertThatCode(() -> withEmail("   ").validate()).doesNotThrowAnyException();
    }

    @Test
    void validateAcceptsAWellFormedEmailAddress() {
        withEmail("destinataire@exemple.fr").validate();
    }

    @Test
    void validateRejectsAMalformedEmailAddress() {
        assertThatThrownBy(() -> withEmail("pas-une-adresse").validate())
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> withEmail("sans-arobase.fr").validate())
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> withEmail("a@b").validate())
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void backwardCompatibleConstructorsLeaveEmailAddressNull() {
        NotificationSettingsParameters viaTenArgConstructor = new NotificationSettingsParameters(
                false, BigDecimal.ZERO, false, BigDecimal.ZERO, false, false, "22:00", "07:00", false, 1);
        NotificationSettingsParameters viaEightArgConstructor = new NotificationSettingsParameters(
                false, BigDecimal.ZERO, false, BigDecimal.ZERO, false, false, "22:00", "07:00");

        assertThat(viaTenArgConstructor.notificationEmailAddress()).isNull();
        assertThat(viaEightArgConstructor.notificationEmailAddress()).isNull();
    }

    private static NotificationSettingsParameters withEmail(String email) {
        return new NotificationSettingsParameters(
                false, BigDecimal.ZERO, false, BigDecimal.ZERO, false, false, "22:00", "07:00", false, 1, email);
    }
}
