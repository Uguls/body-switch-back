package com.centreal.bodyswitch.common.service;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
public class TokenBlacklistService {

    private final Cache<String, Boolean> blacklistedTokens;

    public TokenBlacklistService(@Value("${jwt.refreshToken-expiration-time}") long refreshTokenExpirationTime) {
        this.blacklistedTokens = Caffeine.newBuilder()
                .expireAfterWrite(refreshTokenExpirationTime, TimeUnit.MILLISECONDS)
                .maximumSize(10000)
                .build();
    }

    public void blacklistToken(String tokenId) {
        if (tokenId != null && !tokenId.trim().isEmpty()) {
            blacklistedTokens.put(tokenId, Boolean.TRUE);
        }
    }

    public boolean isTokenBlacklisted(String tokenId) {
        if (tokenId == null || tokenId.trim().isEmpty()) {
            return false;
        }
        return blacklistedTokens.getIfPresent(tokenId) != null;
    }

    public void clearBlacklist() {
        blacklistedTokens.invalidateAll();
    }

    public long getBlacklistSize() {
        return blacklistedTokens.estimatedSize();
    }
}
