package me.despical.spawnerprotection.utils;

import com.bgsoftware.wildstacker.api.objects.StackedSpawner;
import org.bukkit.Location;
import org.jetbrains.annotations.NotNull;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

/**
 * @author Despical
 * <p>
 * Created at 30.05.2020
 */
public final class LocationSerializer {

	private static final DecimalFormat decimalFormat;

	private LocationSerializer() {
	}

	static {
		decimalFormat = new DecimalFormat("0.000");
		DecimalFormatSymbols formatSymbols = decimalFormat.getDecimalFormatSymbols();
		formatSymbols.setDecimalSeparator('.');
		decimalFormat.setDecimalFormatSymbols(formatSymbols);
	}

	@NotNull
	public static String toString(Location loc) {
		if (loc == null) {
			return "";
		}

		return loc.getWorld().getName() + ", " +
			decimalFormat.format(loc.getX()) +
			", " + decimalFormat.format(loc.getY()) +
			", " + decimalFormat.format(loc.getZ());
	}

	@NotNull
	public static String toString(StackedSpawner spawner) {
		if (spawner == null) {
			return "";
		}

		Location loc = spawner.getLocation();

		return loc.getWorld().getName() + ", " +
			decimalFormat.format(loc.getX()) +
			", " + decimalFormat.format(loc.getY()) +
			", " + decimalFormat.format(loc.getZ()) +
			", " + decimalFormat.format(loc.getYaw()) +
			", " + decimalFormat.format(loc.getPitch()) +
			", " + spawner.getSpawnedType().name() +
			", " + spawner.getStackAmount() +
			", " + spawner.getUpgrade().getName();
	}
}