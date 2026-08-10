package com.azevedo.safevault.user;

import com.azevedo.safevault.user.dto.CurrentUserResponse;
import com.azevedo.safevault.user.exception.UserNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserService {

	private final UserRepository userRepository;

	@Transactional(readOnly = true)
	public CurrentUserResponse getCurrentUser(UUID userId) {

		User user = userRepository.findById(userId)
				.orElseThrow(UserNotFoundException::new);

		return new CurrentUserResponse(
				user.getId(),
				user.getName(),
				user.getEmail(),
				user.getCreatedAt()
		);
	}
}