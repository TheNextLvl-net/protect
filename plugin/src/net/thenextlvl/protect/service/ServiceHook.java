package net.thenextlvl.protect.service;

import net.thenextlvl.protect.ProtectPlugin;
import net.thenextlvl.service.protection.ProtectionController;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.ServicePriority;
import org.jspecify.annotations.NullMarked;

@NullMarked
public final class ServiceHook {
    private ServiceHook() {
    }

    public static void register(final ProtectPlugin plugin, final Plugin serviceIO) {
        if (!isSupported(serviceIO)) {
            plugin.getComponentLogger().warn("ServiceIO version {} is not supported (requires 3.0.0-rc.0 or newer)",
                    serviceIO.getPluginMeta().getVersion());
            return;
        }
        plugin.getServer().getServicesManager().register(ProtectionController.class,
                new ServiceProtectionController(plugin), plugin, ServicePriority.Highest);
        plugin.getComponentLogger().info("ServiceIO detected, providing protections");
    }

    /**
     * Checks for the protection API of version 3, which older versions do not have.
     */
    private static boolean isSupported(final Plugin serviceIO) {
        try {
            Class.forName("net.thenextlvl.service.protection.ProtectionController", false, serviceIO.getClass().getClassLoader());
            return true;
        } catch (final ClassNotFoundException e) {
            return false;
        }
    }
}
