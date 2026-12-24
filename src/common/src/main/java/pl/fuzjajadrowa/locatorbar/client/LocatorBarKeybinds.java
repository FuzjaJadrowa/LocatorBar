package pl.fuzjajadrowa.locatorbar.client;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.platform.InputConstants;

public final class LocatorBarKeybinds {
    //? if >=1.21.11 {
    //? if >=26.1 {
    public static final KeyMapping OPEN_CONFIG = new KeyMapping("key.locatorbar.open_config", InputConstants.UNKNOWN.getType(), InputConstants.UNKNOWN.getValue(), KeyMapping.Category.MISC);
    //?} else {
    /*public static final KeyMapping OPEN_CONFIG = new KeyMapping("key.locatorbar.open_config", InputConstants.Type.KEYSYM, -1, KeyMapping.Category.MISC);*/
    //?}
    //?} else {
    /*public static final KeyMapping OPEN_CONFIG = new KeyMapping("key.locatorbar.open_config", InputConstants.Type.KEYSYM, -1, "key.categories.misc");*/
    //?}

    private LocatorBarKeybinds() {
    }

    public static void tick() {
        Minecraft minecraft = Minecraft.getInstance();
        while (OPEN_CONFIG.consumeClick()) {
            //? if >=26.4 {
            if (minecraft.player != null) {
                minecraft.gui.setScreen(new LocatorBarConfigScreen(null));
            }
            //?} elif >=26.2 {
            if (minecraft.player != null) {
                minecraft.setScreenAndShow(new LocatorBarConfigScreen(null));
            }
            //?} else {
            /*if (minecraft.player != null && minecraft.screen == null) {
                minecraft.setScreen(new LocatorBarConfigScreen(null));
            }*/
            //?}
        }
    }
}