package kr.pyke.damageskins.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import kr.pyke.PykeLib;
import kr.pyke.damageskins.data.DataLoader;
import kr.pyke.damageskins.registry.item.ModItems;
import kr.pyke.util.constants.COLOR;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class DamageSkinCommand {
    private DamageSkinCommand() { }

    private static final List<DamageTask> PENDING_TASKS = new ArrayList<>();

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

        dispatcher.register(Commands.literal("데미지테스트")
            .requires(source -> source.hasPermission(2))
            .executes(DamageSkinCommand::testDamage)
        );

        ServerTickEvents.END_SERVER_TICK.register(server -> PENDING_TASKS.removeIf(DamageTask::tick));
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

    private static int testDamage(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        ServerPlayer player = source.getPlayerOrException();

        AABB area = player.getBoundingBox().inflate(10.0);
        List<IronGolem> golems = player.level().getEntitiesOfClass(IronGolem.class, area);

        if (golems.isEmpty()) {
            source.sendFailure(Component.literal("주변에 철 골렘이 없습니다."));
            return 0;
        }

        for (IronGolem golem : golems) {
            PENDING_TASKS.add(new DamageTask(player, golem, 10, 4));
        }

        return 1;
    }

    private static class DamageTask {
        private final ServerPlayer attacker;
        private final IronGolem target;
        private int remainingCounts;
        private final int interval;
        private int tickCounter = 0;

        public DamageTask(ServerPlayer attacker, IronGolem target, int counts, int interval) {
            this.attacker = attacker;
            this.target = target;
            this.remainingCounts = counts;
            this.interval = interval;
        }

        public boolean tick() {
            if (!target.isAlive()) {
                return true;
            }
            if (tickCounter++ % interval == 0) {
                target.invulnerableTime = 0;
                target.hurt(attacker.damageSources().playerAttack(attacker), 10.0f);
                remainingCounts--;
            }
            return remainingCounts <= 0;
        }
    }
}