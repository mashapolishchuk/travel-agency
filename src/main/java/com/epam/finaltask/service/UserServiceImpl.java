package com.epam.finaltask.service;

import java.util.Optional;
import java.util.UUID;

import com.epam.finaltask.dto.UserDTO;
import com.epam.finaltask.mapper.UserMapper;
import com.epam.finaltask.mapper.VoucherMapper;
import com.epam.finaltask.model.User;
import com.epam.finaltask.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {
	private UserRepository userRepository;
	private UserMapper userMapper;

	@Transactional
	public UserDTO register(UserDTO userDTO) {
		return null;
	}

	@Transactional
	public UserDTO updateUser(String username, UserDTO userDTO) {
		return null;
	}

	@Transactional
	public UserDTO getUserByUsername(String username) {
		Optional<User> user = userRepository.findUserByUsername(username);
		if (user.isPresent()){
			return userMapper.toUserDTO(user.get());
		}
		throw new RuntimeException("Didnt find such user in DB");
	}


	@Transactional
	public UserDTO changeAccountStatus(UserDTO userDTO) {
		User user = userRepository.findById(UUID.fromString(userDTO.getId()))
				.orElseThrow(() -> new RuntimeException("Didnt find user in BD"));
		user.setActive(userMapper.toUser(userDTO).isActive());
		userRepository.save(user);
        return userMapper.toUserDTO(user);
	}

	@Transactional
	public UserDTO getUserById(UUID id) {
		User user = userRepository.findById(id)
				.orElseThrow(() -> new RuntimeException("Didnt find user in BD"));
		return userMapper.toUserDTO(user);
	}


}
