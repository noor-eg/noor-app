<p align="center">
  <img src="./screenshots/noor_logo.png" alt="شعار تطبيق نور" width="120" />
</p>

<h1 align="center">نور (Noor)</h1>

<p align="center">
  <strong>مصحف المدينة المنورة لأندرويد — حر ومفتوح المصدر، يعمل بدون إنترنت بالكامل</strong>
</p>

<p align="center">
  <a href="https://github.com/noor-eg/noor-app/releases/latest"><img src="https://img.shields.io/badge/version-2.0.0-E2AF56?style=flat-square" alt="الإصدار" /></a>
  <a href="./LICENSE"><img src="https://img.shields.io/badge/license-GPL--3.0-2E7D32?style=flat-square" alt="الرخصة" /></a>
  <img src="https://img.shields.io/badge/Android-5.0%2B-3DDC84?style=flat-square&logo=android&logoColor=white" alt="أندرويد" />
  <img src="https://img.shields.io/badge/offline-100%25-1F6FB2?style=flat-square" alt="بدون إنترنت" />
  <img src="https://img.shields.io/badge/ads-none-success?style=flat-square" alt="بدون إعلانات" />
  <img src="https://img.shields.io/badge/permissions-VIBRATE%20only-success?style=flat-square" alt="صلاحية الاهتزاز فقط" />
</p>

<p align="center">
  تطبيق قرآن كريم بسيط وسريع لأجهزة أندرويد يعرض صفحات <strong>مصحف المدينة المنورة</strong> (604 صفحة) بجودتها الأصلية ووضع ليلي مريح وبحث فوري، مع التزام كامل بالخصوصية والعمل بدون إنترنت منذ اللحظة الأولى.
</p>

---

## تحميل التطبيق

يمكنك تحميل أحدث نسخة رسمية موقّعة من تطبيق **نور** بصيغة `APK` مباشرةً من صفحة الإصدارات على GitHub:

<p align="center">
  <a href="https://github.com/noor-eg/noor-app/releases/download/v2.0.0/noor_v2.0.0.apk">
    <img src="https://raw.githubusercontent.com/rubenpgrady/get-it-on-github/refs/heads/main/get-it-on-github.png" alt="Get it on GitHub" height="75" />
  </a>
</p>

<p align="center">
  <a href="https://github.com/noor-eg/noor-app/releases/download/v2.0.0/noor_v2.0.0.apk"><strong>تحميل مباشر — الإصدار v2.0.0 (APK)</strong></a>
  &nbsp;|&nbsp;
  <a href="https://github.com/noor-eg/noor-app/releases">جميع الإصدارات وملف بصمات SHA-256</a>
</p>

---

## لقطات الشاشة

<table align="center">
  <tr>
    <td align="center"><img src="./screenshots/Screenshot_1.png" alt="لقطة شاشة 1" width="200" /></td>
    <td align="center"><img src="./screenshots/Screenshot_2.png" alt="لقطة شاشة 2" width="200" /></td>
    <td align="center"><img src="./screenshots/Screenshot_3.png" alt="لقطة شاشة 3" width="200" /></td>
    <td align="center"><img src="./screenshots/Screenshot_4.png" alt="لقطة شاشة 4" width="200" /></td>
  </tr>
  <tr>
    <td align="center"><img src="./screenshots/Screenshot_5.png" alt="لقطة شاشة 5" width="200" /></td>
    <td align="center"><img src="./screenshots/Screenshot_6.png" alt="لقطة شاشة 6" width="200" /></td>
    <td align="center"><img src="./screenshots/Screenshot_7.png" alt="لقطة شاشة 7" width="200" /></td>
    <td align="center"><img src="./screenshots/Screenshot_8.png" alt="لقطة شاشة 8" width="200" /></td>
  </tr>
</table>

---

## المبادئ الأساسية للتطبيق

- **التطبيق حر ومفتوح المصدر (`GPL-3.0`)**.
- **التطبيق مجاني بالكامل** بدون أي اشتراكات أو مشتريات داخل التطبيق.
- **التطبيق خالٍ من الإعلانات بالكامل**.
- **التطبيق خالٍ من التتبع والتجسس** ولا يضم أي مكتبات تحليلات أو إحصاءات.
- **التطبيق لا يحتاج إلى إنترنت** — جميع الصفحات ونص البحث وتقسيمات الأرباع والأحزاب مدمجة داخل التطبيق وقت البناء.
- **التطبيق لا يرسل أي بيانات إلى المطور**.
- **التطبيق لا يرسل أي بيانات إلى أي جهة خارجية** مع تعطيل النسخ الاحتياطي السحابي (`android:allowBackup="false"`).
- **بدون صلاحية إنترنت** — صلاحية `INTERNET` محذوفة تماماً من التطبيق؛ ويطلب `AndroidManifest.xml` فقط صلاحية `VIBRATE` لتشغيل تنبيهات الاهتزاز الخفيفة عند نهاية الربع والحزب والجزء.

---

## أبرز المميزات

- عرض صفحات المصحف الشريف كاملةً (**604 صفحة**) بصيغة **PNG** بجودتها الأصلية ودقتها الكاملة (`width_1260`) **دون أي ضغط أو تحويل أو تقليل للجودة**.
- **شاشة بداية داكنة** تعرض شعار التطبيق الدائري بإطار ذهبي واسم التطبيق في المنتصف وإصدار التطبيق أسفل الشاشة لمدة ثانيتين.
- **وضع ليلي دائم** (خلفية سوداء ونص أبيض) مريح للعين أثناء القراءة.
- **تكبير وتصغير الصفحات بأصبعين** (من `1x` حتى `4x`) مثل تطبيق الصور، مع دعم النقر المزدوج للتكبير السريع والعودة للحجم الطبيعي.
- **عرض الجزء والحزب والربع** في الشريط العلوي لنافذة القراءة بالترتيب: **(الجزء • الحزب • الربع)** دون تكرار رقم الصفحة.
- **نسبة التقدّم المئوية** في منتصف الشريط السفلي بين رقم الصفحة الحالية وإجمالي الصفحات مع شريط انتقال سريع.
- **تنبيهات اهتزاز خفيفة وسريعة** عند الوصول إلى نهاية كل ربع (مرة واحدة)، وكل حزب (مرتين)، وكل جزء (ثلاث مرات).
- **دليل استخدام القارئ** بنفس تصميم نوافذ التطبيق وبزر **«فهمت»**، يظهر مرة واحدة فقط عند أول دخول لنافذة القراءة.
- **بحث فوري بدون إنترنت** بالآيات، وأسماء السور، أو أرقام الصفحات مع تجاهل التشكيل وتوحيد الهمزات **وبدون حد أقصى لعدد النتائج**.
- **فهرس مرتّب** حسب السور والأجزاء.
- **علامات مرجعية وحفظ آخر صفحة** محلياً على جهازك فقط (`SharedPreferences` بوضع `MODE_PRIVATE`).
- **نافذة ترحيبية** عند أول تشغيل فقط توضّح مبادئ الخصوصية في التطبيق.
- **نافذة متابعة القراءة** بنفس تصميم النافذة الترحيبية تظهر عند كل دخول للتطبيق (باستثناء المرة الأولى)، تنقلك إلى آخر موضع للقراءة عند الضغط على زر **«اذهب»**، وتختفي تلقائياً بعد **3 ثوانٍ** في حالة عدم الضغط.
- **شريط علوي بسيط** يعرض اسم التطبيق، عنوان «مصحف المدينة المنورة»، وزر البحث.

---

## هل تبحث عن تطبيق شامل؟ (Quran.com)

صُمِّم تطبيق **نور** ليكون خفيفاً، سريعاً، ومخصّصاً للقراءة الصافية بدون إنترنت أو تتبع.  
أما إذا كنت ترغب في تطبيق قرآن كريم **شامل** يوفّر مزايا إضافية مثل: **التلاوات الصوتية المتصلة بأصوات أشهر القراء، التفاسير المتعددة، الترجمات بأكثر من 20 لغة، وتظليل الآيات مع التلاوة**، فنوصيك باستخدام التطبيق الرسمي مفتوح المصدر **[Quran.com (Quran for Android)](https://github.com/quran/quran_android)**:

<p align="center">
  <a href="https://play.google.com/store/apps/details?id=com.quran.labs.androidquran">
    <img src="https://play.google.com/intl/en_us/badges/static/images/badges/en_badge_web_generic.png" alt="Get it on Google Play" height="70" />
  </a>
  <a href="https://apt.izzysoft.de/packages/com.quran.labs.androidquran">
    <img src="https://gitlab.com/IzzyOnDroid/repo/-/raw/master/assets/IzzyOnDroid.png" alt="Get it at IzzyOnDroid" height="70" />
  </a>
  <a href="https://github.com/quran/quran_android/releases">
    <img src="https://raw.githubusercontent.com/rubenpgrady/get-it-on-github/refs/heads/main/get-it-on-github.png" alt="Get it on GitHub" height="70" />
  </a>
</p>

<p align="center">
  <sub>متوفر أيضاً لأجهزة iPhone و iPad عبر <a href="https://apps.apple.com/us/app/quran-by-quran-com-%D9%82%D8%B1%D8%A2%D9%86/id1118663303">App Store</a>.</sub>
</p>

---

## كيف يتم تضمين الصفحات بدون إنترنت؟

لا يتصل التطبيق بالإنترنت أثناء الاستخدام نهائياً. بدلاً من ذلك، يقوم سكربت **`scripts/prepare_assets.py`** أثناء **وقت البناء فقط** بـ:

1. تحميل صور الصفحات الأصلية (1 إلى 604) من `https://android.quran.com/data/width_1260` وحفظها مباشرةً بصيغة **PNG** دون أي ضغط أو تحويل أو تعديل.
2. تحميل نص البحث النظيف من `https://api.alquran.cloud/v1/quran/quran-simple-clean` وتوليد `app/src/main/assets/quran_simple.txt` وملف تقسيمات الأرباع والأحزاب والأجزاء `app/src/main/assets/divisions.txt`.
3. التحقق من اكتمال عدد الصفحات (604) وصحة ملفات PNG وعدد الآيات قبل إكمال عملية البناء.

يمكن التحكم في عدد مهام التحميل المتوازية عبر المتغير التالي:

| المتغير | القيمة الافتراضية | الوصف |
|---|---|---|
| `WORKERS` | `8` | عدد مهام التحميل المتوازية |

---

## البناء والتوقيع عبر GitHub Actions

ملف **`.github/workflows/android-release.yml`** يقوم تلقائياً بـ:

1. تخزين الأصول المحمّلة مؤقتاً عبر `actions/cache` لتسريع البناءات التالية.
2. تشغيل `scripts/prepare_assets.py` لتجهيز صفحات المصحف الأصلية (`PNG`) ونص البحث وحدود الأرباع والأحزاب.
3. فك تشفير مفتاح التوقيع المؤقت، وتوليد نسخة **`APK`** موقّعة مع ملف بصمة التحقق **`SHA256SUMS.txt`**.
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
# تجهيز الصفحات الأصلية بصيغة PNG ونص البحث وتقسيمات الأرباع (يحتاج إنترنت في أول مرة فقط)
python3 scripts/prepare_assets.py

# بناء نسخة Release APK
./gradlew -PskipPrepareAssets=true assembleRelease
```

---

## التقنيات المستخدمة

- **اللغة:** Kotlin `2.0.21`
- **الواجهة:** Jetpack Compose + Material 3 (`compose-bom:2024.12.01`)
- **أندرويد:** `minSdk = 21`، `targetSdk = 35`، `compileSdk = 35`، معرّف الحزمة `com.noor`، الإصدار `2.0.0` (`versionCode = 5`)
- **الأذونات:** `android.permission.VIBRATE` فقط (لتنبيهات نهاية الربع والحزب والجزء)
- **تحسين الكود:** R8 Full Mode، `isMinifyEnabled = true`، `isShrinkResources = true`، `noCompress += "png"` للحفاظ على الصور الأصلية داخل الحزمة دون إعادة ضغط، وحصر الموارد على اللغة العربية فقط (`ar`)
- **الاعتماديات:** بدون أي مكتبات شبكة أو إعلانات أو تتبع

---

## هيكل المشروع

```text
├── .github/workflows/
│   └── android-release.yml       # بناء وتوقيع APK وتوليد SHA256SUMS.txt تلقائياً مع Cache للأصول
├── screenshots/                  # شعار التطبيق ولقطات الشاشة المعروضة في README
├── scripts/
│   └── prepare_assets.py         # تحميل الصفحات الأصلية (PNG) ونص البحث وتقسيمات الأرباع وقت البناء
├── app/src/main/
│   ├── AndroidManifest.xml       # صلاحية VIBRATE فقط ومع allowBackup="false"
│   └── java/com/noor/
│       ├── MainActivity.kt
│       ├── data/
│       │   ├── PageLoader.kt     # قراءة الصفحات الأصلية (PNG) محلياً من assets مع LruCache
│       │   ├── QuranData.kt      # فهرس السور والأجزاء
│       │   ├── QuranDivisions.kt # حساب الجزء والحزب والربع ونهاياتها من divisions.txt
│       │   ├── QuranPrefs.kt     # حفظ آخر صفحة والعلامات وحالة عرض النوافذ محلياً فقط
│       │   └── QuranSearch.kt    # بحث فوري محلي بدون حد أقصى داخل assets/quran_simple.txt
│       └── ui/
│           ├── HomeScreen.kt
│           ├── ReaderScreen.kt      # القراءة مع التكبير بأصبعين والنسبة والاهتزازات
│           ├── ReaderGuideDialog.kt # دليل استخدام القارئ (يظهر مرة واحدة عند أول دخول للقراءة)
│           ├── ResumeDialog.kt      # نافذة متابعة القراءة التلقائية (تختفي بعد 3 ثوانٍ)
│           ├── SplashScreen.kt      # شاشة البداية الداكنة (ثانيتان)
│           ├── WelcomeDialog.kt
│           └── theme/NoorTheme.kt
```

---

## التواصل معنا

نرحّب دائماً بآرائكم ومساهماتكم لتطوير التطبيق وجعله أفضل تجربة قراءة ممكنة. يمكنك التواصل معنا عبر البريد الإلكتروني لأي من الأمور التالية:

- تقديم **اقتراحات** لتحسين تجربة الاستخدام أو التصميم.
- **الإبلاغ عن مشكلة** أو خطأ تقني أثناء استخدام التطبيق.
- **طلب ميزة جديدة** ترغب في إضافتها في الإصدارات القادمة.
- أي **استفسارات عامة** أو ملاحظات حول المشروع والخصوصية.

<p align="center">
  <a href="mailto:contact.noorapp@proton.me">
    <img src="https://img.shields.io/badge/Email-contact.noorapp%40proton.me-6D4AFF?style=for-the-badge&logo=protonmail&logoColor=white" alt="البريد الإلكتروني" />
  </a>
</p>

<p align="center">
  كما يمكنك فتح تذكرة مباشرة عبر <a href="https://github.com/noor-eg/noor-app/issues">صفحة Issues على GitHub</a>.
</p>

---

## المطور

<div align="center">

<table>
  <tr>
    <td align="center" width="480">
      <br />
      <img src="./screenshots/Screenshot_9.png" alt="محمد رمضان محمد" width="130" height="130" />
      <br /><br />
      <strong>محمد رمضان محمد</strong><br />
      <sub>مطوّر تطبيق نور — Android Developer</sub>
      <br /><br />
      <p>
        تطبيقات أندرويد حرة ومفتوحة المصدر<br />
        تركّز على البساطة والخصوصية التامة
      </p>
      <p>
        <img src="https://img.shields.io/badge/Kotlin-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin" />
        <img src="https://img.shields.io/badge/Jetpack%20Compose-1F6FB2?style=flat-square&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose" />
        <img src="https://img.shields.io/badge/Open%20Source-9A6B16?style=flat-square&logo=opensourceinitiative&logoColor=white" alt="Open Source" />
      </p>
      <p>
        <a href="https://github.com/noor-eg/noor-app"><img src="https://img.shields.io/badge/GitHub-181717?style=for-the-badge&logo=github&logoColor=white" alt="GitHub" /></a>
        <a href="mailto:contact.noorapp@proton.me"><img src="https://img.shields.io/badge/Email-6D4AFF?style=for-the-badge&logo=protonmail&logoColor=white" alt="Email" /></a>
        <a href="https://github.com/noor-eg/noor-app/issues"><img src="https://img.shields.io/badge/Issues-2E7D32?style=for-the-badge&logo=github&logoColor=white" alt="Issues" /></a>
      </p>
      <sub>شكراً لاستخدامك تطبيق نور ⭐</sub>
      <br /><br />
    </td>
  </tr>
</table>

</div>

---

## الرخصة ومصادر البيانات

- كود التطبيق مرخّص بموجب **GNU General Public License v3.0 (`GPL-3.0`)**.
- صور صفحات المصحف ونص البحث تُجلب أثناء البناء من `android.quran.com` و`api.alquran.cloud` وتخضع لشروط مصادرهما الأصلية.
