package org.karn.supersmashmobs.game;

import net.minecraft.advancement.Advancement;
import net.minecraft.advancement.AdvancementFrame;
import net.minecraft.advancement.AdvancementProgress;
import net.minecraft.advancement.AdvancementRequirements;
import net.minecraft.advancement.criterion.Criteria;
import net.minecraft.advancement.criterion.ImpossibleCriterion;
import net.minecraft.item.Items;
import net.minecraft.network.packet.s2c.play.AdvancementUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.StopSoundS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.karn.supersmashmobs.registry.SSMSounds;
import org.karn.supersmashmobs.util.SSMUtil;

import java.util.*;

import static org.karn.supersmashmobs.SuperSmashMobs.MODID;

public class BGMManager {
	public static final Timer BGMTIMER = new Timer();

	public static class BGMInfo {
		public int duration;
		public String name;

		public BGMInfo(int duration, String name) {
			this.duration = duration;
			this.name = name;
		}
	}

	public static Map<String, BGMInfo> bgmList = new HashMap<>();

	public static Map<String, BGMInfo> shuffleMap() {
		bgmList.put("supersmashmobs:bgm.falcon1", new BGMInfo(60 * 4 + 15, "팔콘제로 - Big Blue"));
		bgmList.put("supersmashmobs:bgm.starfox1", new BGMInfo(60 * 2 + 52, "스타폭스 - Corneria"));
		bgmList.put("supersmashmobs:bgm.metaknight1", new BGMInfo(60 * 4 + 9, "커비 - Meta Knight's Revenge"));
		bgmList.put("supersmashmobs:bgm.terry1", new BGMInfo(60 * 5 + 7, "파탈퓨리 - Kurikinton"));
		bgmList.put("supersmashmobs:bgm.kingklul1", new BGMInfo(60 * 4 + 49, "동키콩 - Gang-Plank Galleon"));
		bgmList.put("supersmashmobs:bgm.zelda1", new BGMInfo(60 * 3 + 52, "젤다 - Gerudo Valley"));
		bgmList.put("supersmashmobs:bgm.zelda2", new BGMInfo(60 * 3 + 38, "젤다 - Kass's Theme"));
		bgmList.put("supersmashmobs:bgm.steve1", new BGMInfo(60 * 5 + 10, "마크 - Toys on a Tear"));
		bgmList.put("supersmashmobs:bgm.steve2", new BGMInfo(60 * 5 + 20, "마크 - Glide"));
		bgmList.put("supersmashmobs:bgm.steve3", new BGMInfo(60 * 4 + 52, "마크 - The Arch-Illager"));
		List<Map.Entry<String, BGMInfo>> entryList = new ArrayList<>(bgmList.entrySet());
		Collections.shuffle(entryList);

		Map<String, BGMInfo> shuffledMap = new LinkedHashMap<>();
		for (Map.Entry<String, BGMInfo> entry : entryList) {
			shuffledMap.put(entry.getKey(), entry.getValue());
		}

		bgmList = shuffledMap;
		return shuffledMap;
	}

	public static void playBGM(MinecraftServer server, Map<String, BGMInfo> bgmList) {
		if (!MainGame.isPlaying)
			return;
		SSMUtil.executeCommand(server,
				"execute as @a at @s run playsound " + bgmList.keySet().iterator().next() + " voice @s ~ ~ ~ 1 1");
		testToast(server, Text.of("\uD83C\uDF9C " + bgmList.values().iterator().next().name), Text.of("desc"));

		int duration = bgmList.values().iterator().next().duration;
		if (bgmList.size() > 1) {
			bgmList.remove(bgmList.keySet().iterator().next());
		} else {
			bgmList = shuffleMap();
		}
		Map<String, BGMInfo> finalBgmList = bgmList;

		SSMScheduler.INSTANCE.submit(s -> {
			playBGM(server, finalBgmList);
		}, duration * 20);
	}

	public static void stopBGM(MinecraftServer server) {
		server.getPlayerManager().getPlayerList().forEach(player -> {
			player.networkHandler.sendPacket(new StopSoundS2CPacket(null, SoundCategory.VOICE));
		});
	}

	public static void testToast(MinecraftServer server, Text title, Text description) {
		Identifier test = Identifier.of(MODID, "testtoast");
		var advancement = Advancement.Builder.create()
				.display(Items.MUSIC_DISC_CAT, title, description, null, AdvancementFrame.TASK, true, true, true)
				.criterion("custom_criterion", Criteria.IMPOSSIBLE.create(new ImpossibleCriterion.Conditions()))
				.build(test);
		var progress = new AdvancementProgress();
		progress.init(AdvancementRequirements.allOf(Set.of("custom_criterion")));
		progress.obtain("custom_criterion");
		server.getPlayerManager().getPlayerList().forEach(player -> {
			player.networkHandler.sendPacket(new AdvancementUpdateS2CPacket(false, Set.of(advancement),
					Collections.emptySet(), Map.of(test, progress), false));
			player.networkHandler.sendPacket(new AdvancementUpdateS2CPacket(false, Collections.emptySet(), Set.of(test),
					Collections.emptyMap(), false));
		});
	}
}
