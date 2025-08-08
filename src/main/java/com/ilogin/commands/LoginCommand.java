package com.ilogin.commands;

import com.velocitypowered.api.command.SimpleCommand;
import com.velocitypowered.api.proxy.Player;
import com.ilogin.storage.YamlStorage;
import com.ilogin.util.SessionManager;
import org.mindrot.jbcrypt.BCrypt;

public class LoginCommand implements SimpleCommand {
    private final YamlStorage storage;
    private final SessionManager sessions;

    public LoginCommand(YamlStorage storage, SessionManager sessions) {
        this.storage = storage;
        this.sessions = sessions;
    }

    @Override
    public void execute(Invocation invocation) {
        if (!(invocation.source() instanceof Player)) {
            invocation.source().sendMessage(invocation.source().createMessage("Only players can login"));
            return;
        }
        Player player = (Player) invocation.source();
        String[] args = invocation.arguments();
        if (args.length < 1) {
            player.sendMessage(player.createMessage("Usage: /login <password>"));
            return;
        }
        String pw = args[0];
        String stored = storage.getPassword(player.getUniqueId());
        if (stored == null) {
            player.sendMessage(player.createMessage("You are not registered. Use /register."));
            return;
        }
        if (BCrypt.checkpw(pw, stored)) {
            sessions.login(player.getUniqueId());
            player.sendMessage(player.createMessage("Login successful."));
        } else {
            player.sendMessage(player.createMessage("Wrong password."));
        }
    }
}