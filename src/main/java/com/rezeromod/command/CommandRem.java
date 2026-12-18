package com.rezeromod.command;

import com.rezeromod.ModConfig;
import com.rezeromod.entity.EntityRem;
import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.text.TextComponentString;

import java.util.List;

public class CommandRem extends CommandBase {

    @Override
    public String getName() {
        return "rem";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "/rem <key|model|status|clear> [значение]";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public boolean checkPermission(MinecraftServer server, ICommandSender sender) {
        return true;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        if (args.length == 0) {
            sendHelp(sender);
            return;
        }

        String sub = args[0].toLowerCase();

        if ("key".equals(sub)) {
            if (args.length < 2) {
                sender.sendMessage(new TextComponentString("§cИспользование: /rem key sk-or-v1-..."));
                return;
            }
            ModConfig.setApiKey(args[1].trim());
            sender.sendMessage(new TextComponentString("§a[ReZeroMod] Ключ OpenRouter сохранён! Теперь просто пиши Рем в чат."));
            return;
        }

        if ("model".equals(sub)) {
            if (args.length < 2) {
                sender.sendMessage(new TextComponentString("§cИспользование: /rem model <id_модели>"));
                return;
            }
            ModConfig.setAiModel(args[1].trim());
            sender.sendMessage(new TextComponentString("§a[ReZeroMod] Модель изменена на: §f" + ModConfig.aiModel));
            return;
        }

        if ("status".equals(sub)) {
            boolean hasKey = ModConfig.apiKey != null && !ModConfig.apiKey.trim().isEmpty();
            sender.sendMessage(new TextComponentString(
                "§b[ReZeroMod] §7ИИ: " + (ModConfig.aiEnabled ? "§aвкл" : "§cвыкл")
                + " §7| Ключ: " + (hasKey ? "§aзадан" : "§cне задан")
                + " §7| Модель: §f" + ModConfig.aiModel
            ));
            return;
        }

        if ("clear".equals(sub)) {
            if (sender.getCommandSenderEntity() instanceof EntityPlayer) {
                EntityPlayer player = (EntityPlayer) sender.getCommandSenderEntity();
                List<EntityRem> list = player.world.getEntitiesWithinAABB(
                    EntityRem.class,
                    player.getEntityBoundingBox().grow(32.0D)
                );
                for (EntityRem rem : list) {
                    synchronized (rem.chatMemory) {
                        rem.chatMemory.clear();
                    }
                }
                sender.sendMessage(new TextComponentString("§a[ReZeroMod] Память диалога Рем очищена."));
            }
            return;
        }

        sendHelp(sender);
    }

    private void sendHelp(ICommandSender sender) {
        sender.sendMessage(new TextComponentString("§bКоманды Рем:"));
        sender.sendMessage(new TextComponentString("§7/rem key <ключ> §f— сохранить ключ OpenRouter"));
        sender.sendMessage(new TextComponentString("§7/rem model <модель> §f— сменить модель (например openrouter/free)"));
        sender.sendMessage(new TextComponentString("§7/rem status §f— проверить настройки"));
        sender.sendMessage(new TextComponentString("§7/rem clear §f— очистить память диалога"));
    }
}
