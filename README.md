# ملك

مود ماين كرافت (Fabric) لنسخة 1.21.1 — بُني عبر ModForge v9.

## الميزات (8)

- **my_block** — بلوك
- **my_item** — عنصر
- **my_tool** — أداة (سيف، درجة ماسي)
- **my_food** — طعام
- **tweak_ender_pearl** — تعديل عنصر موجود
- **efficiency_holder** — عنصر
- **my_enchant** — تعويذة
- **my_enchant_tool** — أداة (سيف، درجة ماسي)

## معلومات تقنية

- **Mod ID**: `hdshdumnb`
- **Package**: `com.example.hdshdumnb`
- **Minecraft**: `1.21.1`
- **Fabric Loader**: `>= 0.20.1`
- **Fabric API**: `0.116.19+1.21.1`
- **Java**: 21 (لتشغيل اللعبة) — أدوات البناء تستخدم JDK 25

## البناء يدوياً

```bash
./gradlew build
```
الملف الجاهز للتوزيع يكون في `build/libs/hdshdumnb-1.0.0.jar` (تجاهل ملفات `-sources` و `-dev`).

## التثبيت

1. ثبّت [Fabric Loader](https://fabricmc.net/use/).
2. ضع Fabric API وملف هذا المود داخل مجلد `mods`.
