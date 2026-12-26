package com.immersive_nature.ethereal;

import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/** What only the player's game needs: how the crown looks in the hand and its petals. */
final class EtherealClient {

    private EtherealClient() {
    }

    static void init(IEventBus modBus) {
        modBus.addListener(EtherealClient::setup);
        modBus.addListener(EtherealClient::registerPetals);
    }

    /** The model of the crown picks the picture by the number in its name (0.02 = 2, see models/item/flower_crown.json). */
    private static void setup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> ItemProperties.register(Ethereal.FLOWER_CROWN.get(), Ethereal.res("look"),
                (stack, level, entity, seed) -> FlowerCrownItem.numberOf(stack) / 100f));
    }

    private static void registerPetals(RegisterParticleProvidersEvent event) {
        Ethereal.PETALS.values().forEach(petal -> event.registerSpriteSet(petal.get(),
                sprites -> (type, level, x, y, z, xd, yd, zd) -> new PetalParticle(level, x, y, z, sprites)));
    }
}
