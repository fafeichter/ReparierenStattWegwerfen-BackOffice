package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.rest;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.port.in.BusinessPartnerAddressUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/**
 * @author Fabian Feichter
 * @since 10.07.2026
 */
@RestController
@RequestMapping("/api/businesspartners/{businessPartnerId}")
@RequiredArgsConstructor
public class BusinessPartnerAddressExtractionController {

	private final BusinessPartnerAddressUseCase businessPartnerAddressUseCase;

	@PostMapping(value = "/address", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	public void extractAddressFromImage(@PathVariable Integer businessPartnerId,
										@RequestPart("shippingLabelImage") MultipartFile shippingLabelImage) {
		businessPartnerAddressUseCase.extractAddressFromImage(businessPartnerId, shippingLabelImage.getResource());
	}
}