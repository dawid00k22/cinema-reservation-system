package com.cinema.infrastructure;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationInfo;
import org.flywaydb.core.api.MigrationState;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration test verifying that all Flyway migrations (V1–V6) are present,
 * correctly versioned, and applied successfully.
 *
 * <p>Uses H2 in-memory database with PostgreSQL compatibility mode so no Docker
 * is required. PostgreSQL-specific DDL (schemas, partial indexes, JSONB) is
 * handled via a separate H2-compatible migration set in {@code db/migration/h2}.
 *
 * <p><b>Validates: Requirements 18.1</b>
 */
@SpringBootTest
@ActiveProfiles("test")
@DisplayName("Flyway migration integration test — all V1–V6 migrations apply cleanly")
class FlywayMigrationIntegrationTest {

    @Autowired
    private Flyway flyway;

    @Autowired
    private JdbcTemplate jdbc;

    // -------------------------------------------------------------------------
    // Migration completeness
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("All 6 Flyway migrations are present and applied successfully")
    void allMigrationsApplySuccessfully() {
        MigrationInfo[] infos = flyway.info().applied();

        assertThat(infos)
                .as("Expected 6 applied migration entries")
                .hasSize(6);

        List<String> failedMigrations = Arrays.stream(infos)
                .filter(m -> m.getState() != MigrationState.SUCCESS)
                .map(m -> "V" + m.getVersion() + " (" + m.getState() + ")")
                .collect(Collectors.toList());

        assertThat(failedMigrations)
                .as("All migrations should have state SUCCESS, but these failed: %s", failedMigrations)
                .isEmpty();
    }

    @Test
    @DisplayName("Migrations are applied in correct version order V1 through V6")
    void migrationsAppliedInCorrectOrder() {
        MigrationInfo[] infos = flyway.info().applied();

        List<String> versions = Arrays.stream(infos)
                .map(m -> m.getVersion().toString())
                .collect(Collectors.toList());

        assertThat(versions)
                .as("Migrations must be applied in order V1 through V6")
                .containsExactly("1", "2", "3", "4", "5", "6");
    }

    @Test
    @DisplayName("Migration descriptions match expected schema names")
    void migrationDescriptionsAreCorrect() {
        MigrationInfo[] infos = flyway.info().applied();

        assertThat(infos[0].getDescription()).contains("identity");
        assertThat(infos[1].getDescription()).contains("schedule");
        assertThat(infos[2].getDescription()).contains("booking");
        assertThat(infos[3].getDescription()).contains("payment");
        assertThat(infos[4].getDescription()).contains("notification");
        assertThat(infos[5].getDescription()).contains("discount");
    }

    // -------------------------------------------------------------------------
    // Schema structure verification (H2-compatible queries)
    // -------------------------------------------------------------------------

    @Test
    @DisplayName("V1: user_accounts table exists with all required columns")
    void identityUserAccountsTableExists() {
        assertTableExists("USER_ACCOUNTS");
        assertColumnExists("USER_ACCOUNTS", "ID");
        assertColumnExists("USER_ACCOUNTS", "EMAIL");
        assertColumnExists("USER_ACCOUNTS", "PASSWORD_HASH");
        assertColumnExists("USER_ACCOUNTS", "FIRST_NAME");
        assertColumnExists("USER_ACCOUNTS", "LAST_NAME");
        assertColumnExists("USER_ACCOUNTS", "ROLE");
        assertColumnExists("USER_ACCOUNTS", "CREATED_AT");
        assertColumnExists("USER_ACCOUNTS", "UPDATED_AT");
    }

    @Test
    @DisplayName("V2: movies table exists with all required columns")
    void scheduleMoviesTableExists() {
        assertTableExists("MOVIES");
        assertColumnExists("MOVIES", "ID");
        assertColumnExists("MOVIES", "TITLE");
        assertColumnExists("MOVIES", "DESCRIPTION");
        assertColumnExists("MOVIES", "DURATION_MIN");
        assertColumnExists("MOVIES", "GENRE");
        assertColumnExists("MOVIES", "AGE_CATEGORY");
        assertColumnExists("MOVIES", "ACTIVE");
    }

    @Test
    @DisplayName("V2: cinema_halls table exists")
    void scheduleCinemaHallsTableExists() {
        assertTableExists("CINEMA_HALLS");
        assertColumnExists("CINEMA_HALLS", "ID");
        assertColumnExists("CINEMA_HALLS", "NAME");
    }

    @Test
    @DisplayName("V2: seats table exists")
    void scheduleSeatsTableExists() {
        assertTableExists("SEATS");
        assertColumnExists("SEATS", "CINEMA_HALL_ID");
        assertColumnExists("SEATS", "ROW_LABEL");
        assertColumnExists("SEATS", "SEAT_NUMBER");
    }

    @Test
    @DisplayName("V2: screenings table exists with all required columns")
    void scheduleScreeningsTableExists() {
        assertTableExists("SCREENINGS");
        assertColumnExists("SCREENINGS", "MOVIE_ID");
        assertColumnExists("SCREENINGS", "CINEMA_HALL_ID");
        assertColumnExists("SCREENINGS", "START_TIME");
        assertColumnExists("SCREENINGS", "END_TIME");
        assertColumnExists("SCREENINGS", "BASE_PRICE");
        assertColumnExists("SCREENINGS", "STATUS");
    }

    @Test
    @DisplayName("V2: discount_rules table exists")
    void scheduleDiscountRulesTableExists() {
        assertTableExists("DISCOUNT_RULES");
        assertColumnExists("DISCOUNT_RULES", "TICKET_TYPE");
        assertColumnExists("DISCOUNT_RULES", "DISCOUNT_FRACTION");
    }

    @Test
    @DisplayName("V3: reservations table exists with all required columns")
    void bookingReservationsTableExists() {
        assertTableExists("RESERVATIONS");
        assertColumnExists("RESERVATIONS", "USER_ID");
        assertColumnExists("RESERVATIONS", "SCREENING_ID");
        assertColumnExists("RESERVATIONS", "STATUS");
        assertColumnExists("RESERVATIONS", "TOTAL_PRICE");
        assertColumnExists("RESERVATIONS", "EXPIRES_AT");
    }

    @Test
    @DisplayName("V3: reserved_seats table exists")
    void bookingReservedSeatsTableExists() {
        assertTableExists("RESERVED_SEATS");
        assertColumnExists("RESERVED_SEATS", "RESERVATION_ID");
        assertColumnExists("RESERVED_SEATS", "SEAT_ID");
        assertColumnExists("RESERVED_SEATS", "TICKET_TYPE");
        assertColumnExists("RESERVED_SEATS", "FINAL_PRICE");
    }

    @Test
    @DisplayName("V3: tickets table exists")
    void bookingTicketsTableExists() {
        assertTableExists("TICKETS");
        assertColumnExists("TICKETS", "RESERVATION_ID");
        assertColumnExists("TICKETS", "USER_ID");
        assertColumnExists("TICKETS", "SCREENING_ID");
        assertColumnExists("TICKETS", "QR_CODE_DATA");
    }

    @Test
    @DisplayName("V3: ticket_seats table exists")
    void bookingTicketSeatsTableExists() {
        assertTableExists("TICKET_SEATS");
        assertColumnExists("TICKET_SEATS", "TICKET_ID");
        assertColumnExists("TICKET_SEATS", "SEAT_ID");
        assertColumnExists("TICKET_SEATS", "ROW_LABEL");
        assertColumnExists("TICKET_SEATS", "SEAT_NUMBER");
        assertColumnExists("TICKET_SEATS", "TICKET_TYPE");
        assertColumnExists("TICKET_SEATS", "FINAL_PRICE");
    }

    @Test
    @DisplayName("V4: payments table exists with all required columns")
    void paymentPaymentsTableExists() {
        assertTableExists("PAYMENTS");
        assertColumnExists("PAYMENTS", "RESERVATION_ID");
        assertColumnExists("PAYMENTS", "USER_ID");
        assertColumnExists("PAYMENTS", "AMOUNT");
        assertColumnExists("PAYMENTS", "STATUS");
        assertColumnExists("PAYMENTS", "PROVIDER_TRANSACTION_ID");
        assertColumnExists("PAYMENTS", "PAYMENT_LINK");
    }

    @Test
    @DisplayName("V4: payment_transactions table exists")
    void paymentTransactionsTableExists() {
        assertTableExists("PAYMENT_TRANSACTIONS");
        assertColumnExists("PAYMENT_TRANSACTIONS", "PAYMENT_ID");
        assertColumnExists("PAYMENT_TRANSACTIONS", "TYPE");
        assertColumnExists("PAYMENT_TRANSACTIONS", "AMOUNT");
        assertColumnExists("PAYMENT_TRANSACTIONS", "PROVIDER_RESPONSE");
    }

    @Test
    @DisplayName("V5: notifications table exists with all required columns")
    void notificationNotificationsTableExists() {
        assertTableExists("NOTIFICATIONS");
        assertColumnExists("NOTIFICATIONS", "USER_ID");
        assertColumnExists("NOTIFICATIONS", "TYPE");
        assertColumnExists("NOTIFICATIONS", "SUBJECT");
        assertColumnExists("NOTIFICATIONS", "MESSAGE_BODY");
        assertColumnExists("NOTIFICATIONS", "STATUS");
        assertColumnExists("NOTIFICATIONS", "READ_AT");
    }

    @Test
    @DisplayName("V5: notification_templates table exists")
    void notificationTemplatesTableExists() {
        assertTableExists("NOTIFICATION_TEMPLATES");
        assertColumnExists("NOTIFICATION_TEMPLATES", "TYPE");
        assertColumnExists("NOTIFICATION_TEMPLATES", "SUBJECT_TPL");
        assertColumnExists("NOTIFICATION_TEMPLATES", "BODY_TPL");
    }

    @Test
    @DisplayName("V6: discount_rules seeded with all 4 ticket types")
    void discountRulesSeededCorrectly() {
        List<String> ticketTypes = jdbc.queryForList(
                "SELECT ticket_type FROM schedule.discount_rules ORDER BY ticket_type",
                String.class);

        assertThat(ticketTypes)
                .as("Expected 4 discount rules")
                .containsExactlyInAnyOrder("NORMAL", "STUDENT", "SENIOR", "CHILD");
    }

    @Test
    @DisplayName("V6: NORMAL discount fraction is 0.0")
    void normalDiscountFractionIsZero() {
        Double fraction = jdbc.queryForObject(
                "SELECT discount_fraction FROM schedule.discount_rules WHERE ticket_type = 'NORMAL'",
                Double.class);
        assertThat(fraction).isEqualTo(0.0);
    }

    @Test
    @DisplayName("V6: STUDENT discount fraction is 0.2")
    void studentDiscountFractionIsCorrect() {
        Double fraction = jdbc.queryForObject(
                "SELECT discount_fraction FROM schedule.discount_rules WHERE ticket_type = 'STUDENT'",
                Double.class);
        assertThat(fraction).isEqualTo(0.2);
    }

    @Test
    @DisplayName("V6: SENIOR discount fraction is 0.15")
    void seniorDiscountFractionIsCorrect() {
        Double fraction = jdbc.queryForObject(
                "SELECT discount_fraction FROM schedule.discount_rules WHERE ticket_type = 'SENIOR'",
                Double.class);
        assertThat(fraction).isEqualTo(0.15);
    }

    @Test
    @DisplayName("V6: CHILD discount fraction is 0.25")
    void childDiscountFractionIsCorrect() {
        Double fraction = jdbc.queryForObject(
                "SELECT discount_fraction FROM schedule.discount_rules WHERE ticket_type = 'CHILD'",
                Double.class);
        assertThat(fraction).isEqualTo(0.25);
    }

    // -------------------------------------------------------------------------
    // Helpers — H2 stores table/column names in uppercase in INFORMATION_SCHEMA
    // -------------------------------------------------------------------------

    private void assertTableExists(String tableName) {
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE UPPER(TABLE_NAME) = ?",
                Integer.class, tableName.toUpperCase());
        assertThat(count)
                .as("Table %s should exist", tableName)
                .isEqualTo(1);
    }

    private void assertColumnExists(String tableName, String columnName) {
        Integer count = jdbc.queryForObject(
                "SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS " +
                "WHERE UPPER(TABLE_NAME) = ? AND UPPER(COLUMN_NAME) = ?",
                Integer.class, tableName.toUpperCase(), columnName.toUpperCase());
        assertThat(count)
                .as("Column %s.%s should exist", tableName, columnName)
                .isEqualTo(1);
    }
}
