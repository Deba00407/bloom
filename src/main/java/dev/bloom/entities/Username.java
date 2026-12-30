package dev.bloom.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;

@Getter
@Entity
@Table(name = "usernames")
public class Username {
    @Id
    @Column(name = "name", nullable = false, length = 30)
    private String name;

    protected Username() {
    }

    public Username(String name) {
        this.name = name;
    }

}
