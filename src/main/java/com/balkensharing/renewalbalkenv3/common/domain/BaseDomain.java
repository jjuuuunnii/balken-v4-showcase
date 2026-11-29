package com.balkensharing.renewalbalkenv3.common.domain;

import lombok.Getter;

import java.time.LocalDateTime;

@Getter
public abstract class BaseDomain {
    protected final LocalDateTime createdAt;
    protected final LocalDateTime updatedAt;
    protected final LocalDateTime deletedAt;

    public BaseDomain(
            LocalDateTime createdAt,
            LocalDateTime updatedAt,
            LocalDateTime deletedAt
    ) {
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.deletedAt = deletedAt;
    }

    public boolean isDeleted() {
        return deletedAt != null;
    }
}
