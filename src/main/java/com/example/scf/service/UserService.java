package com.example.scf.service;

import com.example.scf.domain.User;
import com.example.scf.dto.UserDto;
import com.example.scf.exception.NotFoundException;
import com.example.scf.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {
    private final UserRepository repo;
    public UserService(UserRepository repo) {
        this.repo = repo;
    }
    private UserDto toDto(User u) {
        UserDto dto = new UserDto();
        dto.setId(u.getId());
        dto.setUsername(u.getUsername());
        dto.setEmail(u.getEmail());
        dto.setPassword(u.getPassword());
        return dto;
    }
    private User toEntity(UserDto dto) {
        User u = new User();
        u.setId(dto.getId());
        u.setUsername(dto.getUsername());
        u.setEmail(dto.getEmail());
        u.setPassword(dto.getPassword());
        return u;
    }
    public UserDto create(UserDto dto) {
        User saved = repo.save(toEntity(dto));
        return toDto(saved);
    }
    public List<UserDto> list() {
        return repo.findAll().stream().map(this::toDto).collect(Collectors.toList());
    }
    public UserDto get(Long id) {
        User u = repo.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found: " + id));
        return toDto(u);
    }
    public UserDto update(Long id, UserDto dto) {
        User u = repo.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found: " + id));
        u.setUsername(dto.getUsername());
        u.setEmail(dto.getEmail());
        u.setPassword(dto.getPassword());
        return toDto(repo.save(u));
    }
    public void delete(Long id) {
        if (!repo.existsById(id))
            throw new NotFoundException("User not found: " + id);
        repo.deleteById(id);
    }
}
