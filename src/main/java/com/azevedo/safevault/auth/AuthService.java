package com.azevedo.safevault.auth;

import com.azevedo.safevault.auth.dto.LoginRequest;
import com.azevedo.safevault.auth.dto.LoginResponse;
import com.azevedo.safevault.auth.dto.RegisterRequest;
import com.azevedo.safevault.auth.dto.RegisterResponse;
import com.azevedo.safevault.auth.exception.InvalidCredentialsException;
import com.azevedo.safevault.user.User;
import com.azevedo.safevault.user.UserRepository;
import com.azevedo.safevault.user.exception.EmailAlreadyExistsException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AuthService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final AuthenticationManager authenticationManager;
	private final JwtService jwtService;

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

	public LoginResponse login(LoginRequest request) {

		String normalizedEmail = request.email()
				.trim()
				.toLowerCase(Locale.ROOT);

		try {

			Authentication authentication =
					authenticationManager.authenticate(
							UsernamePasswordAuthenticationToken
									.unauthenticated(
											normalizedEmail,
											request.password()
									)
					);

			SafeVaultUserPrincipal principal =
					(SafeVaultUserPrincipal)
							authentication.getPrincipal();

			String token = jwtService.generateToken(principal);

			return new LoginResponse(
					token,
					"Bearer",
					jwtService.getExpirationSeconds()
			);

		} catch (AuthenticationException exception) {

			throw new InvalidCredentialsException();
		}
	}
}