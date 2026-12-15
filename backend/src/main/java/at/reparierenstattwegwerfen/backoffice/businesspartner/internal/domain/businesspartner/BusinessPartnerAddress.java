package at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.businesspartner;

import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerAddressCountry;
import at.reparierenstattwegwerfen.backoffice.businesspartner.internal.domain.address.BusinessPartnerAddressFromShippingLabel;
import at.reparierenstattwegwerfen.backoffice.sharedkernel.NamedId;
import lombok.Builder;
import lombok.Getter;

/**
 * @author Fabian Feichter
 * @since 15.12.2026
 */
@Getter
public class BusinessPartnerAddress implements NamedId {

	private final Integer id;
	private String street;
	private String houseNumber;
	private String zipCode;
	private String city;
	private BusinessPartnerAddressCountry country;

	@Builder(builderMethodName = "reconstitute")
	private BusinessPartnerAddress(Integer id, String street, String houseNumber, String zipCode, String city,
								   BusinessPartnerAddressCountry country) {
		this.id = id;
		this.street = street;
		this.houseNumber = houseNumber;
		this.zipCode = zipCode;
		this.city = city;
		this.country = country;
	}

	public static BusinessPartnerAddress create(String street, String houseNumber, String zipCode, String city,
												BusinessPartnerAddressCountry country) {
		return new BusinessPartnerAddress(null, street, houseNumber, zipCode, city, country);
	}

	public static BusinessPartnerAddress from(BusinessPartnerAddressFromShippingLabel label) {
		return create(label.getStreet(), label.getHouseNumber(), label.getZipCode(), label.getCity(), label.getCountry());
	}

	public void applyShippingLabel(BusinessPartnerAddressFromShippingLabel label) {
		this.street = label.getStreet();
		this.houseNumber = label.getHouseNumber();
		this.city = label.getCity();
		this.zipCode = label.getZipCode();
		this.country = label.getCountry();
	}

	@Override
	public String getName() {
		String countryValue = country != null ? DisplayValue.orDash(country.getName()) : "-";

		return String.format(
			"%s %s, %s %s, %s",
			DisplayValue.orDash(street), DisplayValue.orDash(houseNumber),
			DisplayValue.orDash(zipCode), DisplayValue.orDash(city),
			countryValue
		);
	}
}