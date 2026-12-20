package pl.twojnick.bombamod;

import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class BombaModClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(FakeBomb::tick);

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(ClientCommandManager.literal("bomba")
                .then(ClientCommandManager.argument("nick", StringArgumentType.word())
                    .executes(ctx -> {
                        String nick = StringArgumentType.getString(ctx, "nick");
                        MinecraftClient mc = MinecraftClient.getInstance();
                        mc.send(() -> mc.setScreen(new BombaScreen(nick)));
                        return 1;
                    })));

            dispatcher.register(ClientCommandManager.literal("odbomb")
                .then(ClientCommandManager.argument("nick", StringArgumentType.word())
                    .executes(ctx -> {
                        String nick = StringArgumentType.getString(ctx, "nick");
                        FakeBomb.restore(nick);
                        ctx.getSource().sendFeedback(
                            Text.literal(nick + " joined the game").formatted(Formatting.YELLOW));
                        return 1;
                    })));
        });
    }
}
