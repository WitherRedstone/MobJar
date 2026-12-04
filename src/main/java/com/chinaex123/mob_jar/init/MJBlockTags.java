package com.chinaex123.mob_jar.init;

import com.chinaex123.mob_jar.MobJar;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public interface MJBlockTags {

    // ==================== 模组本体 ====================
    /** 雪傀儡攻击需要的方块 */
    TagKey<Block> SNOW_GOLEM_ATTACK_TARGET = modTag("snow_golem_attack_target");

    private static TagKey<Block> modTag(String name) {
        return TagKey.create(Registries.BLOCK, MobJar.id(name));
    }
}
