package com.azevedo.safevault.auth;

import com.azevedo.safevault.auth.dto.RegisterRequest;
import com.azevedo.safevault.auth.dto.RegisterResponse;
import com.azevedo.safevault.user.User;
import com.azevedo.safevault.user.UserRepository;
import com.azevedo.safevault.user.exception.EmailAlreadyExistsException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	@Transactional
	public RegisterResponse register(RegisterRequest request) {

		String normalizedEmail = request.email()
				.trim()
				.toLowerCase(Locale.ROOT);

		if (userRepository.existsByEmail(normalizedEmail)) {
			throw new EmailAlreadyExistsException(normalizedEmail);
		}

		User user = User.builder()
				.name(request.name().trim())
				.email(normalizedEmail)
				.password(passwordEncoder.encode(request.password()))
				.build();

		User savedUser = userRepository.save(user);

		return new RegisterResponse(
				savedUser.getId(),
				savedUser.getName(),
				savedUser.getEmail()
		);
	}
}