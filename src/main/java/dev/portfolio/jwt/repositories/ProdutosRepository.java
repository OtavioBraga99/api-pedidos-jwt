package dev.portfolio.jwt.repositories;

import dev.portfolio.jwt.model.Produtos;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProdutosRepository extends JpaRepository<Produtos, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Produtos p where p.id = :id")
    Optional<Produtos> findbyIdComLock(@Param("id") Long id);
}
