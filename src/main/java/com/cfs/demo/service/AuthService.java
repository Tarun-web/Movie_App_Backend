package com.cfs.demo.service;

import com.cfs.demo.Config.CustomUserPrincipal;
import com.cfs.demo.dto.RoleDto;
import com.cfs.demo.dto.UserDto;
import com.cfs.demo.exception.ResourceNotFoundException;
import com.cfs.demo.model.Role;
import com.cfs.demo.model.User;
import com.cfs.demo.repository.RoleRepository;
import com.cfs.demo.repository.UserRepository;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.file.AccessDeniedException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // create user
    public UserDto createUser(UserDto userDto) {
        // Map DTO to entity (without encoding here)
        User user = mapToEntity(userDto);
        // encode password if present
        if (userDto.getPassword() != null) {
            user.setPassword(passwordEncoder.encode(userDto.getPassword()));
        }
        // default active if not set
        if (user.getIsActive() == null) user.setIsActive(true);

        // If no roles supplied, assign ROLE_USER by default
        if (user.getRoles() == null || user.getRoles().isEmpty()) {
            Role userRole = roleRepository.findByName("USER").orElseGet(() -> {
                Role r = new Role();
                r.setName("USER");
                return roleRepository.save(r);
            });
            user.setRoles(new HashSet<>(Set.of(userRole)));
        } else {
            // Ensure we use persisted Role entities
            Set<Role> resolved = user.getRoles().stream().map(r ->
                    roleRepository.findByName(r.getName()).orElseGet(() -> roleRepository.save(r))
            ).collect(Collectors.toSet());
            user.setRoles(resolved);
        }

        User saved = userRepository.save(user);
        return mapToDto(saved);
    }

    // get user by id
    public UserDto getUserById(Long userId) throws AccessDeniedException {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        // Get logged-in user details
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        assert auth != null;
        // Cast to CustomUserPrincipal
        CustomUserPrincipal principal = (CustomUserPrincipal) auth.getPrincipal();


        // Check if logged-in user has admin role
        assert principal != null;
        boolean isAdmin = principal.getAuthorities()
                .stream()
                .anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals("ROLE_ADMIN"));

        // If not admin, ensure they can only access their own data
        if(!isAdmin && !principal.getId().equals(userId)) {
            throw new AccessDeniedException("You cannot access other users' data");
        }

        return mapToDto(user);
    }

    // get all users
    public List<UserDto> getAllUsers() {
        List<User> users = userRepository.findAll();
        return users.stream().map(this::mapToDto).toList();
    }

    // update user
    public UserDto updateUser(Long userId, UserDto userDto) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setName(userDto.getName());
        user.setEmail(userDto.getEmail());
        user.setPhoneNumber(userDto.getPhoneNumber());
        if (userDto.getPassword() != null) {
            // encode password before saving
            user.setPassword(passwordEncoder.encode(userDto.getPassword()));
        }
        if (userDto.getRoles() != null) {
            Set<Role> roles = userDto.getRoles().stream().map(this::mapToRoleEntityResolved).collect(Collectors.toSet());
            user.setRoles(roles);
        }
        User updatedUser = userRepository.save(user);
        return mapToDto(updatedUser);
    }

    // delete user
    public void deleteUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        userRepository.delete(user);
    }




    // <---------------------------------UTILITIES----------------------------------------------------------------->

    // Map User to UserDto
    private UserDto mapToDto(User user) {
        UserDto userDto = new UserDto();
        userDto.setId(user.getId());
        userDto.setName(user.getName());
        userDto.setEmail(user.getEmail());
        userDto.setPhoneNumber(user.getPhoneNumber());
        // Do not expose password in responses
        userDto.setPassword(null);
        userDto.setRoles(user.getRoles() == null ? null : user.getRoles()
                                                                .stream()
                                                                .map(this::mapToRoleDto)
                                                                .collect(Collectors.toSet()));
        return userDto;

    }

    // Map UserDto to User
    private User mapToEntity(UserDto userDto) {
        User user = new User();
        user.setId(userDto.getId());
        user.setName(userDto.getName());
        user.setEmail(userDto.getEmail());
        user.setPhoneNumber(userDto.getPhoneNumber());
        // do not set raw password here; handled explicitly in create/update methods
        user.setIsActive(true);
        // set roles if present
        if (userDto.getRoles() != null) {
            Set<Role> roles = userDto.getRoles().stream().map(this::mapToRoleEntity).collect(Collectors.toSet());
            user.setRoles(roles);
        }
        return user;
    }

    // Role mapping helpers
    private RoleDto mapToRoleDto(Role role) {
        if (role == null) return null;
        RoleDto dto = new RoleDto();
        dto.setId(role.getId());
        dto.setName(role.getName());
        return dto;
    }

    // Map RoleDto to Role entity
    private Role mapToRoleEntity(RoleDto dto) {
        if (dto == null) return null;
        Role role = new Role();
        role.setId(dto.getId());
        role.setName(dto.getName());
        return role;
    }

    // Resolve RoleDto to persisted Role entity (create if missing)
    private Role mapToRoleEntityResolved(RoleDto dto) {
        if (dto == null) return null;
        return roleRepository.findByName(dto.getName()).orElseGet(() -> roleRepository.save(mapToRoleEntity(dto)));
    }

    public @Nullable UserDto updateUserStatus(Long userId, boolean active) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
        user.setIsActive(active);
        User updatedUser = userRepository.save(user);
        return mapToDto(updatedUser);
    }
}
