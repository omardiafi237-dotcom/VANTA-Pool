# بناء VANTA APK من الهاتف دون Android Studio

1. افتح https://github.com من المتصفح وأنشئ حساباً أو سجّل الدخول.
2. أنشئ مستودعاً جديداً (New repository)، واجعله Private أو Public، ثم Create repository.
3. فك ضغط ملف المشروع على الهاتف إن أمكن، ثم ارفع **محتويات مجلد المشروع** إلى المستودع عبر Add file > Upload files. يجب أن يظهر `app` و`build.gradle` و`settings.gradle` في جذر المستودع.
4. إذا لم ترفع مجلد `.github` لأنه مخفي، أنشئ ملفاً جديداً من Add file > Create new file واكتب اسم المسار `.github/workflows/android.yml`، ثم الصق محتوى الملف `android.yml` الموجود في الحزمة واحفظه.
5. افتح تبويب Actions، اختر `Build VANTA APK`، ثم Run workflow.
6. انتظر حتى تنتهي المهمة بعلامة خضراء. افتح نتيجة التشغيل، وانزل إلى Artifacts، ثم نزّل `VANTA-debug-APK`.
7. فك ضغط ملف الـ Artifact، وستجد `app-debug.apk`. افتحه على الهاتف واسمح بالتثبيت من هذا المصدر إذا طلب Android ذلك.

ملاحظات:
- هذه طريقة بناء سحابية؛ لا تحتاج Android Studio ولا كمبيوتر.
- أول بناء قد يستغرق عدة دقائق.
- الملف الناتج Debug APK للتجربة وليس نسخة متجر موقّعة.
- لم يتم التحقق من نجاح البناء على GitHub بعد؛ إذا فشل، أرسل صورة سجل الخطأ من Actions لأصلحه.
