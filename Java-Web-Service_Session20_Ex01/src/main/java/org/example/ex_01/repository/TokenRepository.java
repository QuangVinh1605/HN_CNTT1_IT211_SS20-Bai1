package org.example.ex_01.repository;

import org.example.ex_01.entity.Token;
import org.example.ex_01.entity.TokenType;
import org.example.ex_01.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TokenRepository
        extends JpaRepository<Token, Long> {

    Optional<Token> findByTokenValue(String token);

    List<Token> findAllByEmployeeIdAndExpiredFalseAndRevokedFalse(Long id);
}

