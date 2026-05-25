package com.ducbao.orderservice.repository;

import com.ducbao.orderservice.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserRepository extends JpaRepository<User, String> {
    @Query("select u.id from User u where u.deleted = false")
    List<String> findAllActiveUserIds();

    List<User> findByDeletedFalse();
}
