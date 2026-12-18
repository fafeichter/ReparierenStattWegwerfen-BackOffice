package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.interfaces.rest;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.application.address.BusinessPartnerAddressUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/**
 * @author Fabian Feichter
 * @since 10.07.2026
 */
@RestController
@RequestMapping("/api/business-partners/{businessPartnerId}")
@RequiredArgsConstructor
public class BusinessPartnerAddressExtractionController {

	private final BusinessPartnerAddressUseCase businessPartnerAddressUseCase;

	@PostMapping(value = "/address", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
	@ResponseStatus(HttpStatus.NO_CONTENT)
	public void extractAddressFromImage(@PathVariable Integer businessPartnerId,
										@RequestPart("shippingLabelImage") MultipartFile shippingLabelImage) throws IOException {
		businessPartnerAddressUseCase.extractAddressFromImage(businessPartnerId, shippingLabelImage.getBytes());
	}
}