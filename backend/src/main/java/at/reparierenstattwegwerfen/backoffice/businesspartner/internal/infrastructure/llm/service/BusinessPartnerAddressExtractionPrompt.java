package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.llm.service;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.infrastructure.llm.model.BusinessPartnerAddressLlmResponse;
import at.reparierenstattwegwerfen.backoffice.promptengine.AbstractPrompt;
import at.reparierenstattwegwerfen.backoffice.promptengine.LlmModel;
import at.reparierenstattwegwerfen.backoffice.promptengine.LlmPrompt;
import org.springframework.aot.hint.annotation.RegisterReflectionForBinding;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

/**
 * @author Fabian Feichter
 * @since 05.12.2026
 */
@Component
@LlmPrompt(
	promptLocation = "classpath:ai.prompts/businesspartner/address-extraction.txt",
	dataProvider = BusinessPartnerAddressExtractionPromptDataProvider.class,
	model = LlmModel.GEMINI
)
@RegisterReflectionForBinding(BusinessPartnerAddressLlmResponse.class)
public class BusinessPartnerAddressExtractionPrompt extends AbstractPrompt<Resource, BusinessPartnerAddressLlmResponse> {

	public BusinessPartnerAddressLlmResponse extractAddress(Resource shippingLabel) {
		return execute(shippingLabel);
	}
}