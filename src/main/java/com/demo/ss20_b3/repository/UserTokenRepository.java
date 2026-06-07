package com.demo.ss20_b3.repository;

import com.demo.ss20_b3.entity.UserToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserTokenRepository extends JpaRepository<UserToken, Long> {
    Optional<UserToken> findByRefreshToken(String refreshToken);

    List<UserToken> findAllByUserIdAndRevokedFalseAndExpiredFalse(Long userId);
}
