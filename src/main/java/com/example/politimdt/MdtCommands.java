package com.example.politimdt;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.commands.CommandSourceStack;

import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

public final class MdtCommands {
    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm").withZone(ZoneOffset.UTC);

    private MdtCommands() {
    }

    public static void init() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(Commands.literal("mdt")
                        .then(Commands.literal("help").executes(MdtCommands::help))
                        .then(Commands.literal("register")
                                .requires(source -> source.permissions() != net.minecraft.server.permissions.PermissionSet.NO_PERMISSIONS)
                                .then(Commands.argument("player", StringArgumentType.word())
                                        .then(Commands.argument("rank", StringArgumentType.word())
                                                .executes(MdtCommands::register))))
                        .then(Commands.literal("lookup")
                                .then(Commands.argument("player", StringArgumentType.word())
                                        .executes(MdtCommands::lookup)))
                        .then(Commands.literal("citation")
                                .requires(source -> source.permissions() != net.minecraft.server.permissions.PermissionSet.NO_PERMISSIONS)
                                .then(Commands.argument("player", StringArgumentType.word())
                                        .then(Commands.argument("reason", StringArgumentType.greedyString())
                                                .executes(MdtCommands::citation))))
                        .then(Commands.literal("bolo")
                                .then(Commands.literal("add")
                                        .then(Commands.argument("text", StringArgumentType.greedyString())
                                                .executes(MdtCommands::boloAdd)))
                                .then(Commands.literal("del")
                                        .then(Commands.argument("id", StringArgumentType.word())
                                                .executes(MdtCommands::boloDel)))
                                .then(Commands.literal("list").executes(MdtCommands::boloList)))
                        .executes(MdtCommands::help)));
    }

    private static int help(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        send(source, "=== Politi MDT ===");
        send(source, "/mdt lookup <player> - read a civilian record");
        send(source, "/mdt register <player> <rank> - add an officer (op)");
        send(source, "/mdt citation <player> <reason> - issue a citation (op)");
        send(source, "/mdt bolo add <text> - add a be-on-the-lookout");
        send(source, "/mdt bolo list - list all BOLOs");
        send(source, "/mdt bolo del <id> - remove a BOLO");
        return Command.SINGLE_SUCCESS;
    }

    private static int register(CommandContext<CommandSourceStack> context) {
        String player = StringArgumentType.getString(context, "player");
        String rank = StringArgumentType.getString(context, "rank");
        MdtState.OFFICERS.put(player.toLowerCase(), new MdtState.Officer(player, rank));
        send(context.getSource(), "Registered officer " + player + " with rank " + rank + ".");
        return Command.SINGLE_SUCCESS;
    }

    private static int lookup(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        String player = StringArgumentType.getString(context, "player");
        List<MdtState.Citation> citations = MdtState.getRecord(player);
        send(source, "=== Record: " + player + " ===");
        if (citations.isEmpty()) {
            send(source, "No citations on file. Clean record.");
        } else {
            send(source, "Citations: " + citations.size());
            for (MdtState.Citation citation : citations) {
                send(source, TIME_FORMAT.format(Instant.ofEpochMilli(citation.time()))
                        + " by " + citation.officer() + ": " + citation.reason());
            }
        }
        return Command.SINGLE_SUCCESS;
    }

    private static int citation(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        String player = StringArgumentType.getString(context, "player");
        String reason = StringArgumentType.getString(context, "reason");
        String officer = source.getTextName();
        MdtState.addCitation(player, officer, reason);
        send(source, "Citation filed for " + player + ": " + reason);
        return Command.SINGLE_SUCCESS;
    }

    private static int boloAdd(CommandContext<CommandSourceStack> context) {
        String text = StringArgumentType.getString(context, "text");
        String officer = context.getSource().getTextName();
        long id = MdtState.addBolo(text, officer);
        send(context.getSource(), "BOLO #" + id + " added: " + text);
        return Command.SINGLE_SUCCESS;
    }

    private static int boloDel(CommandContext<CommandSourceStack> context) {
        String idText = StringArgumentType.getString(context, "id");
        try {
            long id = Long.parseLong(idText);
            if (MdtState.removeBolo(id)) {
                send(context.getSource(), "BOLO #" + id + " removed.");
            } else {
                send(context.getSource(), "No BOLO with id " + id + ".");
            }
        } catch (NumberFormatException e) {
            send(context.getSource(), "BOLO id must be a number.");
        }
        return Command.SINGLE_SUCCESS;
    }

    private static int boloList(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        send(source, "=== Active BOLOs ===");
        if (MdtState.BOLOS.isEmpty()) {
            send(source, "No active BOLOs.");
        } else {
            for (MdtState.Bolo bolo : MdtState.BOLOS) {
                send(source, "#" + bolo.id() + " [" + bolo.officer() + "] " + bolo.text());
            }
        }
        return Command.SINGLE_SUCCESS;
    }

    private static void send(CommandSourceStack source, String text) {
        source.sendSuccess(() -> Component.literal(text), false);
    }
}
