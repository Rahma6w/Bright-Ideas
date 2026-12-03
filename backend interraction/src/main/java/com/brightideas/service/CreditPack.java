package com.brightideas.service;

import com.brightideas.exception.BadRequestException;
import java.util.Arrays;

/** Credit packs on sale. Prices are in cents of the configured currency. */
public enum CreditPack {
    STARTER("starter", 100, 499),
    PLUS("plus", 500, 1999),
    PRO("pro", 1500, 4999);

    private final String id;
    private final long credits;
    private final long priceCents;

    CreditPack(String id, long credits, long priceCents) {
        this.id = id;
        this.credits = credits;
        this.priceCents = priceCents;
    }

    public String id() {
        return id;
    }

    public long credits() {
        return credits;
    }

    public long priceCents() {
        return priceCents;
    }

    public static CreditPack fromId(String id) {
        return Arrays.stream(values())
                .filter(pack -> pack.id.equalsIgnoreCase(id))
                .findFirst()
                .orElseThrow(() -> new BadRequestException("Unknown credit pack: " + id));
    }
}
