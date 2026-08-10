package com.azevedo.safevault.auth;

import com.azevedo.safevault.user.User;
import com.azevedo.safevault.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

	private final UserRepository userRepository;

	@Override
	public UserDetails loadUserByUsername(String email) {

		String normalizedEmail = email
				.trim()
				.toLowerCase(Locale.ROOT);

		User user = userRepository
				.findByEmail(normalizedEmail)
				.orElseThrow(() ->
						new UsernameNotFoundException("User not found")
				);

		return new SafeVaultUserPrincipal(
				user.getId(),
				user.getEmail(),
				user.getPassword()
		);
	}
}