# 变体覆盖规则

Mob Jar 分两层解析捕获到的生物变体：

1. **自动解析**（`MobVariants`）：`VariantHolder`、`DyeColor`、村民职业、熊猫基因、史莱姆大小，以及一次通用 NBT 扫描。
2. **数据驱动覆盖**（`VariantOverrides`）：资源包中的 JSON 规则可以覆盖显示名称。如果没有规则匹配，就使用自动解析的结果。

## 规则放在哪里

```text
assets/<namespace>/variants/*.json
```

客户端在资源重载时会加载该目录下的每一个 JSON 文件。模组或整合包可以在自己的命名空间下添加规则，而不需要改动 Mob Jar。

## 规则格式

一个文件要么是 JSON 数组，要么是一个带 `rules` 数组的对象：

```json
[
  {
    "entity": "mymod:beast",
    "path": "Variant",
    "value": "fire",
    "name": "mymod.variant.beast.fire",
    "fallback": "Fire"
  }
]
```

各字段的含义：

- **`entity`**（必填）：实体类型 id，或 `"*"` 表示任意实体。
- **`path`**（必填）：NBT 路径，用点分隔。例如 `Variant`、`VillagerData.profession`。
- **`value`**（必填）：用来比较的字符串、数字或布尔值。字符串 id 会忽略命名空间（`minecraft:tabby` 也能匹配 `tabby`）。
- **`name`**（必填）：规则匹配时显示的翻译键。
- **`fallback`**（可选）：当客户端语言里没有 `name` 对应的翻译时使用的纯文本。如果省略，就对值做人性化处理。

规则的求值顺序是：先按文件顺序，再按文件内的数组顺序。实体专属规则会先于 `"*"` 规则被检查。第一个匹配的规则胜出。

## 示例

覆盖某个模组变体：

```json
[
  {
    "entity": "iceandfire:dragon",
    "path": "Variant",
    "value": 2,
    "name": "iceandfire.dragon.variant.emerald",
    "fallback": "Emerald"
  }
]
```

给所有带有 `Tame` 字节的生物命名：

```json
[
  {
    "entity": "*",
    "path": "Tame",
    "value": 1,
    "name": "mob_jar.variant.tamed",
    "fallback": "Tamed"
  }
]
```

之后像平常一样，把翻译添加到语言文件里：

```json
{
  "mymod.variant.beast.fire": "Fire Beast"
}
```

## 说明

- 这一层只处理**显示名称**，不会改变已捕获的实体数据。
- 写错的 `path` 或 `value` 只会导致规则不匹配，不会引发崩溃。
- 修改规则后，请用 `F3+T`（或重载资源包）来生效。
- 规则位于 `assets` 下，所以它们属于资源包，而不属于数据包。这样名称解析就留在客户端进行，也就是渲染工具提示的地方。
