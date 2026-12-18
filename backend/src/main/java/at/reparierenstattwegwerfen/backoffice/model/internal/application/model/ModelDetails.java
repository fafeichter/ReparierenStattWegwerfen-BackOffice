package at.reparierenstattwegwerfen.backoffice.model.internal.application.model;

import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedIdRef;
import lombok.Builder;
import lombok.Value;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Value
@Builder
public class ModelDetails {
	Integer id;
	String name;
	String series;
	String modelNumber;
	String technicalSpecsUrl;
	YearMonth releaseDate;
	Short displaySize;
	BigDecimal displaySizeExact;
	List<Color> colors;
	List<Feature> features;
	List<Silicon> siliconOptions;

	@Value
	@Builder
	public static class Color {
		Integer id;
		String name;
	}

	@Value
	@Builder
	public static class Feature {
		Integer id;
		String name;
		String category;
	}

	@Value
	@Builder
	public static class Silicon {
		Integer id;
		String name;
		NamedIdRef variant;
		Integer numberCpuEfficiencyCores;
		Integer numberCpuPerformanceCores;
		Integer numberCpuSuperCores;
		Integer numberGpuCores;
		List<Size> storageOptions;
		List<Size> memoryOptions;
	}

	@Value
	@Builder
	public static class Size {
		Integer id;
		Short size;
		String unit;
	}
}