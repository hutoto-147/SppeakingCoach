# راهنمای آپلود نسخه ۰.۳.۰ در GitHub

۱. از مخزن فعلی یک نسخه پشتیبان بگیر (Code → Download ZIP).
۲. فایل `SpeakingCoach_0.3.0_GitHub_Ready.zip` را Extract کن.
۳. وارد پوشه استخراج‌شده شو؛ باید مستقیماً `.github`، `app`، `scripts`، `build.gradle` و `settings.gradle` را ببینی.
۴. در GitHub مخزن `hutoto-147/SppeakingCoach` را باز کن و از Add file → Upload files استفاده کن.
۵. تمام محتویات داخل پوشه استخراج‌شده را انتخاب و مستقیماً در ریشه مخزن آپلود کن. خود پوشه نسخه را آپلود نکن.
۶. فایل‌های هم‌مسیر موجود در ریشه باید با نسخه جدید جایگزین شوند. پوشه قدیمی تو در تو `SpeakingCoach_0.2.0` را می‌توان پس از اطمینان از بیلد موفق حذف کرد.
۷. Commit changes را روی شاخه `main` انجام بده.
۸. در Actions، اجرای `Build Speaking Coach APK` را باز کن. فقط پس از سبز شدن مراحل Validate و Build، Artifact به نام `SpeakingCoach-APK` را دانلود کن.
۹. ZIP مربوط به Artifact را Extract و فایل `app-debug.apk` را نصب کن.

**مهم:** Cache مربوط به `speakingcoach-debug-signing-v1` را در GitHub Actions حذف نکن؛ برای نصب نسخه جدید روی نسخه قبلی، کلید امضای Debug باید ثابت بماند.
