package com.azevedo.safevault.auth;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class JwtService {

	private final JwtEncoder jwtEncoder;

	@Value("${safevault.jwt.expiration-seconds}")
	private long expirationSeconds;

	public String generateToken(
			SafeVaultUserPrincipal principal
	) {

		Instant now = Instant.now();

		JwtClaimsSet claims = JwtClaimsSet.builder()
				.issuer("safevault")
				.subject(principal.id().toString())
				.issuedAt(now)
				.expiresAt(now.plusSeconds(expirationSeconds))
				.claim("email", principal.email())
				.build();

		JwsHeader header = JwsHeader
				.with(MacAlgorithm.HS256)
				.build();

		return jwtEncoder
				.encode(
						JwtEncoderParameters.from(
								header,
								claims
						)
				)
				.getTokenValue();
	}

	public long getExpirationSeconds() {
		return expirationSeconds;
	}
}