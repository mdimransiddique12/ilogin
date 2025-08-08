package com.ilogin.util;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class SessionManager {
    private final Set<UUID> loggedIn = Collections.synchronizedSet(new HashSet<>());

    public void login(UUID uuid) {
        loggedIn.add(uuid);
    }

    public void logout(UUID uuid) {
        loggedIn.remove(uuid);
    }

    public boolean isLoggedIn(UUID uuid) {
        return loggedIn.contains(uuid);
    }
}