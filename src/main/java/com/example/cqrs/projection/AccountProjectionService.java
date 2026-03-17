package com.example.cqrs.projection;

import com.example.cqrs.domain.aggregate.AccountAggregate;
import com.example.cqrs.projection.model.AccountView;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.Optional;

/**
 * READ side: manages read projections in Redis.
 *
 * After every command, the projection is updated to reflect the new aggregate state.
 * Queries never touch the event store — they read from Redis directly.
 *
 * This is the "eventual consistency" part of CQRS:
 * write happens in PostgreSQL (event store), read is served from Redis.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AccountProjectionService {

    private static final String KEY_PREFIX = "account:";
    private final RedisTemplate<String, AccountView> redisTemplate;

    public void project(AccountAggregate account) {
        AccountView view = new AccountView(
                account.getId(),
                account.getOwnerId(),
                account.getOwnerName(),
                account.getBalance(),
                account.getCurrency(),
                account.isClosed(),
                account.getVersion()
        );
        redisTemplate.opsForValue().set(key(account.getId()), view);
        log.debug("Projection updated for account {} (v{})", account.getId(), account.getVersion());
    }

    public Optional<AccountView> find(String accountId) {
        AccountView view = redisTemplate.opsForValue().get(key(accountId));
        return Optional.ofNullable(view);
    }

    public void delete(String accountId) {
        redisTemplate.delete(key(accountId));
    }

    private String key(String accountId) {
        return KEY_PREFIX + accountId;
    }
}
