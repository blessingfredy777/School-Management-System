package com.school.repository;

import com.school.model.Admin;
import org.springframework.data.repository.Repository;
import java.util.Optional;

public interface AdminRepository extends Repository<Admin, Long> {
    Optional<Admin> findByUsernameIgnoreCase(String username);
}
