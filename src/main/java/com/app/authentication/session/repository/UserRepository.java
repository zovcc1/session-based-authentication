package com.app.authentication.session.repository;

import com.app.authentication.session.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface UserRepository extends JpaRepository<User, UUID> {

    // استخدم الصيغة الصحيحة لـ JPA queries
//    @Query("SELECT u FROM User u WHERE u.username = :username")
    User findByUsername(String username);

    //    @Query("SELECT u FROM User u WHERE u.email = :email")
    User findByEmail(String email);

    // لا حاجة لهذا الاستعلام لأن JpaRepository يوفر findById تلقائياً
    // Optional<User> findById(UUID id); // محذوف لأنه موجود مسبقاً
}