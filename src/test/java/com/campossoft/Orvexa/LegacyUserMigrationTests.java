package com.campossoft.orvexa;

import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationVersion;
import org.junit.jupiter.api.Test;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@Testcontainers
class LegacyUserMigrationTests {

    @Container
    static final PostgreSQLContainer POSTGRES =
            new PostgreSQLContainer("postgres:16-alpine");

    @Test
    void migratesLegacyUsersAndMembershipsWithoutLosingTheirLinks() throws Exception {
        Flyway.configure()
                .dataSource(POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword())
                .locations("classpath:db/migration")
                .target(MigrationVersion.fromVersion("3"))
                .load()
                .migrate();

        UUID organizationId;
        UUID userId = UUID.randomUUID();
        try (Connection connection = POSTGRES.createConnection("")) {
            try (Statement statement = connection.createStatement();
                    ResultSet result = statement.executeQuery(
                            "INSERT INTO organizations (name) VALUES ('Migration test') RETURNING id")) {
                result.next();
                organizationId = result.getObject("id", UUID.class);
            }

            try (PreparedStatement statement = connection.prepareStatement("""
                    INSERT INTO app_users (id, email, password_hash, full_name, active, created_at)
                    VALUES (?, ?, ?, ?, ?, ?)
                    """)) {
                statement.setObject(1, userId);
                statement.setString(2, "legacy@example.test");
                statement.setString(3, "legacy-hash");
                statement.setString(4, "Ada Lovelace");
                statement.setBoolean(5, true);
                statement.setTimestamp(6, Timestamp.from(Instant.parse("2020-01-02T03:04:05Z")));
                statement.executeUpdate();
            }

            try (PreparedStatement statement = connection.prepareStatement("""
                    INSERT INTO organization_memberships (organization_id, user_id, role)
                    VALUES (?, ?, 'OWNER')
                    """)) {
                statement.setObject(1, organizationId);
                statement.setObject(2, userId);
                statement.executeUpdate();
            }
        }

        Flyway.configure()
                .dataSource(POSTGRES.getJdbcUrl(), POSTGRES.getUsername(), POSTGRES.getPassword())
                .locations("classpath:db/migration")
                .load()
                .migrate();

        try (Connection connection = POSTGRES.createConnection("")) {
            try (PreparedStatement statement = connection.prepareStatement("""
                    SELECT first_name, last_name, enabled, full_name
                    FROM users WHERE id = ?
                    """)) {
                statement.setObject(1, userId);
                try (ResultSet result = statement.executeQuery()) {
                    assertTrue(result.next());
                    assertEquals("Ada", result.getString("first_name"));
                    assertEquals("Lovelace", result.getString("last_name"));
                    assertTrue(result.getBoolean("enabled"));
                    assertEquals("Ada Lovelace", result.getString("full_name"));
                }
            }

            try (PreparedStatement statement = connection.prepareStatement("""
                    INSERT INTO users (email, password_hash, first_name, last_name, enabled,
                                       created_at, updated_at)
                    VALUES (?, ?, ?, ?, TRUE, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP)
                    """)) {
                statement.setString(1, "new@example.test");
                statement.setString(2, "new-hash");
                statement.setString(3, "New");
                statement.setString(4, "User");
                assertEquals(1, statement.executeUpdate());
            }

            boolean membershipReferencesUsers = false;
            DatabaseMetaData metadata = connection.getMetaData();
            try (ResultSet keys = metadata.getImportedKeys(null, "public", "organization_memberships")) {
                while (keys.next()) {
                    if ("users".equalsIgnoreCase(keys.getString("PKTABLE_NAME"))) {
                        membershipReferencesUsers = true;
                    }
                }
            }
            assertTrue(membershipReferencesUsers);

            try (PreparedStatement statement = connection.prepareStatement("""
                    SELECT active FROM organization_memberships
                    WHERE organization_id = ? AND user_id = ?
                    """)) {
                statement.setObject(1, organizationId);
                statement.setObject(2, userId);
                try (ResultSet result = statement.executeQuery()) {
                    assertTrue(result.next());
                    assertTrue(result.getBoolean("active"));
                }
            }

            try (Statement statement = connection.createStatement();
                    ResultSet result = statement.executeQuery(
                            "SELECT full_name FROM users WHERE email = 'new@example.test'")) {
                assertTrue(result.next());
                assertNull(result.getString("full_name"));
            }
        }
    }
}
