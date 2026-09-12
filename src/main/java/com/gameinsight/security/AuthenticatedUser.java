package com.gameinsight.security;

public record AuthenticatedUser(long id, String username, String role) {
}
