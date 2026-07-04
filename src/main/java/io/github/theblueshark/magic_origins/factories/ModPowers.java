package io.github.theblueshark.magic_origins.factories;

import io.github.apace100.apoli.power.factory.PowerFactory;
import io.github.apace100.apoli.registry.ApoliRegistries;
import io.github.theblueshark.magic_origins.MagicOriginsMod;
import io.github.theblueshark.magic_origins.factories.power.MimicPower;
import net.minecraft.registry.Registry;
import net.minecraft.util.Identifier;

public class ModPowers {

    public static PowerFactory<?> MIMIC_POWER =
            MimicPower.createFactory();

    public static void register() {
        Registry.register(
                ApoliRegistries.POWER_FACTORY,
                new Identifier(MagicOriginsMod.MODID, "mimic"),
                MIMIC_POWER
        );
    }
}
