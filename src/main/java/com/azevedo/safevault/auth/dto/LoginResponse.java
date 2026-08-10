package com.azevedo.safevault.auth.dto;

public record LoginResponse(
		String accessToken,
		String tokenType,
		long expiresIn
) {
}