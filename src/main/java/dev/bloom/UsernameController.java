package dev.bloom;

import java.util.Locale;
import java.util.Map;

import dev.bloom.entities.Username;
import dev.bloom.repositories.UsernameRepository;
import org.jspecify.annotations.NonNull;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.http.HttpStatus;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/usernames")
public class UsernameController implements ApplicationRunner {
    private final BloomFilter filter = new BloomFilter(50_000_000, 0.001);
    private final UsernameRepository usernames;
    private volatile boolean ready;

    UsernameController(UsernameRepository usernames) {
        this.usernames = usernames;
    }

    @Override
    @Transactional(readOnly = true)
    public void run(@NonNull ApplicationArguments args) {
        try (var names = usernames.streamAllNames()) {
            names.forEach(filter::add);
        }
        ready = true;
    }

    @GetMapping("/{name}")
    Map<String, Object> check(@PathVariable String name) {
        String n = normalize(name);
        if (ready && !filter.mightContain(n)) {
            return Map.of("available", true, "source", "filter");
        }
        boolean taken = usernames.existsById(n);
        return Map.of("available", !taken, "source", "database");
    }

    @PostMapping("/{name}")
    @ResponseStatus(HttpStatus.CREATED)
    void claim(@PathVariable String name) {
        String n = normalize(name);
        try {
            usernames.saveAndFlush(new Username(n));
            filter.add(n);
        } catch (DataIntegrityViolationException ex) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "taken", ex);
        }
    }

    private static String normalize(String name) {
        String n = name.toLowerCase(Locale.ROOT);
        if (!n.matches("[a-z0-9_]{3,30}")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "use 3-30 of a-z, 0-9, _");
        }
        return n;
    }
}
