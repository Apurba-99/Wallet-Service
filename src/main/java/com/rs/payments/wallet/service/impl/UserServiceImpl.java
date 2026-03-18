package com.rs.payments.wallet.service.impl;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

import com.rs.payments.wallet.exception.ResourceDuplicateException;
import com.rs.payments.wallet.model.User;
import com.rs.payments.wallet.repository.UserRepository;
import com.rs.payments.wallet.service.UserService;

@Service
public class UserServiceImpl implements UserService {

	private final UserRepository userRepository;

	public UserServiceImpl(UserRepository userRepository) {
		this.userRepository = userRepository;
	}

	@Override
	public User createUser(User user) {
		try {
			return userRepository.save(user);
		} catch (DataIntegrityViolationException ex) {

			String message = "Duplicate value";

			if (ex.getRootCause() != null) {
				String cause = ex.getRootCause().getMessage().toLowerCase();

				if (cause.contains("username")) {
					message = "Username already exists";
				} else if (cause.contains("email")) {
					message = "Email already exists";
				}
			}

			throw new ResourceDuplicateException(message);
		}
	}
}