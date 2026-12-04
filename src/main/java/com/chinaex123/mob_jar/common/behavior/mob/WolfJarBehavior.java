package com.chinaex123.mob_jar.common.behavior.mob;

import com.chinaex123.mob_jar.common.behavior.MobJarBehavior;
import com.chinaex123.mob_jar.common.behavior.MobJarContext;
import com.chinaex123.mob_jar.config.MJServerConfig;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * 狼罐
 * <p>
 * 本身不提供物品交互，只显示驱赶骷髅的范围。
 */
public final class WolfJarBehavior implements MobJarBehavior {

    @Override
    public List<Component> getJadeLines(MobJarContext context) {
        if (!MJServerConfig.WOLF_ENABLED.get()) {
            return List.of();
        }
        int width = MJServerConfig.WOLF_SCARE_RANGE_XZ.get() * 2 + 1;
        int height = MJServerConfig.WOLF_SCARE_RANGE_Y.get() * 2 + 1;
        return List.of(Component.translatable("tooltip.mob_jar.jade.wolf_range", width, height, width));
    }
}
