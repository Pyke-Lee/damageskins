package kr.pyke.damageskins.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import kr.pyke.PykeLib;
import kr.pyke.damageskins.data.DataLoader;
import kr.pyke.damageskins.registry.item.ModItems;
import kr.pyke.util.constants.COLOR;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.Collection;

public class DamageSkinCommand {
    private DamageSkinCommand() { }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher, CommandBuildContext commandBuildContext, Commands.CommandSelection commandSelection) {
        dispatcher.register(Commands.literal("dskin")
            .requires(source -> source.hasPermission(2))
            .then(Commands.literal("give")
                .then(Commands.argument("target", EntityArgument.players())
                    .then(Commands.argument("skinID", StringArgumentType.string())
                        .suggests(DataLoader::suggest)
                        .executes(DamageSkinCommand::giveSkin)
                    )
                )
            )
        );
    }

    private static int giveSkin(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        Collection<ServerPlayer> targets = EntityArgument.getPlayers(context, "target");
        String skinID = StringArgumentType.getString(context, "skinID");

        CommandSourceStack source = context.getSource();
        ServerPlayer serverPlayer = source.getPlayerOrException();

        if (DataLoader.getDamageSkin(skinID) == null) {
            PykeLib.sendSystemMessage(serverPlayer, COLOR.RED.getColor(), String.format("존재하지 않는 스킨 ID입니다. (ID: %s)", skinID));
            return 0;
        }

        ItemStack itemStack = new ItemStack(ModItems.DAMAGE_SKIN_ITEM);
        CompoundTag tag = itemStack.getOrCreateTag();
        tag.putString("SkinID", skinID);
        itemStack.setTag(tag);
        itemStack.setHoverName(Component.literal(DataLoader.getDamageSkin(skinID).displayName()).withStyle(style -> style.withItalic(false)));

        for (ServerPlayer target : targets) {
            ItemStack giveStack = itemStack.copy();
            if (!target.getInventory().add(giveStack)) {
                target.drop(giveStack, false);
            }
        }

        PykeLib.sendSystemMessage(serverPlayer, COLOR.LIME.getColor(), String.format("%d명에게 스킨 아이템이 지급 되었습니다. (ID: %s)", targets.size(), skinID));
        return targets.size();
    }
}