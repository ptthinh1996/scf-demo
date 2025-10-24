package com.example.scf.function;

import com.example.scf.dto.UserDto;
import com.example.scf.service.UserService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

@Configuration
public class UserFunctions {
    private final UserService service;
    public UserFunctions(UserService service) {
        this.service = service;
    }
    @Bean
    public Function<UserDto, UserDto> createUser() {
        return service::create;
    }
    @Bean
    public Function<UserDto, UserDto> getUserById() {
        return req -> service.get(req.getId());
    }
    @Bean
    public Function<UserDto, UserDto> updateUser() {
        return req -> service.update(req.getId(), req);
    }
    @Bean
    public Consumer<UserDto> deleteUser() {
        return req -> service.delete(req.getId());
    }
    @Bean
    public Function<String, List<UserDto>> listUsers() {
        return s -> service.list();
    }
}
