package com.example.scf.handler;

import com.example.scf.config.SpringContextProvider;
import com.example.scf.dto.UserDto;
import com.example.scf.service.UserService;
import com.microsoft.azure.functions.*;
import com.microsoft.azure.functions.annotation.AuthorizationLevel;
import com.microsoft.azure.functions.annotation.BindingName;
import com.microsoft.azure.functions.annotation.FunctionName;
import com.microsoft.azure.functions.annotation.HttpTrigger;

import java.util.List;
import java.util.Optional;

/**
 * Azure Functions handler for all user CRUD operations
 * Modern approach using Spring Boot context directly (no deprecated FunctionInvoker)
 * Handles both single user and list operations
 */
public class UserHandler {

    @FunctionName("listUsers")
    public HttpResponseMessage listUsers(
            @HttpTrigger(
                    name = "req",
                    methods = {HttpMethod.GET},
                    authLevel = AuthorizationLevel.ANONYMOUS,
                    route = "users")
            HttpRequestMessage<Optional<String>> request,
            ExecutionContext context) {
        
        try {
            // Get Spring-managed service bean
            UserService userService = SpringContextProvider.getBean(UserService.class);
            
            List<UserDto> result = userService.list();
            return request.createResponseBuilder(HttpStatus.OK)
                    .body(result)
                    .header("Content-Type", "application/json")
                    .build();
        } catch (Exception e) {
            context.getLogger().severe("Error listing users: " + e.getMessage());
            return request.createResponseBuilder(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("{\"error\": \"" + e.getMessage() + "\"}")
                    .header("Content-Type", "application/json")
                    .build();
        }
    }

    @FunctionName("createUser")
    public HttpResponseMessage createUser(
            @HttpTrigger(
                    name = "req",
                    methods = {HttpMethod.POST},
                    authLevel = AuthorizationLevel.ANONYMOUS,
                    route = "users")
            HttpRequestMessage<Optional<UserDto>> request,
            ExecutionContext context) {
        
        try {
            UserDto userDto = request.getBody().orElse(null);
            if (userDto == null) {
                return request.createResponseBuilder(HttpStatus.BAD_REQUEST)
                        .body("{\"error\": \"Request body is required\"}")
                        .header("Content-Type", "application/json")
                        .build();
            }
            
            // Get Spring-managed service bean
            UserService userService = SpringContextProvider.getBean(UserService.class);
            
            UserDto result = userService.create(userDto);
            return request.createResponseBuilder(HttpStatus.CREATED)
                    .body(result)
                    .header("Content-Type", "application/json")
                    .build();
        } catch (Exception e) {
            context.getLogger().severe("Error creating user: " + e.getMessage());
            return request.createResponseBuilder(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("{\"error\": \"" + e.getMessage() + "\"}")
                    .header("Content-Type", "application/json")
                    .build();
        }
    }

    @FunctionName("getUserById")
    public HttpResponseMessage getUserById(
            @HttpTrigger(
                    name = "req",
                    methods = {HttpMethod.GET},
                    authLevel = AuthorizationLevel.ANONYMOUS,
                    route = "users/{id}")
            HttpRequestMessage<Optional<String>> request,
            @BindingName("id") String idParam,
            ExecutionContext context) {
        
        try {
            Long id = Long.parseLong(idParam);
            
            // Get Spring-managed service bean
            UserService userService = SpringContextProvider.getBean(UserService.class);
            
            UserDto result = userService.get(id);
            return request.createResponseBuilder(HttpStatus.OK)
                    .body(result)
                    .header("Content-Type", "application/json")
                    .build();
        } catch (NumberFormatException e) {
            return request.createResponseBuilder(HttpStatus.BAD_REQUEST)
                    .body("{\"error\": \"Invalid ID format\"}")
                    .header("Content-Type", "application/json")
                    .build();
        } catch (Exception e) {
            context.getLogger().severe("Error getting user: " + e.getMessage());
            if (e.getMessage() != null && e.getMessage().contains("not found")) {
                return request.createResponseBuilder(HttpStatus.NOT_FOUND)
                        .body("{\"error\": \"User not found\"}")
                        .header("Content-Type", "application/json")
                        .build();
            }
            return request.createResponseBuilder(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("{\"error\": \"" + e.getMessage() + "\"}")
                    .header("Content-Type", "application/json")
                    .build();
        }
    }

    @FunctionName("updateUser")
    public HttpResponseMessage updateUser(
            @HttpTrigger(
                    name = "req",
                    methods = {HttpMethod.PUT},
                    authLevel = AuthorizationLevel.ANONYMOUS,
                    route = "users/{id}")
            HttpRequestMessage<Optional<UserDto>> request,
            @BindingName("id") String idParam,
            ExecutionContext context) {
        
        try {
            Long id = Long.parseLong(idParam);
            UserDto userDto = request.getBody().orElse(null);
            if (userDto == null) {
                return request.createResponseBuilder(HttpStatus.BAD_REQUEST)
                        .body("{\"error\": \"Request body is required\"}")
                        .header("Content-Type", "application/json")
                        .build();
            }
            
            // Get Spring-managed service bean
            UserService userService = SpringContextProvider.getBean(UserService.class);
            
            UserDto result = userService.update(id, userDto);
            return request.createResponseBuilder(HttpStatus.OK)
                    .body(result)
                    .header("Content-Type", "application/json")
                    .build();
        } catch (NumberFormatException e) {
            return request.createResponseBuilder(HttpStatus.BAD_REQUEST)
                    .body("{\"error\": \"Invalid ID format\"}")
                    .header("Content-Type", "application/json")
                    .build();
        } catch (Exception e) {
            context.getLogger().severe("Error updating user: " + e.getMessage());
            if (e.getMessage() != null && e.getMessage().contains("not found")) {
                return request.createResponseBuilder(HttpStatus.NOT_FOUND)
                        .body("{\"error\": \"User not found\"}")
                        .header("Content-Type", "application/json")
                        .build();
            }
            return request.createResponseBuilder(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("{\"error\": \"" + e.getMessage() + "\"}")
                    .header("Content-Type", "application/json")
                    .build();
        }
    }

    @FunctionName("deleteUser")
    public HttpResponseMessage deleteUser(
            @HttpTrigger(
                    name = "req",
                    methods = {HttpMethod.DELETE},
                    authLevel = AuthorizationLevel.ANONYMOUS,
                    route = "users/{id}")
            HttpRequestMessage<Optional<String>> request,
            @BindingName("id") String idParam,
            ExecutionContext context) {
        
        try {
            Long id = Long.parseLong(idParam);
            
            // Get Spring-managed service bean
            UserService userService = SpringContextProvider.getBean(UserService.class);
            
            userService.delete(id);
            return request.createResponseBuilder(HttpStatus.NO_CONTENT)
                    .build();
        } catch (NumberFormatException e) {
            return request.createResponseBuilder(HttpStatus.BAD_REQUEST)
                    .body("{\"error\": \"Invalid ID format\"}")
                    .header("Content-Type", "application/json")
                    .build();
        } catch (Exception e) {
            context.getLogger().severe("Error deleting user: " + e.getMessage());
            if (e.getMessage() != null && e.getMessage().contains("not found")) {
                return request.createResponseBuilder(HttpStatus.NOT_FOUND)
                        .body("{\"error\": \"User not found\"}")
                        .header("Content-Type", "application/json")
                        .build();
            }
            return request.createResponseBuilder(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("{\"error\": \"" + e.getMessage() + "\"}")
                    .header("Content-Type", "application/json")
                    .build();
        }
    }
}
