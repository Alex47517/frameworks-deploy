package edu.sumdu.core;

public record User(long id, String username, String password, String role, boolean enabled) {}
