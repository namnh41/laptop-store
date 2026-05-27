package com.example.demo.module.user;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    Optional<User> findByGoogleId(String googleId);

    Optional<User> findByPhone(String phone);

    boolean existsByPhone(String phone);

    @org.springframework.data.jpa.repository.Query("SELECT u FROM User u WHERE " +
            "(:phone IS NULL OR u.phone LIKE CONCAT('%', :phone, '%')) AND " +
            "(:keyword IS NULL OR LOWER(u.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
            "OR u.phone LIKE CONCAT('%', :keyword, '%'))")
    org.springframework.data.domain.Page<User> searchUsers(
            @org.springframework.data.repository.query.Param("phone")   String phone,
            @org.springframework.data.repository.query.Param("keyword") String keyword,
            org.springframework.data.domain.Pageable pageable);

    boolean existsByEmail(String email);

    @Query("SELECT u FROM User u WHERE MONTH(u.dateOfBirth) = :month AND DAY(u.dateOfBirth) = :day")
    List<User> findByBirthday(@Param("month") int month, @Param("day") int day);

    @Query("SELECT u FROM User u WHERE u.role.name IN :names")
    List<User> findByRoleNames(@Param("names") java.util.List<Role.RoleName> names);

    @Query("SELECT u FROM User u WHERE u.role.name = com.example.demo.module.user.Role.RoleName.CUSTOMER AND " +
            "(:keyword IS NULL OR :keyword = '' OR " +
            " LOWER(u.fullName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            " u.phone LIKE CONCAT('%', :keyword, '%') OR " +
            " LOWER(u.email) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    org.springframework.data.domain.Page<User> findCustomers(
            @Param("keyword") String keyword,
            org.springframework.data.domain.Pageable pageable);
}