package at.reparierenstattwegwerfen.backoffice;

import at.reparierenstattwegwerfen.backoffice.config.MockAiModels;
import at.reparierenstattwegwerfen.backoffice.config.MockedOauth2ResourceServerConfig;
import at.reparierenstattwegwerfen.backoffice.config.TestcontainersConfiguration;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * @author Fabian Feichter
 * @since 16.12.2026
 */
@Import({
	TestcontainersConfiguration.class,
	MockedOauth2ResourceServerConfig.class
})
@SpringBootTest
@MockAiModels
class AuditTriggerTests {

	private static final List<String> COLUMNS_NOT_AUDITED = List.of("version");

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Test
	void deviceAuditTableAndTriggersCoverAllDeviceColumns() {
		assertAuditCoversTable("device", "device_audit", "device_audit_id");
	}

	@Test
	void deviceNoteAuditTableAndTriggersCoverAllDeviceNoteColumns() {
		assertAuditCoversTable("device_note", "device_note_audit", "device_note_audit_id");
	}

	private void assertAuditCoversTable(String table, String auditTable, String auditIdColumn) {
		List<String> expectedColumns = columnsOf(table);
		expectedColumns.removeAll(COLUMNS_NOT_AUDITED);

		List<String> auditedColumns = columnsOf(auditTable);
		auditedColumns.removeAll(List.of(auditIdColumn, "audit_action", "audit_timestamp"));

		assertThat(auditedColumns)
			.as("columns of %s that are missing in or additional to %s", table, auditTable)
			.containsExactlyInAnyOrderElementsOf(expectedColumns);

		List<Map<String, Object>> triggers = jdbcTemplate.queryForList("""
			SELECT EVENT_MANIPULATION, ACTION_STATEMENT
			FROM information_schema.TRIGGERS
			WHERE TRIGGER_SCHEMA = DATABASE() AND EVENT_OBJECT_TABLE = ?
			""", table);

		assertThat(triggers)
			.as("audit triggers of %s", table)
			.extracting(trigger -> trigger.get("EVENT_MANIPULATION"))
			.containsExactlyInAnyOrder("INSERT", "UPDATE", "DELETE");

		for (Map<String, Object> trigger : triggers) {
			String statement = trigger.get("ACTION_STATEMENT").toString().replace("`", "").toLowerCase();
			for (String column : expectedColumns) {
				Pattern reference = Pattern.compile("\\b(new|old)\\." + Pattern.quote(column) + "\\b");
				assertThat(reference.matcher(statement).find())
					.as("%s trigger of %s writes column %s to the audit table", trigger.get("EVENT_MANIPULATION"), table, column)
					.isTrue();
			}
		}
	}

	private List<String> columnsOf(String table) {
		return new ArrayList<>(jdbcTemplate.queryForList("""
			SELECT COLUMN_NAME
			FROM information_schema.COLUMNS
			WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ?
			ORDER BY ORDINAL_POSITION
			""", String.class, table));
	}
}