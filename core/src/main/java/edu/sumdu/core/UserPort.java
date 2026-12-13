package edu.sumdu.core;

import java.util.Optional;

public interface UserPort {
    Optional<User> byId(long id);
    Optional<User> byName(String username);
    void register(String username, String hash, String code);
    boolean confirm(String code);
}
