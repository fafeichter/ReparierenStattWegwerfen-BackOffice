package at.reparierenstattwegwerfen.backoffice.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.core.io.Resource;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;

/**
 * @author Fabian Feichter
 * @since 25.05.2026
 */
@TestConfiguration
public class MockedOauth2ResourceServerConfig {

	@Value("classpath:jwt/public_key.txt")
	private Resource publicKeyPEM;

	@Bean
	public JwtDecoder jwtDecoder() throws IOException, NoSuchAlgorithmException, InvalidKeySpecException {
		byte[] encoded = Base64.getDecoder().decode(publicKeyPEM.getContentAsString(StandardCharsets.UTF_8));
		KeyFactory keyFactory = KeyFactory.getInstance("RSA");
		X509EncodedKeySpec keySpec = new X509EncodedKeySpec(encoded);
		RSAPublicKey publicKey = (RSAPublicKey) keyFactory.generatePublic(keySpec);

		return NimbusJwtDecoder.withPublicKey(publicKey).build();
	}
}