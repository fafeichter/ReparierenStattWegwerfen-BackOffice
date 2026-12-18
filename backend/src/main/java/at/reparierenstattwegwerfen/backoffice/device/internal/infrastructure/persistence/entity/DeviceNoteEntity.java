package at.reparierenstattwegwerfen.backoffice.device.internal.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * @author Fabian Feichter
 * @since 25.05.2026
 */
@Entity
@Table(name = "device_note")
@Getter
@Setter
public class DeviceNoteEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "device_note_id")
	private Integer id;

	@Version
	@Column(name = "version")
	private Integer version;

	@Column(name = "device_id")
	private Integer deviceId;

	@Column(name = "text")
	private String text;

	@Column(name = "date")
	private LocalDateTime date;
}