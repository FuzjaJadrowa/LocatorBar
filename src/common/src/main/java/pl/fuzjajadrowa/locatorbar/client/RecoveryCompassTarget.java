package pl.fuzjajadrowa.locatorbar.client;

import net.minecraft.core.GlobalPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

final class RecoveryCompassTarget {
    private static volatile Access access;

    private RecoveryCompassTarget() {
    }

    static Lookup read(ItemStack stack, Player player) {
        Access current = access;
        if (current == null) {
            current = createAccess();
            access = current;
        }
        if (current == null) {
            return new Lookup(false, null);
        }

        try {
            Object property = current.getProperty().invoke(null, stack, current.angleId());
            if (property == null) {
                return new Lookup(false, null);
            }
            Object compassTarget = current.compassTarget().get(property);
            if (compassTarget == null) {
                return new Lookup(false, null);
            }
            Object target = current.getPos().invoke(compassTarget, player.level(), stack, player);
            return new Lookup(true, target instanceof GlobalPos globalPos ? globalPos : null);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return new Lookup(false, null);
        }
    }

    private static Access createAccess() {
        try {
            Class<?> propertiesClass = Class.forName("net.minecraft.client.renderer.item.ItemProperties");
            Class<?> resourceLocationClass = Class.forName("net.minecraft.resources.ResourceLocation");
            Object angleId = resourceLocationClass.getMethod("parse", String.class).invoke(null, "minecraft:angle");

            Method getProperty = null;
            for (Method method : propertiesClass.getDeclaredMethods()) {
                if (method.getName().equals("getProperty") && method.getParameterCount() == 2) {
                    getProperty = method;
                    break;
                }
            }
            if (getProperty == null) {
                return null;
            }
            getProperty.setAccessible(true);

            Class<?> compassPropertyClass = Class.forName("net.minecraft.client.renderer.item.CompassItemPropertyFunction");
            Field compassTarget = compassPropertyClass.getDeclaredField("compassTarget");
            compassTarget.setAccessible(true);
            Class<?> targetClass = Class.forName("net.minecraft.client.renderer.item.CompassItemPropertyFunction$CompassTarget");
            Method getPos = null;
            for (Method method : targetClass.getMethods()) {
                if (method.getName().equals("getPos") && method.getParameterCount() == 3) {
                    getPos = method;
                    break;
                }
            }
            if (getPos == null) {
                return null;
            }
            return new Access(getProperty, angleId, compassTarget, getPos);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
            return null;
        }
    }

    record Lookup(boolean supported, GlobalPos pos) {
    }

    private record Access(Method getProperty, Object angleId, Field compassTarget, Method getPos) {
    }
}