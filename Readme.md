&lt;div align=&quot;center&quot;&gt;

&lt;img src=&quot;screenshots/noor_logo.png&quot; alt=&quot;شعار تطبيق نور&quot; width=&quot;120&quot; /&gt;

# نور (Noor)

**مصحف المدينة المنورة لأندرويد — حر ومفتوح المصدر، يعمل بدون إنترنت بالكامل**

[الإصدار](https://www.google.com/search?q=..%2F..%2Freleases%2Flatest)
[الرخصة](https://www.google.com/search?q=LICENSE)
[](#التقنيات-المستخدمة)
[](#المبادئ-الأساسية-للتطبيق)
[](#المبادئ-الأساسية-للتطبيق)
[](#المبادئ-الأساسية-للتطبيق)

تطبيق قرآن كريم بسيط وسريع لأجهزة أندرويد يعرض صفحات **مصحف المدينة المنورة** (604 صفحة) بجودتها الأصلية ووضع ليلي مريح وبحث فوري، مع التزام كامل بالخصوصية والعمل بدون إنترنت منذ اللحظة الأولى.

&lt;/div&gt;

---

## لقطات الشاشة

&lt;div align=&quot;center&quot;&gt;

| | | | |
|:---:|:---:|:---:|:---:|
| &lt;img src=&quot;screenshots/Screenshot_1.png&quot; alt=&quot;لقطة شاشة 1&quot; width=&quot;200&quot; /&gt; | &lt;img src=&quot;screenshots/Screenshot_2.png&quot; alt=&quot;لقطة شاشة 2&quot; width=&quot;200&quot; /&gt; | &lt;img src=&quot;screenshots/Screenshot_3.png&quot; alt=&quot;لقطة شاشة 3&quot; width=&quot;200&quot; /&gt; | &lt;img src=&quot;screenshots/Screenshot_4.png&quot; alt=&quot;لقطة شاشة 4&quot; width=&quot;200&quot; /&gt; |
| &lt;img src=&quot;screenshots/Screenshot_5.png&quot; alt=&quot;لقطة شاشة 5&quot; width=&quot;200&quot; /&gt; | &lt;img src=&quot;screenshots/Screenshot_6.png&quot; alt=&quot;لقطة شاشة 6&quot; width=&quot;200&quot; /&gt; | &lt;img src=&quot;screenshots/Screenshot_7.png&quot; alt=&quot;لقطة شاشة 7&quot; width=&quot;200&quot; /&gt; | &lt;img src=&quot;screenshots/Screenshot_8.png&quot; alt=&quot;لقطة شاشة 8&quot; width=&quot;200&quot; /&gt; |

&lt;/div&gt;

---

## المبادئ الأساسية للتطبيق

- **التطبيق حر ومفتوح المصدر (`GPL-3.0`)**.
- **التطبيق مجاني بالكامل** بدون أي اشتراكات أو مشتريات داخل التطبيق.
- **التطبيق خالٍ من الإعلانات بالكامل**.
- **التطبيق خالٍ من التتبع والتجسس** ولا يضم أي مكتبات تحليلات أو إحصاءات.
- **التطبيق لا يحتاج إلى إنترنت** — جميع الصفحات ونص البحث مدمجة داخل التطبيق وقت البناء.
- **التطبيق لا يرسل أي بيانات إلى المطور**.
- **التطبيق لا يرسل أي بيانات إلى أي جهة خارجية** مع تعطيل النسخ الاحتياطي السحابي (`android:allowBackup="false"`).
- **التطبيق لا يطلب أي أذونات** — ملف `AndroidManifest.xml` لا يطلب أي صلاحية (`INTERNET` محذوفة تماماً).

---

## أبرز المميزات

- عرض صفحات المصحف الشريف كاملةً (**604 صفحة**) بصيغة **PNG** بجودتها الأصلية ودقتها الكاملة (`width_1260`) **دون أي ضغط أو تحويل أو تقليل للجودة**.
- **وضع ليلي دائم** (خلفية سوداء ونص أبيض) مريح للعين أثناء القراءة.
- **بحث فوري بدون إنترنت** بالآيات، وأسماء السور، أو أرقام الصفحات مع تجاهل التشكيل وتوحيد الهمزات **وبدون حد أقصى لعدد النتائج**.
- **فهرس مرتّب** حسب السور والأجزاء.
- **علامات مرجعية وحفظ آخر صفحة** محلياً على جهازك فقط (`SharedPreferences` بوضع `MODE_PRIVATE`).
- **نافذة ترحيبية** عند أول تشغيل فقط توضّح مبادئ الخصوصية في التطبيق.
- **نافذة متابعة القراءة** بنفس تصميم النافذة الترحيبية تظهر عند كل دخول للتطبيق (باستثناء المرة الأولى)، تنقلك إلى آخر موضع للقراءة عند الضغط على زر **«اذهب»**، وتختفي تلقائياً بعد **3 ثوانٍ** في حالة عدم الضغط.
- **شريط علوي بسيط** يعرض اسم التطبيق، عنوان «مصحف المدينة المنورة»، وزر البحث.

---

## كيف يتم تضمين الصفحات بدون إنترنت؟

لا يتصل التطبيق بالإنترنت أثناء الاستخدام نهائياً. بدلاً من ذلك، يقوم سكربت **`scripts/prepare_assets.py`** أثناء **وقت البناء فقط** بـ:

1. تحميل صور الصفحات الأصلية (1 إلى 604) من `https://android.quran.com/data/width_1260` وحفظها مباشرةً بصيغة **PNG** دون أي ضغط أو تحويل أو تعديل.
2. تحميل نص البحث النظيف من `https://api.alquran.cloud/v1/quran/quran-simple-clean` وتوليد `app/src/main/assets/quran_simple.txt`.
3. التحقق من اكتمال عدد الصفحات (604) وصحة ملفات PNG وعدد الآيات قبل إكمال عملية البناء.

يمكن التحكم في عدد مهام التحميل المتوازية عبر المتغير التالي:

| المتغير | القيمة الافتراضية | الوصف |
|---|---|---|
| `WORKERS` | `8` | عدد مهام التحميل المتوازية |

---

## البناء والتوقيع عبر GitHub Actions

ملف **`.github/workflows/android-release.yml`** يقوم تلقائياً بـ:

1. تخزين الأصول المحمّلة مؤقتاً عبر `actions/cache` لتسريع البناءات التالية.
2. تشغيل `scripts/prepare_assets.py` لتجهيز صفحات المصحف الأصلية (`PNG`) ونص البحث.
3. فك تشفير مفتاح التوقيع المؤقت، وتوليد نسختَي **`APK`** و**`AAB`** موقّعتَين مع ملف بصمات **`SHA256SUMS.txt`**.
4. حذف ملف التوقيع المؤقت فور انتهاء البناء.

### الأسرار المطلوبة في GitHub Secrets

أضف الأسرار الأربعة التالية من `Settings -> Secrets and variables -> Actions`:

- `RELEASE_KEYSTORE_BASE64` — ملف المفتاح (`.jks`) محوّلاً إلى نص Base64 في سطر واحد.
- `KEYSTORE_PASSWORD` — كلمة مرور ملف المفتاح.
- `KEY_ALIAS` — الاسم المستعار للمفتاح داخل ملف `.jks`.
- `KEY_PASSWORD` — كلمة مرور الـ Alias.

> **ملاحظة:** تفشل عملية البناء تلقائياً إذا كان أي سر من الأسرار الأربعة ناقصاً. كما أن هذه الأسرار مشفّرة بالكامل ولا يمكن لأي مستخدم الاطلاع عليها حتى لو كان المستودع عاماً.

---

## البناء المحلي

### المتطلبات
- JDK 17
- Android SDK (`compileSdk = 35`)
- Python 3 (بدون أي مكتبات خارجية إضافية)

### الأوامر

```bash
# تجهيز الصفحات الأصلية بصيغة PNG ونص البحث (يحتاج إنترنت في أول مرة فقط)
python3 scripts/prepare_assets.py

# بناء نسخة Release
./gradlew -PskipPrepareAssets=true assembleRelease bundleRelease
```

---

## التقنيات المستخدمة

- **اللغة:** Kotlin `2.0.21`
- **الواجهة:** Jetpack Compose + Material 3 (`compose-bom:2024.12.01`)
- **أندرويد:** `minSdk = 21`، `targetSdk = 35`، `compileSdk = 35`، معرّف الحزمة `com.noor`، الإصدار `1.4.0` (`versionCode = 4`)
- **تحسين الكود:** R8 Full Mode، `isMinifyEnabled = true`، `isShrinkResources = true`، `noCompress += "png"` للحفاظ على الصور الأصلية داخل الحزمة دون إعادة ضغط، وحصر الموارد على اللغة العربية فقط (`ar`)
- **الاعتماديات:** بدون أي مكتبات شبكة أو إعلانات أو تتبع

---

## هيكل المشروع

```text
├── .github/workflows/
│   └── android-release.yml     # بناء وتوقيع APK/AAB تلقائياً مع Cache للأصول الأصلية
├── screenshots/                # شعار التطبيق ولقطات الشاشة المعروضة في README
├── scripts/
│   └── prepare_assets.py       # تحميل الصفحات الأصلية (PNG) ونص البحث وقت البناء
├── app/src/main/
│   ├── AndroidManifest.xml     # بدون أي أذونات ومع allowBackup="false"
│   └── java/com/noor/
│       ├── MainActivity.kt
│       ├── data/
│       │   ├── PageLoader.kt   # قراءة الصفحات الأصلية (PNG) محلياً من assets مع LruCache
│       │   ├── QuranData.kt    # فهرس السور والأجزاء
│       │   ├── QuranPrefs.kt   # حفظ آخر صفحة والعلامات محلياً فقط
│       │   └── QuranSearch.kt  # بحث فوري محلي بدون حد أقصى داخل assets/quran_simple.txt
│       └── ui/
│           ├── HomeScreen.kt
│           ├── ReaderScreen.kt
│           ├── ResumeDialog.kt # نافذة متابعة القراءة التلقائية (تختفي بعد 3 ثوانٍ)
│           ├── WelcomeDialog.kt
│           └── theme/NoorTheme.kt
```

---

## الرخصة ومصادر البيانات

- كود التطبيق مرخّص بموجب **GNU General Public License v3.0 (`GPL-3.0`)**.
- صور صفحات المصحف ونص البحث تُجلب أثناء البناء من `android.quran.com` و`api.alquran.cloud` وتخضع لشروط مصادرهما الأصلية.
