# گالری TCH (TCH Gallery)

یک گالری تصویر سبک، سریع، کاملاً آفلاین و فارسی برای گوشی‌های TCH و اندروید ۱۲ به بالا.

- **پکیج:** `ir.amirmoeini.tchgallery`
- **زبان:** Kotlin + Jetpack Compose + Material 3
- **کمترین/هدف SDK:** minSdk 24 — targetSdk/compileSdk 35
- **توسعه‌دهنده:** امیرحسین معینی

## امکانات

- نمایش شبکه‌ای تصاویر با ۲ تا ۵ ستون (قابل تنظیم)
- آلبوم‌ها بر اساس پوشه، با جست‌وجوی نام فایل/آلبوم
- نمایشگر تمام‌صفحه با سوایپ (HorizontalPager)
- محبوب‌ها (قلب) — ذخیره‌شده به‌صورت محلی
- حالت انتخاب چندگانه: اشتراک‌گذاری گروهی و حذف گروهی
- حذف با پنجره تأیید سیستمی در اندروید ۱۱+ (`MediaStore.createDeleteRequest`)
- دیالوگ اطلاعات تصویر (نام، آلبوم، حجم، ابعاد، تاریخ، مسیر)
- پوسته روشن/تیره/هماهنگ با سیستم + پشتیبانی کامل RTL
- پشتیبانی از دسترسی محدود اندروید ۱۴ (`READ_MEDIA_VISUAL_USER_SELECTED`) با بنر «مدیریت تصاویر مجاز»
- بدون تبلیغ، بدون اینترنت، بدون ارسال هیچ داده‌ای

## مجوزها

| مجوز | کاربرد |
|---|---|
| `READ_MEDIA_IMAGES` | اندروید ۱۳+ — خواندن تصاویر |
| `READ_MEDIA_VISUAL_USER_SELECTED` | اندروید ۱۴+ — دسترسی محدود به تصاویر انتخاب‌شده |
| `READ_EXTERNAL_STORAGE` (maxSdk 32) | اندروید ۱۲ و پایین‌تر |

## ساخت APK

1. پوشه `TCHGallery` را در Android Studio (Ladybug یا جدیدتر) باز کنید.
   > نکته: فایل‌های باینری `gradlew` و `gradle/wrapper/gradle-wrapper.jar` در این بسته نیستند. کافی است در Android Studio از مسیر `File > Sync Project with Gradle Files` استفاده کنید (استودیو خودش Gradle 8.9 را می‌آورد) یا در ترمینال دستور `gradle wrapper --gradle-version 8.9` را یک‌بار اجرا کنید تا اسکریپت‌ها ساخته شوند.
2. اجازه دهید Gradle Sync کامل شود (نیاز به JDK 17 و Android SDK 35).
3. برای ساخت نسخه آزمایشی: `Build > Build Bundle(s) / APK(s) > Build APK(s)`
   یا در ترمینال:
   ```bash
   ./gradlew assembleDebug
   ```
   خروجی: `app/build/outputs/apk/debug/app-debug.apk`
4. برای نسخه انتشار، ابتدا یک keystore بسازید و در `app/build.gradle.kts` بلوک `signingConfigs` را اضافه کنید، سپس:
   ```bash
   ./gradlew assembleRelease
   ```

## ساختار پروژه

```
app/src/main/java/ir/amirmoeini/tchgallery/
├── MainActivity.kt
├── TchGalleryApp.kt
├── data/
│   ├── PhotoItem.kt          # مدل تصویر و آلبوم
│   ├── MediaRepository.kt    # خواندن/حذف از MediaStore
│   ├── FavoritesStore.kt     # ذخیره محبوب‌ها
│   └── SettingsStore.kt      # پوسته، ستون‌ها، پوشه‌های مخفی
└── ui/
    ├── GalleryApp.kt         # Scaffold، تب‌ها، انتخاب چندگانه، اشتراک‌گذاری
    ├── GalleryViewModel.kt   # وضعیت و عملیات
    ├── Permissions.kt        # منطق مجوز بر اساس نسخه اندروید
    ├── components/           # PhotoGrid، EmptyState، ErrorState
    ├── screens/              # PhotoViewer، Albums، Settings، PhotoInfoDialog
    └── theme/Theme.kt
```

## یادداشت فنی

- تصاویر با Coil و از روی `content://` بارگذاری می‌شوند؛ هیچ نسخه‌سازی یا کش سنگینی انجام نمی‌شود تا روی گوشی‌های ضعیف TCH روان بماند.
- تنظیمات و محبوب‌ها در `SharedPreferences` نگه‌داری می‌شوند (بدون Room) تا حجم و مصرف حافظه کم بماند.
- `allowBackup=false` است تا فهرست محبوب‌ها و تنظیمات از دستگاه خارج نشود.
