package com.brightideas.repository;

import com.brightideas.entity.Badge;

/** Atomic updates, so concurrent requests cannot overwrite each other's changes. */
public interface UserRepositoryCustom {

    void addReputation(String userId, long delta);

    void addCredits(String userId, long amount);

    /** Removes credits only if the balance is sufficient. Returns false when it is not. */
    boolean tryDebitCredits(String userId, long amount);

    void addBadge(String userId, Badge badge);
}
