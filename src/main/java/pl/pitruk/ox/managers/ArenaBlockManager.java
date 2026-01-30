package pl.pitruk.ox.managers;

import com.sk89q.worldedit.EditSession;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldedit.extent.clipboard.BlockArrayClipboard;
import com.sk89q.worldedit.extent.clipboard.Clipboard;
import com.sk89q.worldedit.function.operation.ForwardExtentCopy;
import com.sk89q.worldedit.function.operation.Operation;
import com.sk89q.worldedit.function.operation.Operations;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.regions.CuboidRegion;
import com.sk89q.worldedit.regions.Region;
import com.sk89q.worldedit.session.ClipboardHolder;
import com.sk89q.worldedit.world.block.BlockTypes;
import com.sk89q.worldguard.protection.regions.ProtectedRegion;
import org.bukkit.World;
import pl.pitruk.ox.Ox;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;

public class ArenaBlockManager {

    private final Ox plugin;
    private final Map<String, Clipboard> savedSchematics = new HashMap<>();

    public ArenaBlockManager(Ox plugin) {
        this.plugin = plugin;
    }

    public void saveRegion(World world, ProtectedRegion protectedRegion) {
        if (protectedRegion == null)
            return;

        // Convert WG region to WE region
        Region region = new CuboidRegion(
                BukkitAdapter.adapt(world),
                protectedRegion.getMinimumPoint(),
                protectedRegion.getMaximumPoint());

        BlockArrayClipboard clipboard = new BlockArrayClipboard(region);

        try (EditSession editSession = WorldEdit.getInstance().newEditSession(BukkitAdapter.adapt(world))) {
            ForwardExtentCopy forwardExtentCopy = new ForwardExtentCopy(
                    editSession, region, clipboard, region.getMinimumPoint());
            // Copying default (air included)
            Operations.complete(forwardExtentCopy);
            savedSchematics.put(protectedRegion.getId(), clipboard);
            plugin.getLogger().info("Saved schematic for region: " + protectedRegion.getId());
        } catch (Exception e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to save region: " + protectedRegion.getId(), e);
        }
    }

    // Clears the region (sets to AIR)
    public void clearRegion(World world, ProtectedRegion protectedRegion) {
        if (protectedRegion == null)
            return;

        Region region = new CuboidRegion(
                BukkitAdapter.adapt(world),
                protectedRegion.getMinimumPoint(),
                protectedRegion.getMaximumPoint());

        try (EditSession editSession = WorldEdit.getInstance().newEditSession(BukkitAdapter.adapt(world))) {
            editSession.setBlocks(region, BlockTypes.AIR.getDefaultState());
            editSession.flushSession();
        } catch (Exception e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to clear region: " + protectedRegion.getId(), e);
        }
    }

    public void restoreRegion(World world, ProtectedRegion protectedRegion) {
        if (protectedRegion == null)
            return;
        if (!savedSchematics.containsKey(protectedRegion.getId())) {
            plugin.getLogger().warning("No schematic found for region: " + protectedRegion.getId());
            return;
        }

        Clipboard clipboard = savedSchematics.get(protectedRegion.getId());

        try (EditSession editSession = WorldEdit.getInstance().newEditSession(BukkitAdapter.adapt(world))) {
            Operation operation = new ClipboardHolder(clipboard)
                    .createPaste(editSession)
                    .to(clipboard.getOrigin())
                    .ignoreAirBlocks(false)
                    .build();
            Operations.complete(operation);
            editSession.flushSession();
        } catch (Exception e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to restore region: " + protectedRegion.getId(), e);
        }
    }
}
