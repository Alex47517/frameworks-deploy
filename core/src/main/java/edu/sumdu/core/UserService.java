package edu.sumdu.core;

import org.springframework.stereotype.Service;
import java.util.NoSuchElementException;

@Service
public class UserService {
    private final UserPort users;
    public UserService(UserPort users) { this.users = users; }

    public User byName(String name) {
        return users.byName(name).orElseThrow(NoSuchElementException::new);
    }

    public User findById(long id) {
        return users.byId(id).orElseThrow(NoSuchElementException::new);
    }
}
