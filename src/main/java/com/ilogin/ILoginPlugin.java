package com.ilogin;

import com.google.inject.Inject;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.PostLoginEvent;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.plugin.Plugin;
import com.velocitypowered.api.proxy.Player;

import com.ilogin.commands.LoginCommand;
import com.ilogin.commands.RegisterCommand;
import com.ilogin.storage.YamlStorage;
import com.ilogin.util.SessionManager;

import java.nio.file.Path;
import java.nio.file.Files;
import java.io.IOException;

@Plugin(id = "ilogin", name = "iLogin", version = "1.0.0", description = "Simple login plugin")
public class ILoginPlugin {

    private final ProxyServer server;
    private final Path dataFolder;
    private final YamlStorage storage;
    private final SessionManager sessions;

    @Inject
    public ILoginPlugin(final ProxyServer server) {
        this.server = server;
        this.dataFolder = server.getSystemDirectory().resolve("plugins/ilogin");
        try {
            Files.createDirectories(dataFolder);
        } catch (IOException e) {
            server.getLogger().error("Could not create plugin data folder", e);
        }
        this.storage = new YamlStorage(dataFolder.resolve("players.yml"));
        this.sessions = new SessionManager();

        server.getCommandManager().register("login", new LoginCommand(storage, sessions));
        server.getCommandManager().register("register", new RegisterCommand(storage));

        server.getEventManager().register(this, this);
    }

    @Subscribe
    public void onPostLogin(PostLoginEvent event) {
        Player player = event.getPlayer();
        if (!storage.isRegistered(player.getUniqueId())) {
            player.sendMessage(server.getConsoleCommandSource().createMessage("§cYou must register: /register <password> <confirm>"));
        } else if (!sessions.isLoggedIn(player.getUniqueId())) {
            player.sendMessage(server.getConsoleCommandSource().createMessage("§ePlease login: /login <password>"));
        }
    }
}