package com.gustavo.ideymodov;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Общая точка входа. Переименуйте пакет и класс в ветке конкретного мода. */
public class IdeyModov implements ModInitializer {
    public static final String MOD_ID = "ideymodov";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("Idey Modov template initialized");
        // Здесь регистрируются общие для клиента и сервера элементы, блоки и события.
    }
}
