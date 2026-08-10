package com.azevedo.safevault.user.dto;

import java.time.Instant;
import java.util.UUID;

public record CurrentUserResponse(
		UUID id,
		String name,
		String email,
		Instant createdAt
) {
}