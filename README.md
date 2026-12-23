# ملك

مود ماين كرافت (Fabric) لنسخة 26.4 — بُني عبر ModForge v9.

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

- **Mod ID**: `hdshdu`
- **Package**: `com.example.hdshdu`
- **Minecraft**: `26.4`
- **Fabric Loader**: `>= 0.20.1`
- **Fabric API**: `0.169.4+26.4`
- **Java**: 25 (لتشغيل اللعبة) — أدوات البناء تستخدم JDK 25

## البناء يدوياً

```bash
./gradlew build
```
الملف الجاهز للتوزيع يكون في `build/libs/hdshdu-1.0.0.jar` (تجاهل ملفات `-sources` و `-dev`).

## التثبيت

1. ثبّت [Fabric Loader](https://fabricmc.net/use/).
2. ضع Fabric API وملف هذا المود داخل مجلد `mods`.
