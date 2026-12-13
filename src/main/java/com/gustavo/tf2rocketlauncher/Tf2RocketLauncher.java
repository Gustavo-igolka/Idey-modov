package com.gustavo.tf2rocketlauncher;

import com.gustavo.tf2rocketlauncher.block.ModBlocks;
import com.gustavo.tf2rocketlauncher.block.SupplyCabinetTicker;
import com.gustavo.tf2rocketlauncher.command.MercenaryCommands;
import com.gustavo.tf2rocketlauncher.entity.ModEntities;
import com.gustavo.tf2rocketlauncher.item.ModItems;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Tf2RocketLauncher implements ModInitializer {
    public static final String MOD_ID = "tf2_rocket_launcher";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        ModEntities.initialize();
        ModItems.initialize();
        ModBlocks.initialize();
        SupplyCabinetTicker.initialize();
        ModCreativeTabs.initialize();
        MercenaryCommands.initialize();
        LOGGER.info("TF2 Mercenaries initialized");
    }
}
