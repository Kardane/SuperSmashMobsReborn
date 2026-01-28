package org.karn.supersmashmobs.registry;

import net.minecraft.registry.Registry;
import org.karn.supersmashmobs.kit.Kit;
import org.karn.supersmashmobs.kit.Skill;
import org.reflections.Reflections;

import java.lang.reflect.Method;
import java.util.Set;

import static org.karn.supersmashmobs.SuperSmashMobs.MODID;
import static org.karn.supersmashmobs.SuperSmashMobs.LOGGER;

public class SSMKitRegistryUtil {

	public static void registerSkill(String id, Skill skill) {
		Registry.register(SSMRegistries.SKILL, MODID + ":" + id, skill);
	}

	public static void registerJob(String id, Kit kit) {
		Registry.register(SSMRegistries.KIT, MODID + ":" + id, kit);
	}

	public static void registerKitSkills() {
		LOGGER.info("Starting Auto-Registration for Kits...");
		Reflections reflections = new Reflections("org.karn.supersmashmobs.kit");
		Set<Class<? extends Kit>> kitClasses = reflections.getSubTypesOf(Kit.class);

		int count = 0;
		for (Class<? extends Kit> kitClass : kitClasses) {
			try {
				// Ignore abstract classes (like Kit itself if picked up, though getSubTypes
				// usually picks concrete if specific)
				if (java.lang.reflect.Modifier.isAbstract(kitClass.getModifiers())) {
					continue;
				}

				// Look for a public static void register() method
				Method registerMethod = kitClass.getMethod("register");
				registerMethod.invoke(null);
				count++;
			} catch (NoSuchMethodException e) {
				LOGGER.warn("Kit class {} does not have a static register() method.", kitClass.getName());
			} catch (Exception e) {
				LOGGER.error("Failed to register Kit: {}", kitClass.getName(), e);
			}
		}
		LOGGER.info("Registered {} Kits.", count);
	}
}
