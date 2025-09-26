package com.demo.demo.service;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.demo.demo.exception.NotFoundException;
import com.demo.demo.model.User;
import com.demo.demo.repository.UserRepository;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User createUser(User user) {
        if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
            throw new IllegalArgumentException("username é obrigatório");
        }

        if (userRepository.existsByUsername(user.getUsername())) {
            throw new IllegalArgumentException("Usuário com username: " + user.getUsername() + " já existe");
        }

        return userRepository.save(user);
    }

    public User getUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("usuário com id: " + userId + " não encontrado"));
    }

    public User getUserByUsername(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new NotFoundException("usuário com username: " + username + " não encontrado"));
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User updateUser(User user) {
        // Verifica se o usuário existe
        User existingUser = getUserById(user.getId());
        
        // Verifica se o novo username já existe (excluindo o próprio usuário)
        Optional<User> userWithSameUsername = userRepository.findByUsername(user.getUsername());
        if (userWithSameUsername.isPresent() && !userWithSameUsername.get().getId().equals(user.getId())) {
            throw new IllegalArgumentException("Usuário com username: " + user.getUsername() + " já existe");
        }

        // Atualiza o usuário
        existingUser.setUsername(user.getUsername());
        return userRepository.save(existingUser);
    }

    public void deleteUser(Long userId) {
        // Verifica se o usuário existe
        getUserById(userId);
        userRepository.deleteById(userId);
    }
}