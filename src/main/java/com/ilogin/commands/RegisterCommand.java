package com.ilogin.commands;

import com.velocitypowered.api.command.SimpleCommand;
import com.velocitypowered.api.proxy.Player;
import com.ilogin.storage.YamlStorage;
import org.mindrot.jbcrypt.BCrypt;

public class RegisterCommand implements SimpleCommand {
    private final YamlStorage storage;

    public RegisterCommand(YamlStorage storage) {
        this.storage = storage;
    }

    @Override
    public void execute(Invocation invocation) {
        if (!(invocation.source() instanceof Player)) {
            invocation.source().sendMessage(invocation.source().createMessage("Only players can register"));
            return;
        }
        Player player = (Player) invocation.source();
        String[] args = invocation.arguments();
        if (args.length < 2) {
            player.sendMessage(player.createMessage("Usage: /register <password> <confirm>"));
            return;
        }
        String pw = args[0];
        String confirm = args[1];
        if (!pw.equals(confirm)) {
            player.sendMessage(player.createMessage("Passwords do not match"));
            return;
        }
        if (storage.isRegistered(player.getUniqueId())) {
            player.sendMessage(player.createMessage("You are already registered"));
            return;
        }
        String hash = BCrypt.hashpw(pw, BCrypt.gensalt());
        storage.setPassword(player.getUniqueId(), hash);
        player.sendMessage(player.createMessage("Registration successful. Use /login <password> to login."));
    }
}