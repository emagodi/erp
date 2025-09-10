package zw.co.bamlo.erp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import zw.co.bamlo.erp.entities.RefreshToken;

import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {

    Optional<RefreshToken> findByToken(String token);

}
