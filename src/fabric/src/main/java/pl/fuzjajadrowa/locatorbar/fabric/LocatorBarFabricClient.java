package pl.fuzjajadrowa.locatorbar.fabric;

import net.fabricmc.api.ClientModInitializer;

public final class LocatorBarFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        LocatorBarFabricNetworking.initClient();
        //? if >=26.1 {
        //?} else {
        /*net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper.registerKeyBinding(
                pl.fuzjajadrowa.locatorbar.client.LocatorBarKeybinds.OPEN_CONFIG
        );
        */
        //?}
    }
}
