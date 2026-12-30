package dev.bloom.repositories;

import dev.bloom.entities.Username;
import jakarta.persistence.QueryHint;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;

import java.util.stream.Stream;

public interface UsernameRepository extends JpaRepository<Username, String> {
    @Query("select u.name from Username u")
    @QueryHints(
            // Optimize query by making sure that data jpa fetches at most 10000 usernames in a single network trip
            @QueryHint(name = "org.hibernate.fetchSize", value = "10000")
    )
    Stream<String> streamAllNames();
}
