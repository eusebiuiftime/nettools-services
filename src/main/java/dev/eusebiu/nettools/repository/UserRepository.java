package dev.eusebiu.nettools.repository;

import dev.eusebiu.nettools.entity.User;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    boolean existsByEmail(String email);

    boolean existsByNicknameIgnoreCase(String nickname);

    Optional<User> findByEmailIgnoreCase(String email);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<User> findForUpdateByEmailIgnoreCase(String email);

    @Query(value = """
           select exists (
               select 1
               from "user" u
               where lower(u.nickname) = lower(:nickname)
                 and u.id <> :userId
               )
           """, nativeQuery = true)
    boolean existsNicknameForAnotherUser(
            @Param("nickname") String nickname,
            @Param("userId") Long userId
    );


    @Query(value = """
           select u.*
           from "user" u
           join refresh_token rf on rf.user_id_fk = u.id
           where rf.token_hash = :tokenHash
           for update of u
           """, nativeQuery = true)
    Optional<User> findForUpdateByTokenHash(
            @Param("tokenHash") String tokenHash
    );

}
