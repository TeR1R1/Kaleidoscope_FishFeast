package com.chinaex123.kaleidoscope_fish_feast.effect;

import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

/**
 * 虚空穿梭：获得效果时记录当前坐标与维度，不立即传送；
 * 效果自然结束时返回记录坐标。喝牛奶或其他方式提前移除时不触发返回。
 */
public class VoidTransitEffect extends MobEffect {

    public static final String DATA_KEY = "ksff_void_transit";

    public VoidTransitEffect(MobEffectCategory category, int color) {
        super(category, color);
    }

    @Override
    public void onEffectStarted(LivingEntity livingEntity, int amplifier) {
        if (livingEntity instanceof ServerPlayer player && !player.level().isClientSide) {
            recordPosition(player);
        }
    }

    /** 首次获得效果时记录坐标；效果被刷新时不重复记录。 */
    public static void recordPosition(ServerPlayer player) {
        if (player.getPersistentData().contains(DATA_KEY)) {
            return;
        }
        CompoundTag data = new CompoundTag();
        data.putString("Dimension", player.level().dimension().location().toString());
        data.putDouble("X", player.getX());
        data.putDouble("Y", player.getY());
        data.putDouble("Z", player.getZ());
        data.putFloat("Yaw", player.getYRot());
        data.putFloat("Pitch", player.getXRot());
        player.getPersistentData().put(DATA_KEY, data);
    }

    /** 效果自然结束：传送回记录的坐标并清除记录；若目标维度无效或不可用则安全中止传送。 */
    public static void returnToRecorded(ServerPlayer player) {
        CompoundTag persistent = player.getPersistentData();
        if (!persistent.contains(DATA_KEY, Tag.TAG_COMPOUND)) {
            persistent.remove(DATA_KEY);
            return;
        }
        CompoundTag data = persistent.getCompound(DATA_KEY);
        persistent.remove(DATA_KEY);

        String dimensionName = data.getString("Dimension");
        if (dimensionName.isEmpty()) {
            return;
        }
        ResourceLocation dimensionId = ResourceLocation.tryParse(dimensionName);
        MinecraftServer server = player.server;
        if (dimensionId == null || server == null) {
            return;
        }
        ServerLevel target = server.getLevel(ResourceKey.create(Registries.DIMENSION, dimensionId));
        if (target == null) {
            return;
        }

        double x = data.getDouble("X");
        double y = data.getDouble("Y");
        double z = data.getDouble("Z");
        float yaw = data.getFloat("Yaw");
        float pitch = data.getFloat("Pitch");

        player.teleportTo(target, x, y, z, yaw, pitch);
        player.fallDistance = 0.0F;
    }

    /** 非死亡克隆（如从末地传送门返回主世界）时深拷贝记录坐标，避免新旧实体共享可变 NBT。 */
    public static void copyRecord(ServerPlayer original, ServerPlayer cloned) {
        CompoundTag originalData = original.getPersistentData();
        if (originalData.contains(DATA_KEY, Tag.TAG_COMPOUND)) {
            cloned.getPersistentData().put(DATA_KEY, originalData.getCompound(DATA_KEY).copy());
        }
    }

    /** 喝牛奶或其它方式移除效果：只清除记录，不传送。 */
    public static void clearRecord(ServerPlayer player) {
        player.getPersistentData().remove(DATA_KEY);
    }
}
