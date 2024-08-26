package me.despical.spawnerprotection;

import com.bgsoftware.wildstacker.api.events.SpawnerPlaceEvent;
import com.bgsoftware.wildstacker.api.events.SpawnerStackEvent;
import com.bgsoftware.wildstacker.api.events.SpawnerUnstackEvent;
import com.bgsoftware.wildstacker.api.objects.StackedSpawner;
import me.despical.commons.compat.XMaterial;
import me.despical.commons.configuration.ConfigUtils;
import me.despical.spawnerprotection.utils.LocationSerializer;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

/**
 * @author Despical
 * <p>
 * Created at 25.08.2024
 */
public class Main extends JavaPlugin implements Listener {

	private FileConfiguration config;
	private Set<String> placedSpawners;

	@Override
	public void onEnable() {
		final File file = new File(getDataFolder(), "data.yml");

		if (!file.exists()) {
			saveResource("data.yml", false);
		}

		this.config = ConfigUtils.getConfig(this, "data");
		this.placedSpawners = new HashSet<>(config.getStringList("placed-spawners"));

		getServer().getPluginManager().registerEvents(this, this);
	}

	@Override
	public void onDisable() {
		this.config.set("placed-spawners", new ArrayList<>(this.placedSpawners));
		ConfigUtils.saveConfig(this, config, "data");
	}

	@EventHandler
	public void onPlace(SpawnerPlaceEvent event) {
		placedSpawners.add(LocationSerializer.toString(event.getSpawner()));
	}

	@EventHandler
	public void onStack(SpawnerStackEvent event) {
		placedSpawners.remove(LocationSerializer.toString(event.getSpawner()));

		scheduleAdd(event.getSpawner());
	}

	@EventHandler
	public void onBreak(SpawnerUnstackEvent event) {
		final StackedSpawner spawner = event.getSpawner();
		final int decreasedAmount = spawner.getStackAmount() - event.getAmount();

		placedSpawners.remove(LocationSerializer.toString(spawner));

		if (decreasedAmount > 0) {
			scheduleAdd(event.getSpawner());
		}
	}

	@EventHandler
	public void onBreak(BlockBreakEvent event) {
		if (event.getBlock().getType() != XMaterial.SPAWNER.parseMaterial()) return;

		final String location = LocationSerializer.toString(event.getBlock().getLocation());
		final String[] locationArray = location.split(", ");
		final boolean contains = placedSpawners.stream().anyMatch(loc -> {
			String[] indexedArray = loc.split(", ");

			for (int i = 0; i < 4; i++) {
				if (!indexedArray[i].equals(locationArray[i])) {
					return false;
				}
			}

			return true;
		});

		if (!contains) {
			event.setCancelled(true);
		}
	}

	private void scheduleAdd(StackedSpawner spawner) {
		getServer().getScheduler().runTaskLater(this, () -> placedSpawners.add(LocationSerializer.toString(spawner)), 1L);
	}
}