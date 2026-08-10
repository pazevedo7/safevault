package com.azevedo.safevault.user;

import com.azevedo.safevault.user.dto.CurrentUserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;
import java.util.UUID;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

	private final UserService userService;

	@GetMapping("/me")
	public CurrentUserResponse me(
			@AuthenticationPrincipal Jwt jwt
	) {

		UUID userId = UUID.fromString(Objects.requireNonNull(jwt.getSubject()));

		return userService.getCurrentUser(userId);
	}
}