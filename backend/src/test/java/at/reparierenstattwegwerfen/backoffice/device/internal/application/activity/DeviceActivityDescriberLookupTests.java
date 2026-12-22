package at.reparierenstattwegwerfen.backoffice.device.internal.application.activity;

import at.reparierenstattwegwerfen.backoffice.businesspartner.BusinessPartnerLookupApi;
import at.reparierenstattwegwerfen.backoffice.crossdomainevents.DeviceBuyerAssigned;
import at.reparierenstattwegwerfen.backoffice.crossdomainevents.DeviceBuyerRemoved;
import at.reparierenstattwegwerfen.backoffice.crossdomainevents.DeviceSellerAssigned;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryHealthChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatus;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatusChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.battery.DeviceBatteryStatusRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects.DeviceCorrectedDefectChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects.DeviceReportedDefectChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects.DeviceReportedDefectConfirmed;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.defects.DeviceReportedDefectNotConfirmed;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.grade.DeviceGrade;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.grade.DeviceGradeChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.grade.DeviceGradeRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.hardware.*;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.notes.*;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts.DeviceInstalledSparePart;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts.DeviceInstalledSparePartRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.spareparts.DeviceSparePartAdded;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatus;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusChanged;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.status.DeviceStatusRepository;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.tags.DeviceTag;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.tags.DeviceTagAdded;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.tags.DeviceTagRemoved;
import at.reparierenstattwegwerfen.backoffice.device.internal.domain.tags.DeviceTagRepository;
import at.reparierenstattwegwerfen.backoffice.model.ModelAppleSiliconApi;
import at.reparierenstattwegwerfen.backoffice.model.ModelColorApi;
import at.reparierenstattwegwerfen.backoffice.model.ModelStorageApi;
import at.reparierenstattwegwerfen.backoffice.model.ModelUnifiedMemoryApi;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Actor;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.BusinessPartnerId;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.Money;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedIdRef;
import at.reparierenstattwegwerfen.backoffice.sparepart.SparePartApi;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * @author Fabian Feichter
 * @since 22.12.2026
 */
class DeviceActivityDescriberLookupTests {

	private static final Actor ACTOR = Actor.of("tester");

	private final DeviceStatusRepository statusRepository = mock(DeviceStatusRepository.class);
	private final DeviceBatteryStatusRepository batteryStatusRepository = mock(DeviceBatteryStatusRepository.class);
	private final DeviceGradeRepository gradeRepository = mock(DeviceGradeRepository.class);
	private final DeviceTagRepository tagRepository = mock(DeviceTagRepository.class);
	private final DeviceNoteRepository noteRepository = mock(DeviceNoteRepository.class);
	private final DeviceInstalledSparePartRepository installedSparePartRepository =
		mock(DeviceInstalledSparePartRepository.class);
	private final ModelAppleSiliconApi appleSiliconApi = mock(ModelAppleSiliconApi.class);
	private final ModelUnifiedMemoryApi unifiedMemoryApi = mock(ModelUnifiedMemoryApi.class);
	private final ModelColorApi colorApi = mock(ModelColorApi.class);
	private final ModelStorageApi storageApi = mock(ModelStorageApi.class);
	private final SparePartApi sparePartApi = mock(SparePartApi.class);
	private final BusinessPartnerLookupApi businessPartnerLookupApi = mock(BusinessPartnerLookupApi.class);

	private final DeviceActivityDescriber describer = new DeviceActivityDescriber(statusRepository,
		batteryStatusRepository, gradeRepository, tagRepository, noteRepository, installedSparePartRepository,
		appleSiliconApi, unifiedMemoryApi, colorApi, storageApi, sparePartApi, businessPartnerLookupApi);

	@Test
	void describesAStatusChangeWithTheNameOfTheNewStatus() {
		DeviceStatus status = mock(DeviceStatus.class);
		when(status.getName()).thenReturn("In repair");
		when(statusRepository.getById(4)).thenReturn(status);

		String description = describer.describe(DeviceStatusChanged.builder()
			.actor(ACTOR).deviceId(1).oldStatusId(3).newStatusId(4).build());

		assertThat(description).isEqualTo("In repair");
	}

	@Test
	void describesABatteryStatusChangeWithTheNameOfTheNewStatus() {
		DeviceBatteryStatus status = mock(DeviceBatteryStatus.class);
		when(status.getName()).thenReturn("Replaced");
		when(batteryStatusRepository.getById(2)).thenReturn(status);

		String description = describer.describe(DeviceBatteryStatusChanged.builder()
			.actor(ACTOR).deviceId(1).newBatteryStatusId(2).build());

		assertThat(description).isEqualTo("Replaced");
	}

	@Test
	void describesAGradeChangeWithTheNameOfTheNewGrade() {
		DeviceGrade grade = mock(DeviceGrade.class);
		when(grade.getName()).thenReturn("A - Like new");
		when(gradeRepository.getById(1)).thenReturn(grade);

		String description = describer.describe(DeviceGradeChanged.builder()
			.actor(ACTOR).deviceId(1).newGradeId(1).build());

		assertThat(description).isEqualTo("A - Like new");
	}

	@Test
	void describesAGradeChangeWithoutGradeAsPlaceholder() {
		String description = describer.describe(DeviceGradeChanged.builder()
			.actor(ACTOR).deviceId(1).newGradeId(null).build());

		assertThat(description).isEqualTo("-");
		verifyNoInteractions(gradeRepository);
	}

	@Test
	void describesAddedAndRemovedTagsWithTheirNames() {
		DeviceTag added = mock(DeviceTag.class);
		when(added.getName()).thenReturn("Fragile");
		DeviceTag removed = mock(DeviceTag.class);
		when(removed.getName()).thenReturn("Urgent");
		when(tagRepository.getById(5)).thenReturn(added);
		when(tagRepository.getById(6)).thenReturn(removed);

		assertThat(describer.describe(DeviceTagAdded.builder().actor(ACTOR).deviceId(1).newDeviceTagId(5).build()))
			.isEqualTo("Fragile");
		assertThat(describer.describe(DeviceTagRemoved.builder().actor(ACTOR).deviceId(1).oldDeviceTagId(6).build()))
			.isEqualTo("Urgent");
	}

	@Test
	void describesHardwareChangesWithTheNamesFromTheModelApis() {
		when(appleSiliconApi.getAppleSilicon(1)).thenReturn(new NamedIdRef(1, "M3 Pro"));
		when(unifiedMemoryApi.getUnifiedMemory(2)).thenReturn(new NamedIdRef(2, "18 GB"));
		when(storageApi.getStorage(3)).thenReturn(new NamedIdRef(3, "512 GB"));
		when(colorApi.getColor(4)).thenReturn(new NamedIdRef(4, "Space Black"));

		assertThat(describer.describe(DeviceAppleSiliconChanged.builder()
			.actor(ACTOR).deviceId(1).modelAppleSiliconId(1).build())).isEqualTo("M3 Pro");
		assertThat(describer.describe(DeviceUnifiedMemoryChanged.builder()
			.actor(ACTOR).deviceId(1).modelUnifiedMemoryId(2).build())).isEqualTo("18 GB");
		assertThat(describer.describe(DeviceStorageChanged.builder()
			.actor(ACTOR).deviceId(1).modelStorageId(3).build())).isEqualTo("512 GB");
		assertThat(describer.describe(DeviceColorChanged.builder()
			.actor(ACTOR).deviceId(1).modelColorId(4).build())).isEqualTo("Space Black");
	}

	@Test
	void describesTheSerialNumber() {
		assertThat(describer.describe(DeviceSerialNumberChanged.builder()
			.actor(ACTOR).deviceId(1).serialNumber("C02ABCDE1234").build())).isEqualTo("C02ABCDE1234");
	}

	@Test
	void describesDefectChangesWithTheDefectText() {
		assertThat(describer.describe(DeviceReportedDefectChanged.builder()
			.actor(ACTOR).deviceId(1).reportedDefect("Cracked screen").build())).isEqualTo("Cracked screen");
		assertThat(describer.describe(DeviceCorrectedDefectChanged.builder()
			.actor(ACTOR).deviceId(1).correctedDefect("Display replaced").build())).isEqualTo("Display replaced");
		assertThat(describer.describe(DeviceReportedDefectConfirmed.builder()
			.actor(ACTOR).deviceId(1).reportedDefect("Cracked screen").build())).isEqualTo("Cracked screen");
		assertThat(describer.describe(DeviceReportedDefectNotConfirmed.builder()
			.actor(ACTOR).deviceId(1).reportedDefect("Cracked screen").correctedDefect("None").build()))
			.isEqualTo("Cracked screen");
	}

	@Test
	void describesBatteryHealthWithBothValues() {
		assertThat(describer.describe(DeviceBatteryHealthChanged.builder()
			.actor(ACTOR).deviceId(1).maximumCapacity(88).cycleCount(150).build()))
			.isEqualTo("88 % / 150 cycles");
	}

	@Test
	void describesNoteChanges() {
		DeviceNote note = mock(DeviceNote.class);
		when(note.getName()).thenReturn("Screws missing");
		when(noteRepository.getById(8)).thenReturn(note);

		assertThat(describer.describe(DeviceNoteAdded.builder().actor(ACTOR).deviceId(1).newNoteId(8).build()))
			.isEqualTo("Screws missing");
		assertThat(describer.describe(DeviceNoteEdited.builder()
			.actor(ACTOR).deviceId(1).noteId(8).noteNewText("New text").build())).isEqualTo("New text");
		assertThat(describer.describe(DeviceNoteDeleted.builder()
			.actor(ACTOR).deviceId(1).oldNoteId(8).oldNoteText("Old text").build())).isEqualTo("Old text");
	}

	@Test
	void describesAnAddedSparePartWithNameAndNetPrice() {
		DeviceInstalledSparePart installed = mock(DeviceInstalledSparePart.class);
		when(installed.getSparePartId()).thenReturn(12);
		when(installed.getPriceNet()).thenReturn(Money.of(new BigDecimal("1234.50")));
		when(installedSparePartRepository.getById(7)).thenReturn(installed);
		when(sparePartApi.getSparePartById(12)).thenReturn(new NamedIdRef(12, "Display"));

		String description = describer.describe(DeviceSparePartAdded.builder()
			.actor(ACTOR).deviceId(1).deviceSparePartId(7).build());

		assertThat(description).startsWith("Display: ").contains("1.234,50");
	}

	@Test
	void describesBusinessPartnerChangesWithTheNameOfThePartner() {
		when(businessPartnerLookupApi.getBusinessPartner(BusinessPartnerId.of(10)))
			.thenReturn(new NamedIdRef(10, "Max Mustermann"));
		when(businessPartnerLookupApi.getBusinessPartner(BusinessPartnerId.of(11)))
			.thenReturn(new NamedIdRef(11, "Muster GmbH"));
		when(businessPartnerLookupApi.getBusinessPartner(BusinessPartnerId.of(12)))
			.thenReturn(new NamedIdRef(12, "Erika Musterfrau"));

		assertThat(describer.describe(DeviceSellerAssigned.builder()
			.actor(ACTOR).deviceId(1).sellerBusinessPartnerId(10).build())).isEqualTo("Max Mustermann");
		assertThat(describer.describe(DeviceBuyerAssigned.builder()
			.actor(ACTOR).deviceId(1).buyerBusinessPartnerId(11).build())).isEqualTo("Muster GmbH");
		assertThat(describer.describe(DeviceBuyerRemoved.builder()
			.actor(ACTOR).deviceId(1).oldBuyerBusinessPartnerId(12).build())).isEqualTo("Erika Musterfrau");
	}
}