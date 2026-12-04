package com.chinaex123.mob_jar.init;

import com.chinaex123.mob_jar.MobJar;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public interface MJItemTags {

    // ==================== 模组本体 ====================
    /** 犰狳交互冷却 */
    TagKey<Item> CDR_ARMADILLO = modTag("cdr_armadillo");
    /** 鸡交互冷却 */
    TagKey<Item> CDR_CHICKEN = modTag("cdr_chicken");
    /** 鱿鱼交互冷却 */
    TagKey<Item> CDR_SQUID = modTag("cdr_squid");
    /** 鹦鹉交互冷却 */
    TagKey<Item> CDR_PARROT = modTag("cdr_parrot");
    /** 兔子交互冷却 */
    TagKey<Item> CDR_RABBIT = modTag("cdr_rabbit");
    /** 绵羊交互冷却 */
    TagKey<Item> CDR_SHEEP = modTag("cdr_sheep");
    /** 嗅探兽交互冷却 */
    TagKey<Item> CDR_SNIFFER = modTag("cdr_sniffer");
    /** 海龟交互冷却 */
    TagKey<Item> CDR_TURTLE = modTag("cdr_turtle");
    /** 美西螈交互冷却 */
    TagKey<Item> CDR_AXOLOTL = modTag("cdr_axolotl");
    /** 熊猫交互冷却 */
    TagKey<Item> CDR_PANDA = modTag("cdr_panda");
    /** 蜜蜂交互冷却 */
    TagKey<Item> CDR_BEE = modTag("cdr_bee");
    /** 雪傀儡交互冷却 */
    TagKey<Item> CDR_SNOW_GOLEM = modTag("cdr_snow_golem");
    /** 末影人交互冷却 */
    TagKey<Item> CDR_ENDERMAN = modTag("cdr_enderman");
    /** 狐狸交互冷却 */
    TagKey<Item> CDR_FOX = modTag("cdr_fox");
    /** 山羊交互冷却 */
    TagKey<Item> CDR_GOAT = modTag("cdr_goat");
    /** 青蛙交互冷却 */
    TagKey<Item> CDR_FROG = modTag("cdr_frog");

    /** 蜜蜂授粉加速60秒 */
    TagKey<Item> FUNCTION_BEE_60S = modTag("function_bee_60s");
    /** 蜜蜂授粉加速30秒 */
    TagKey<Item> FUNCTION_BEE_30S = modTag("function_bee_30s");

    private static TagKey<Item> modTag(String name) {
        return TagKey.create(Registries.ITEM, MobJar.id(name));
    }
}
