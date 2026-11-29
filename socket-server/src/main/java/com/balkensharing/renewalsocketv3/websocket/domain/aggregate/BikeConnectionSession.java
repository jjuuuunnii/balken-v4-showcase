package com.balkensharing.renewalsocketv3.websocket.domain.aggregate;

import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;

import java.util.HashSet;
import java.util.Set;

@Getter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class BikeConnectionSession {

    @EqualsAndHashCode.Include
    private final String bikeId;

    private final Set<Long> accountIds;

    @Builder
    private BikeConnectionSession(
            String bikeId,
            Set<Long> accountIds
    ) {
        this.bikeId = bikeId;
        this.accountIds = accountIds != null ? accountIds : new HashSet<>();
    }

    public static BikeConnectionSession create(
            String bikeId,
            Long accountId
    ) {
        Set<Long> initialAccounts = new HashSet<>();
        initialAccounts.add(accountId);

        return BikeConnectionSession.builder()
                .bikeId(bikeId)
                .accountIds(initialAccounts)
                .build();
    }

    public static BikeConnectionSession create(
            String bikeId,
            Set<Long> accountIds
    ) {
        return BikeConnectionSession.builder()
                .bikeId(bikeId)
                .accountIds(accountIds)
                .build();
    }

    public void connect(Long accountId) {
        accountIds.add(accountId);
    }

    public void disconnect(Long accountId) {
        accountIds.remove(accountId);
    }

    public boolean isEmpty() {
        return accountIds.isEmpty();
    }

    public boolean contains(Long accountId) {
        return accountIds.contains(accountId);
    }
}
