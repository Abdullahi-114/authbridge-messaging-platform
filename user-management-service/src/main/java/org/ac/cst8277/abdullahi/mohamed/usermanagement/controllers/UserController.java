package org.ac.cst8277.abdullahi.mohamed.usermanagement.controllers;

import org.ac.cst8277.abdullahi.mohamed.usermanagement.dao.UmsRepository;
import org.ac.cst8277.abdullahi.mohamed.usermanagement.dtos.Role;
import org.ac.cst8277.abdullahi.mohamed.usermanagement.dtos.User;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping
public class UserController {

    private final UmsRepository umsRepository;

    public UserController(UmsRepository umsRepository) {
        this.umsRepository = umsRepository;
    }

    @GetMapping("/users")
    public ResponseEntity<List<User>> getAllUsers() {
        return ResponseEntity.ok(umsRepository.findAllUsers());
    }

    @GetMapping("/roles")
    public ResponseEntity<List<Role>> getAllRoles() {
        return ResponseEntity.ok(umsRepository.findAllRoles());
    }

    @PostMapping("/users")
    public ResponseEntity<Map<String, String>> createUser(@RequestBody User user) {
        String id = umsRepository.createUser(user);
        return ResponseEntity.ok(Map.of(
                "message", "User created",
                "userId", id
        ));
    }
}
