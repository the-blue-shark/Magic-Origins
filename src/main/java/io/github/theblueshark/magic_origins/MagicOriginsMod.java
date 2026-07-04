package io.github.theblueshark.magic_origins;

import io.github.theblueshark.magic_origins.factories.ModPowers;
import io.github.apace100.apoli.util.IdentifierAlias;
import io.github.apace100.calio.resource.OrderedResourceListenerInitializer;
import io.github.apace100.calio.resource.OrderedResourceListenerManager;
import io.github.theblueshark.magic_origins.network.MimicNetworking;
import net.fabricmc.api.ModInitializer;
import net.minecraft.util.Identifier;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class MagicOriginsMod implements ModInitializer, OrderedResourceListenerInitializer {

	public static final String MODID = "magic_origins";
	public static final Logger LOGGER = LogManager.getLogger(MagicOriginsMod.class);

	@Override
	public void onInitialize() {
		IdentifierAlias.addNamespaceAlias(MODID, "apoli");
		ModPowers.register();
		MimicNetworking.registerClient();
	}

	public static Identifier identifier(String path) {
		return new Identifier(MagicOriginsMod.MODID, path);
	}

	@Override
	public void registerResourceListeners(OrderedResourceListenerManager manager) {
	}

}
