package org.me.pillarsOfFortune;

import io.papermc.paper.command.brigadier.BasicCommand;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import org.bukkit.*;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;
import org.joml.Random;


public class PillarsOfFortuneCommand implements BasicCommand{

    private final Random random = new Random();
    private BukkitTask gameTask;


    @Override
    public void execute(CommandSourceStack source, String[] args) {

        if (!(source.getSender() instanceof Player player)) {
            source.getSender().sendMessage("This command can only be used by players.");
            return;
        }

        if (args.length == 0) {
            player.sendMessage("/pof <start|stop|setup>");
            return;
        }

        String subcommand = args[0].toLowerCase();

        Server server = Bukkit.getServer();

        int radius = 3;
        World world = player.getWorld();

        Chunk centerChunk = player.getChunk();
        int chunkX = centerChunk.getX();
        int chunkZ = centerChunk.getZ();

        switch (subcommand) {
            case "setup":
                for (int dx = -radius; dx <= radius; dx++) {
                    for (int dz = -radius; dz <= radius; dz++) {
                        Chunk chunk = world.getChunkAt(chunkX + dx, chunkZ + dz);

                        for (int x = 0; x < 16; x++) {
                            for (int z = 0; z < 16; z++) {
                                for (int y = world.getMinHeight(); y < world.getMaxHeight(); y++) {
                                    chunk.getBlock(x, y, z).setType(Material.AIR, false);
                                }
                            }
                        }

                    }
                }


                int baseY = 60;
                for (int y = 0; y < 10; y++) {
                    // Chunk corners
                    centerChunk.getBlock(0, baseY + y, 0).setType(Material.BEDROCK);
                    centerChunk.getBlock(15, baseY + y, 0).setType(Material.BEDROCK);
                    centerChunk.getBlock(0, baseY + y, 15).setType(Material.BEDROCK);
                    centerChunk.getBlock(15, baseY + y, 15).setType(Material.BEDROCK);
                }
                player.sendMessage("Command Successfully Ran!");
                break;
            case "start":
                Player list[] = server.getOnlinePlayers().toArray(new Player[0]);
                int length = list.length;

                for(Player p : list) {
                    p.setHealth(20);
                    p.setFoodLevel(20);
                    p.setSaturation(20);
                    p.setExhaustion(20);
                    p.setGameMode(GameMode.SURVIVAL);
                    p.clearActivePotionEffects();
                    p.getInventory().clear();
                }

                double x0 = (centerChunk.getX() << 4) + 0.5;
                double x1 = (centerChunk.getX() << 4) + 15 + 0.5;
                double z0 = (centerChunk.getZ() << 4) + 0.5;
                double z1 = (centerChunk.getZ() << 4) + 15 + 0.5;

                Location pos00 = new Location(world, x0, 71, z0);
                Location pos10 = new Location(world, x1, 71, z0);
                Location pos11 = new Location(world, x1, 71, z1);
                Location pos01 = new Location(world, x0, 71, z1);

                if (length == 1) {
                    list[0].teleportAsync(pos00);
                } else if (length == 2) {
                    list[0].teleportAsync(pos00);
                    list[1].teleportAsync(pos10);
                } else if (length == 3) {
                    list[0].teleportAsync(pos00);
                    list[1].teleportAsync(pos10);
                    list[2].teleportAsync(pos11);
                } else if (length == 4) {
                    list[0].teleportAsync(pos00);
                    list[1].teleportAsync(pos10);
                    list[2].teleportAsync(pos11);
                    list[3].teleportAsync(pos01);
                } else {
                    player.sendMessage(ChatColor.RED + "There are TOO many players on your server!");
                }

                Material[] materials = Material.values();

                gameTask = Bukkit.getScheduler().runTaskTimer(JavaPlugin.getPlugin(PillarsOfFortune.class), () -> {
                    for(Player p : list) {
                        Material randomMaterial = materials[random.nextInt(materials.length)];
                        while (randomMaterial == Material.AIR){
                            randomMaterial = materials[random.nextInt(materials.length)];
                        }
                        ItemStack item = new ItemStack(randomMaterial, 1); // 1 of the random item
                        if(!(p.getInventory().getSize() < 36)){
                            p.getInventory().addItem(item);
                        }
                        new DeathListener(PillarsOfFortune.getPlugin(PillarsOfFortune.class));
                    }
                }, 0L, 100L);
                break;




            case "stop":
                gameTask.cancel();
                break;
            default:
                player.sendMessage("/pof <start|stop|setup>");
                break;
        }
    }
}
