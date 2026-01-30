package pl.pitruk.ox.managers;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.protection.managers.RegionManager;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import com.sk89q.worldguard.protection.regions.RegionContainer;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.bukkit.entity.Player;

public class OxRegionManager {

    private RegionManager getRegionManager(World world) {
        RegionContainer container = WorldGuard.getInstance().getPlatform().getRegionContainer();
        return container.get(BukkitAdapter.adapt(world));
    }

    public ProtectedRegion getRegion(World world, String regionName) {
        RegionManager rm = getRegionManager(world);
        if (rm == null)
            return null;
        return rm.getRegion(regionName);
    }

    public boolean isPlayerInRegion(Player player, String regionName) {
        RegionManager rm = getRegionManager(player.getWorld());
        if (rm == null)
            return false;

        ProtectedRegion region = rm.getRegion(regionName);
        if (region == null)
            return false;

        if (region.contains(BukkitAdapter.asBlockVector(player.getLocation()))) {
            return true;
        }

        // Check block below player (standing on region)
        if (region.contains(BukkitAdapter.asBlockVector(player.getLocation().subtract(0, 1, 0)))) {
            return true;
        }

        // Check 2 blocks below player (jumping)
        return region.contains(BukkitAdapter.asBlockVector(player.getLocation().subtract(0, 2, 0)));
    }
}
