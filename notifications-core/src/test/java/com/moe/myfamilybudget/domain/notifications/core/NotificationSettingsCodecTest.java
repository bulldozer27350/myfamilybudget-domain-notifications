package com.moe.myfamilybudget.domain.notifications.core;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.moe.myfamilybudget.domain.notifications.rules.NotificationSettingsParameters;

/** Couvre uniquement l'ajout de {@code notificationEmailAddress} (DA-17) au round-trip JSON existant. */
class NotificationSettingsCodecTest {

    private final ObjectMapper mapper = new ObjectMapper();

    @Test
    void roundTripsTheEmailAddress() {
        NotificationSettingsParameters original = new NotificationSettingsParameters(
                true, BigDecimal.valueOf(500), true, BigDecimal.valueOf(200), true,
                true, "22:00", "07:00", false, 1, "destinataire@exemple.fr");

        String json = NotificationSettingsCodec.toJson(original, mapper);
        NotificationSettingsParameters decoded = NotificationSettingsCodec.fromJson(json, mapper);

        assertThat(decoded.notificationEmailAddress()).isEqualTo("destinataire@exemple.fr");
    }

    @Test
    void roundTripsANullEmailAddressAsNull() {
        NotificationSettingsParameters original = new NotificationSettingsParameters(
                false, BigDecimal.ZERO, false, BigDecimal.ZERO, false,
                false, "22:00", "07:00", false, 1, null);

        String json = NotificationSettingsCodec.toJson(original, mapper);
        NotificationSettingsParameters decoded = NotificationSettingsCodec.fromJson(json, mapper);

        assertThat(decoded.notificationEmailAddress()).isNull();
    }

    @Test
    void readingAPayloadRecordedBeforeThisFieldExistedDefaultsToNull() {
        String legacyJson = "{\"debitThresholdEnabled\":false,\"debitThresholdAmount\":\"0\","
                + "\"balanceFloorEnabled\":false,\"balanceFloorAmount\":\"0\","
                + "\"objectifReachableEnabled\":false,\"quietHoursEnabled\":false,"
                + "\"quietHoursStart\":\"22:00\",\"quietHoursEnd\":\"07:00\"}";

        NotificationSettingsParameters decoded = NotificationSettingsCodec.fromJson(legacyJson, mapper);

        assertThat(decoded.notificationEmailAddress()).isNull();
    }
}
