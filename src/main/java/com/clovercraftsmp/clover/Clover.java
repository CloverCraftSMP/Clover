package com.clovercraftsmp.clover;

//? if <=1.21.1 {
/*import com.clovercraftsmp.clover.util.LootTableUtil;
*///?}

import com.clovercraftsmp.clover.advancement.SeasonalAdvancements;
import com.clovercraftsmp.clover.advancement.WinterAttachments;
import com.clovercraftsmp.clover.companion.CcbotClient;
import com.clovercraftsmp.clover.config.CloverConfig;
import com.clovercraftsmp.clover.networking.ClientboundRemoveNoSleepPacket;
import com.clovercraftsmp.clover.networking.ClientboundSetAfkPacket;
import com.clovercraftsmp.clover.util.ItemStackUtil;
import com.clovercraftsmp.clover.util.filter.Filter;
import dev.kikugie.fletching_table.fabric.Entrypoint;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetEnchantmentsFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Entrypoint(Entrypoint.MAIN)
public class Clover implements ModInitializer {
    public static final String MOD_ID = "clover";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final CcbotClient ccbot = new CcbotClient();

    @Override
    public void onInitialize() {
        if (!CloverConfig.HANDLER.load()) {
            Clover.LOGGER.error("Config failed to load!");
        }

        WinterAttachments.init();

        boolean isServer = FabricLoader.getInstance().getEnvironmentType() == EnvType.SERVER;

        if (isServer && CloverConfig.HANDLER.instance().ccbotEnabled) {
            ccbot.start();
            ServerLifecycleEvents.SERVER_STOPPING.register((server) -> ccbot.shutdown());
        }

        LootTableEvents.MODIFY.register((resourceKey, builder, lootTableSource, provider) -> {
            ItemStackUtil.onEnchantmentRegistryReady(provider);
            //? if <=1.21.1
            //LootTableUtil.fixLootTables(resourceKey, builder);

            if (resourceKey.equals(BuiltInLootTables.END_CITY_TREASURE)) {
                builder.withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0f))
                        .when(LootItemRandomChanceCondition.randomChance(0.15f))
                        .add(LootItem.lootTableItem(Items.ENCHANTED_BOOK)
                                .apply(new SetEnchantmentsFunction.Builder()
                                        .withEnchantment(ItemStackUtil.MENDING, ConstantValue.exactly(1)))));
            }
        });

        PayloadTypeRegistry.clientboundPlay().register(ClientboundSetAfkPacket.TYPE, ClientboundSetAfkPacket.CODEC);
        PayloadTypeRegistry.clientboundPlay().register(ClientboundRemoveNoSleepPacket.TYPE, ClientboundRemoveNoSleepPacket.CODEC);

        Filter.registerFilters();

        SeasonalAdvancements.init();
    }

    /**
     * Adapts to the {@link Identifier} changes introduced in 1.21.
     */
    public static Identifier id(String namespace, String path) {
        //? if <1.21 {
        /*return new Identifier(namespace, path);
        *///?} else
        return Identifier.fromNamespaceAndPath(namespace, path);
    }

    public static Identifier id(String path) {
        return id(MOD_ID, path);
    }
}