# دليل تثبيت المود — ملك

أُنشئ هذا الدليل تلقائياً عبر ModForge في 23‏/12‏/2026، 10:17:00 م.

## البيانات
- **اسم المود**: ملك (hdshdumnb)
- **إصدار ماين كرافت المطلوب**: Java Edition 1.21.1
- **رابط تحميل الـ jar**: -

## 1) ثبّت Fabric Loader
استخدم المثبت الرسمي فقط: <https://fabricmc.net/use/installer/>
اختر إصدار اللعبة 1.21.1 ثم اضغط Install وشغّل اللانشر واختر ملف تعريف fabric-loader.

## 2) ضع Fabric API مع المود
أغلب المودات تحتاج Fabric API — حمّل نسخة 1.21.1 من صفحة Fabric API على Modrinth: <https://modrinth.com/mod/fabric-api> وضعه في نفس مجلد mods.

## 3) افتح مجلد mods
| النظام | المجلد |
| --- | --- |
| Windows | `%appdata%\.minecraft\mods` (اكتبها في شريط عنوان مستكشف الملفات) |
| macOS | `~/Library/Application Support/minecraft/mods` |
| Linux | `~/.minecraft/mods` |

## 4) شجرة المجلدات (نصياً)
```
.minecraft
└─ mods
   ├─ fabric-api-x.x.x+1.21.1.jar
   └─ hdshdumnb-1.0.0.jar   ← ملف المود من الرابط أعلاه
```

## 5) شغّل اللعبة
اختر ملف التعريف fabric-loader-1.21.1 في اللانشر ثم ابدأ لعبة جديدة — المود يظهر في شاشة Mods داخل اللعبة.

---
ملاحظة: ضع ملف jar النهائي فقط (بدون -sources/-dev) ولا تفتح الملف بنفسك — ضعه كما هو داخل مجلد mods.
