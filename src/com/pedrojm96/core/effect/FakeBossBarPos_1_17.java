package com.pedrojm96.core.effect;

import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

import com.pedrojm96.core.effect.CoreBossBar.Color;
import com.pedrojm96.core.effect.CoreBossBar.Style;
/**
 * Objeto que contiene los metodos del falso BossBar en las versiones iguales o superiores a 1.17 del servidor de minecraft implementando la api de bukkt/spigot.
 * 
 * @author PedroJM96
 * @version 1.4
 *
 */
public class FakeBossBarPos_1_17 implements FakeBossBar{
	private String name;
	private final UUID playerUuid;
	private boolean send = false;
	private float progress;
	private final float maxProgress = 1.0F;
	private boolean isProgress = false;
	private BossBar bar;
	private BarColor color;
	private BarStyle style;
	
	public FakeBossBarPos_1_17(Plugin plugin,Player player, String mensaje,Color color,Style style,float pro) {
		this.name = mensaje;
		this.playerUuid = player != null ? player.getUniqueId() : null;
		this.color = BarColor.valueOf(color.name());
		this.style = BarStyle.valueOf(style.name().replaceAll("PROGRESS", "SOLID").replaceAll("NOTCHED", "SEGMENTED"));
		if(pro>0) {
			isProgress = true;
			this.progress = pro;
		}else {
			isProgress = false;
			this.progress = this.maxProgress;
		}
		try {
			createBossBattleServer();
		}catch (Exception e) {
			System.out.println("Please report the bug at: https://github.com/PedroJM96/CoreLibBukkit");
			e.printStackTrace();
		}
	}
	
	public void createBossBattleServer() throws Exception{
		this.bar = Bukkit.createBossBar(this.name, this.color, this.style);
	}
	
	private double clampProgress(float value) {
		if (value < 0.0F) {
			return 0.0D;
		}
		if (value > 1.0F) {
			return 1.0D;
		}
		return value;
	}

	@Override
	public void setName(String paramString) {
		this.name = paramString;
		if (this.bar != null) {
			this.bar.setTitle(paramString);
		}
	}

	@Override
	public void destroy() {
		if (this.bar != null) {
			this.bar.setVisible(false);
			this.bar.removeAll();
		}
		this.send = false;
	}

	@Override
	public void send() {
		if (this.bar == null || this.playerUuid == null) {
			return;
		}
		Player target = Bukkit.getPlayer(this.playerUuid);
		if (target == null || !target.isOnline()) {
			return;
		}
		this.bar.setProgress(clampProgress(this.progress));
		this.bar.addPlayer(target);
		this.bar.setVisible(true);
		this.send = true;
	}
	@Override
	public void setProgress(float progress)
	 {
		this.progress = progress;
		if (this.bar != null) {
			this.bar.setProgress(clampProgress(this.isProgress ? this.progress : this.maxProgress));
		}
	 }
	@Override
	public boolean isSend() {
		// TODO Auto-generated method stub
		return this.send;
	}

	@Override
	public float getProgress() {
		// TODO Auto-generated method stub
		return this.progress;
	}
}
