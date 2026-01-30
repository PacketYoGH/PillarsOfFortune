package org.me.pillarsOfFortune;

import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.plugin.java.JavaPlugin;

public final class PillarsOfFortune extends JavaPlugin {

    @Override
    public void onEnable() {

        registerCommand("POF", new PillarsOfFortuneCommand());


    }

    public JavaPlugin getInstance(){
        return this;
    }
}
