package app.phase.companion.forge;

import app.phase.companion.game.Platform;
import app.phase.companion.game.ServerLifecycle;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;

/**
 * Forge 47 entry point (game 1.20.1; NeoForge 47.1 loads it too). Server logic only: no network channels,
 * blocks or items; guests do not need the mod ({@code displayTest} in {@code mods.toml}).
 *
 * <p>Tick and shutdown come from Forge events, as on Forge 52, in their 1.20.1 form: one
 * {@code TickEvent.ServerTickEvent} fires at both ends of {@code tickServer} and the mod takes the
 * {@code END} phase; {@code ServerStoppingEvent} comes before {@code stopServer}, {@code ServerStoppedEvent}
 * covers a server that crashed before "stopping".
 */
@Mod("phase_companion")
public final class PhaseCompanionForge {
	// ModLoadingContext.get() is deprecated in late Forge 47.4, but it is the only way that works on every
	// Forge 47 and on NeoForge 47.1: the context is not passed to the constructor there.
	@SuppressWarnings("removal")
	public PhaseCompanionForge() {
		String version = ModLoadingContext.get().getActiveContainer().getModInfo().getVersion().toString();
		ServerLifecycle life = new ServerLifecycle(new Platform("forge", version));
		IEventBus bus = MinecraftForge.EVENT_BUS;
		bus.addListener(EventPriority.NORMAL, false, TickEvent.ServerTickEvent.class, event -> {
			if (event.phase == TickEvent.Phase.END) {
				life.tick(event.getServer());
			}
		});
		bus.addListener(EventPriority.NORMAL, false, ServerStoppingEvent.class,
				event -> life.stop(event.getServer()));
		bus.addListener(EventPriority.NORMAL, false, ServerStoppedEvent.class,
				event -> life.stop(event.getServer()));
	}
}
