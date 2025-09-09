package com.example.walletapp.model;

import jakarta.persistence.MappedSuperclass;
import lombok.Getter;
import lombok.Setter;
import java.time.OffsetDateTime;

@MappedSuperclass
@Getter
@Setter
public abstract class SoftDeletableEntity extends AbstractEntity {
    private OffsetDateTime deletedAt;
}
