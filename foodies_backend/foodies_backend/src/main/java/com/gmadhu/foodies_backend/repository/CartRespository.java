package com.gmadhu.foodies_backend.repository;

import com.gmadhu.foodies_backend.entity.CartEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;

@Repository
public interface CartRespository extends JpaRepository<CartEntity, String> {
    Optional<CartEntity> findByUserId(String userId);

    @Transactional
    void deleteByUserId(String userId);
}