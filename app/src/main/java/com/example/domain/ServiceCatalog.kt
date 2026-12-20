package com.example.domain

import java.util.Calendar

data class SubServiceItem(
    val id: String,
    val titleAr: String,
    val titleFr: String,
    val minDzd: Long,
    val maxDzd: Long,
    val durationLabelAr: String
)

data class ServiceCategory(
    val id: String,
    val titleAr: String,
    val titleFr: String,
    val descriptionAr: String,
    val descriptionFr: String,
    val keywords: List<String>,
    val minDzd: Long,
    val maxDzd: Long,
    val subServices: List<SubServiceItem>
)

data class ErrorCodeEntry(
    val brand: String,
    val deviceType: String,
    val code: String,
    val meaningAr: String,
    val actionAr: String
)

data class FaqItem(val qAr: String, val aAr: String)
data class VideoLesson(val titleAr: String, val duration: String, val youtubeUrl: String)
data class WhatsAppTemplate(val titleAr: String, val bodyAr: String)
data class LoyaltyLevel(val nameAr: String, val minOrders: Int, val badgeEmoji: String, val benefitAr: String)
data class BadgeItem(val id: String, val titleAr: String, val conditionAr: String, val unlockedAtOrders: Int)

object ServiceCatalog {
    val serviceCategories: List<ServiceCategory> = listOf(
        ServiceCategory(
            id = "washer",
            titleAr = "الغسالات",
            titleFr = "Machines à laver",
            descriptionAr = "مضخة التصريف، الرولمان والسيليكا، قفل الباب، الصمام والكارت",
            descriptionFr = "Pompe vidange, roulements, sécurité porte, électrovanne et carte",
            keywords = listOf("غسالة", "غسالات", "ماشين", "دوران", "تصريف", "اهتزاز", "تسرب", "باب مقفل", "lave-linge", "machine"),
            minDzd = 1800L,
            maxDzd = 7500L,
            subServices = listOf(
                SubServiceItem("wa_pump", "تغيير مضخة تصريف المياه", "Pompe de vidange", 2200, 4200, "45 دقيقة"),
                SubServiceItem("wa_bearings", "تبديل رولمانات الحلة (Roulements)", "Roulements et joint spi", 4500, 8000, "2.5 ساعة"),
                SubServiceItem("wa_lock", "إصلاح وتغيير قفل الأمان للباب", "Sécurité de porte", 2000, 3500, "35 دقيقة"),
                SubServiceItem("wa_valve", "تبديل صمام دخول الماء والهيتر", "Électrovanne et résistance", 2200, 4500, "45 دقيقة"),
                SubServiceItem("wa_pcb", "إصلاح كارت الأم وتوقف العصر", "Carte mère et essorage", 3000, 7500, "90 دقيقة"),
                SubServiceItem("wa_shock", "تبديل ممتصات الصدمات لمنع الاهتزاز", "Amortisseurs tambour", 2800, 5000, "60 دقيقة")
            )
        ),
        ServiceCategory(
            id = "fridge",
            titleAr = "الثلاجات",
            titleFr = "Réfrigérateurs",
            descriptionAr = "ثلاجات No-Frost وإنفرتر، تعبئة غاز ومعالجة الانسداد والثيرموستات",
            descriptionFr = "No-Frost & Inverter, recharge gaz, thermostat et débouchage circuit",
            keywords = listOf("ثلاجة", "ثلاجات", "فريجيدير", "تجميد", "ثلج", "لا تبرد", "frigo", "réfrigérateur"),
            minDzd = 2000L,
            maxDzd = 9000L,
            subServices = listOf(
                SubServiceItem("fr_gas", "شحن غاز R600a / R134a وتفريغ الهواء", "Recharge gaz R600a/R134a", 3500, 6000, "60 دقيقة"),
                SubServiceItem("fr_nofrost", "إصلاح نظام إذابة الجليد No-Frost", "Système dégivrage No-Frost", 2500, 4800, "60 دقيقة"),
                SubServiceItem("fr_thermo", "تبديل الثيرموستات والحساسات", "Thermostat et sondes", 2000, 3800, "45 دقيقة"),
                SubServiceItem("fr_comp", "تبديل محرك الضاغط (Moteur)", "Remplacement compresseur", 6500, 14000, "2 ساعة"),
                SubServiceItem("fr_seal", "صيانة جوان الباب وتضبيط الإغلاق", "Joint et fermeture de porte", 2000, 4000, "40 دقيقة"),
                SubServiceItem("fr_pcb", "فحص لوحة التحكم الرقمية", "Carte électronique", 3000, 6500, "75 دقيقة")
            )
        ),
        ServiceCategory(
            id = "ac",
            titleAr = "المكيفات",
            titleFr = "Climatisation",
            descriptionAr = "شحن غاز R410A/R32، غسيل كيميائي عميق، إصلاح البطاقة الإلكترونية والضاغط",
            descriptionFr = "Recharge gaz R410A/R32, nettoyage complet, carte électronique et compresseur",
            keywords = listOf("مكيف", "مكيفات", "كليم", "تبريد", "غاز", "فريون", "تسريب ماء", "لا يبرد", "حرارة", "climatiseur", "clim"),
            minDzd = 2000L,
            maxDzd = 8500L,
            subServices = listOf(
                SubServiceItem("ac_gas", "شحن غاز الفريون الأصلي", "Recharge gaz réfrigérant", 3500, 6500, "45 دقيقة"),
                SubServiceItem("ac_clean", "غسيل وتعقيم شامل بالبخار والضغط", "Nettoyage haute pression", 2500, 4000, "60 دقيقة"),
                SubServiceItem("ac_install", "تركيب ونقل مكيف سبليت", "Installation / Démontage Split", 5000, 8500, "2 ساعة"),
                SubServiceItem("ac_pcb", "تصليح كارت إنفرتر (PCB)", "Réparation carte Inverter", 3000, 7500, "90 دقيقة"),
                SubServiceItem("ac_leak", "إصلاح تنقيط الماء وانسداد الصرف", "Réparation fuite d'eau", 1500, 3000, "40 دقيقة"),
                SubServiceItem("ac_comp", "فحص واستبدال الكاباسيتور والضاغط", "Condensateur et compresseur", 2500, 12000, "90 دقيقة")
            )
        ),
        ServiceCategory(
            id = "freezer",
            titleAr = "المجمدات",
            titleFr = "Congélateurs",
            descriptionAr = "صيانة المجمدات الأفقية والعمودية، شحن الغاز، الثيرموستات وإذابة الجليد",
            descriptionFr = "Congélateurs coffre et armoire, recharge gaz, thermostat et dégivrage",
            keywords = listOf("مجمد", "مجمدات", "كونجيلاتور", "تجميد", "ثلاجة", "ثلج", "congel", "congélateur"),
            minDzd = 2000L,
            maxDzd = 8500L,
            subServices = listOf(
                SubServiceItem("fz_gas", "شحن غاز المجمد ومعالجة التسرب", "Recharge gaz congélateur", 3500, 6500, "60 دقيقة"),
                SubServiceItem("fz_thermo", "تبديل الثيرموستات وحساس الحرارة", "Thermostat & sonde", 2000, 3800, "45 دقيقة"),
                SubServiceItem("fz_comp", "فحص وتبديل ضاغط التجميد", "Compresseur congélateur", 6500, 14000, "2 ساعة"),
                SubServiceItem("fz_seal", "تبديل جوان الغطاء لعزل أفضل", "Joint d'étanchéité", 2000, 4200, "40 دقيقة")
            )
        ),
        ServiceCategory(
            id = "dishwasher",
            titleAr = "غسالات الصحون",
            titleFr = "Lave-vaisselle",
            descriptionAr = "إصلاح مضخة التدوير والتصريف، السخان، صمام الدخول والكارت الإلكتروني",
            descriptionFr = "Pompe de cyclage et vidange, résistance, électrovanne et carte électronique",
            keywords = listOf("غسالة صحون", "غسالات الصحون", "صحون", "أواني", "تنظيف", "lave-vaisselle", "dishwasher"),
            minDzd = 2000L,
            maxDzd = 7500L,
            subServices = listOf(
                SubServiceItem("dw_pump", "إصلاح أو تبديل مضخة التصريف والتدوير", "Pompe vidange & cyclage", 2500, 5500, "60 دقيقة"),
                SubServiceItem("dw_heater", "فحص السخان وحساس الحرارة", "Résistance & sonde NTC", 2500, 4800, "50 دقيقة"),
                SubServiceItem("dw_valve", "تبديل صمام دخول الماء والأكواستوب", "Électrovanne & aquastop", 2200, 4200, "45 دقيقة"),
                SubServiceItem("dw_seal", "معالجة تسرب المياه وتنظيف الرشاشات", "Fuite d'eau & bras de lavage", 1800, 3500, "40 دقيقة"),
                SubServiceItem("dw_pcb", "فحص لوحة التحكم والأعطال الإلكترونية", "Carte électronique", 3000, 7000, "90 دقيقة")
            )
        ),
        ServiceCategory(
            id = "preventive",
            titleAr = "أجهزة منزلية أخرى",
            titleFr = "Autres appareils",
            descriptionAr = "الأجهزة المنزلية الصغيرة، عقود الصيانة الوقائية وحماية الأجهزة من الحرارة والغبار",
            descriptionFr = "Petits appareils, contrats préventifs et protection contre chaleur et poussière",
            keywords = listOf("صيانة", "وقاية", "عقد", "فحص", "تنظيف", "اشتراك", "سنوي", "أخرى", "صغيرة", "autres", "maintenance", "contrat"),
            minDzd = 2000L,
            maxDzd = 12000L,
            subServices = listOf(
                SubServiceItem("pr_summer", "باقة تحضير الصيف (مكيفان + ثلاجة)", "Pack Été (2 Clims + Frigo)", 4500, 7000, "2 ساعة"),
                SubServiceItem("pr_annual", "عقد صيانة سنوي (4 زيارات شاملة)", "Contrat Annuel (4 visites)", 9000, 14000, "سنوي"),
                SubServiceItem("pr_washer", "تنظيف عميق ضد الكلس للغسالة", "Détartrage machine à laver", 2000, 3200, "45 دقيقة"),
                SubServiceItem("pr_winter", "فحص أمان الشتاء للسخانات والأفران", "Contrôle Hiver gaz", 2200, 3800, "50 دقيقة"),
                SubServiceItem("pr_dust", "إزالة الغبار الصحراوي عن المبادلات", "Dépoussiérage saharien", 2000, 3500, "45 دقيقة"),
                SubServiceItem("pr_audit", "تقرير كفاءة استهلاك الكهرباء", "Audit énergétique domicile", 1500, 3000, "45 دقيقة")
            )
        ),
        ServiceCategory(
            id = "heating",
            titleAr = "الأفران وسخانات الماء",
            titleFr = "Fours & Chauffe-eaux",
            descriptionAr = "ضبط شعلات الغاز بأمان، صيانة السخانات، ثيرموكوبل والمنظم",
            descriptionFr = "Réglage gaz sécurisé, chauffe-eau, thermocouple et allumage",
            keywords = listOf("سخان", "شوفو", "فرن", "كويزينيير", "غاز", "لهب", "شرارة", "chauffe-eau", "four"),
            minDzd = 1500L,
            maxDzd = 5500L,
            subServices = listOf(
                SubServiceItem("ht_clean", "تنظيف وتسليك سخان الماء والمبادل", "Détartrage chauffe-eau", 2000, 4000, "60 دقيقة"),
                SubServiceItem("ht_thermo", "تبديل الثيرموكوبل وحساس اللهب", "Thermocouple & sécurité gaz", 1800, 3500, "40 دقيقة"),
                SubServiceItem("ht_membrane", "تغيير ممبرانة وضبط ضغط الماء", "Membrane chauffe-bain", 1800, 3200, "45 دقيقة"),
                SubServiceItem("ht_oven", "تصليح الفرن الكهربائي والمروحة", "Four électrique & ventilateur", 2200, 5000, "60 دقيقة"),
                SubServiceItem("ht_ignite", "إصلاح الإشعال الذاتي (البيزو)", "Allumage piézo / bougies", 1500, 2800, "30 دقيقة"),
                SubServiceItem("ht_leak", "فحص مانع تسرب الغاز بالكاشف الرقمي", "Détection fuite gaz", 1500, 2500, "30 دقيقة")
            )
        ),
        ServiceCategory(
            id = "electric",
            titleAr = "الكهرباء المنزلية",
            titleFr = "Électricité Domestique",
            descriptionAr = "لوحات القواطع، فحص الماس الكهربائي، منظمات الجهد واستبدال الأسلاك",
            descriptionFr = "Tableaux disjoncteurs, court-circuit, stabilisateurs et câblage",
            keywords = listOf("كهرباء", "ماس", "قواطع", "ديجونكتور", "تريسيان", "جهد", "شرارة", "électricité", "disjoncteur"),
            minDzd = 1500L,
            maxDzd = 6500L,
            subServices = listOf(
                SubServiceItem("el_short", "تحديد وإصلاح الماس الكهربائي", "Recherche court-circuit", 2000, 5000, "60 دقيقة"),
                SubServiceItem("el_panel", "تحديث لوحة التوزيع والقواطع التفاضلية", "Tableau & différentiel", 2500, 6500, "90 دقيقة"),
                SubServiceItem("el_stab", "تركيب منظم الجهد للأجهزة الحساسة", "Régulateur de tension", 2000, 4500, "45 دقيقة"),
                SubServiceItem("el_acline", "سحب خط كهرباء مستقل للمكيف", "Ligne dédiée climatiseur", 2500, 5500, "60 دقيقة"),
                SubServiceItem("el_ground", "اختبار وتأريض الشبكة المنزلية", "Mise à la terre", 2000, 4500, "60 دقيقة"),
                SubServiceItem("el_outlets", "استبدال مآخذ الطاقة والمفاتيح", "Prises & interrupteurs", 1500, 3000, "40 دقيقة")
            )
        )
    )

    val brands = listOf("LG", "Samsung", "Condor", "Beko", "Brandt", "Iris", "Enie", "Géant", "Whirlpool", "Bosch", "Midea", "أخرى (إدخال يدوي)")
    val wilayas = listOf("37 - تندوف", "01 - أدرار", "08 - بشار", "52 - بني عباس")
    val tindoufCommunes = listOf("تندوف المركز", "حي القصابي", "حي النصر", "حي الرماضين", "حي موساني", "حي الأمير عبد القادر", "أم العسل")
    val timeSlots = listOf("08:00 - 10:00", "10:00 - 12:00", "14:00 - 16:00", "16:30 - 19:00")

    val errorCodes = listOf(
        ErrorCodeEntry("LG", "غسالة", "OE", "عطل في تصريف المياه أو انسداد الفلتر/المضخة", "نظف فلتر التصريف السفلي وتأكد من عدم التواء الخرطوم، أو اطلب فحص المضخة."),
        ErrorCodeEntry("LG", "غسالة", "LE", "حماية قفل المحرك بسبب ثقل الحمولة أو الحساس", "افصل الكهرباء 10 دقائق وخفف الملابس، وإذا تكرر يلزم فحص حساس الهول."),
        ErrorCodeEntry("LG", "مكيف", "CH05", "انقطاع اتصال بين الوحدة الداخلية والخارجية", "أعد تشغيل القاطع؛ قد يكون السلك تالفاً أو الكارت بحاجة لصيانة."),
        ErrorCodeEntry("Samsung", "غسالة", "4E / 4C", "مشكلة في إمداد وتدفق المياه للغسالة", "تأكد من فتح الحنفية ونظف مصفاة صمام الدخول."),
        ErrorCodeEntry("Samsung", "غسالة", "5E / 5C", "عدم تصريف المياه أو عطل بمضخة الصرف", "افحص خرطوم الصرف وفلتر المضخة."),
        ErrorCodeEntry("Samsung", "مكيف", "E1 01", "خطأ تواصل كارت الوحدة الداخلية والخارجية", "افصل التغذية 5 دقائق، وإلا تحتاج لفحص الكابلات والكارت."),
        ErrorCodeEntry("Condor", "مكيف", "E4", "ارتفاع حرارة المبخر أو نقص الفريون / اتساخ الفلتر", "نظف الفلاتر فوراً، وإذا استمر يجب قياس ضغط غاز التبريد."),
        ErrorCodeEntry("Condor", "مكيف", "E1", "خلل في حساس حرارة الغرفة الداخلي", "يلزم استبدال حساس النحاس/البلاستيك الداخلي."),
        ErrorCodeEntry("Condor", "ثلاجة", "E2", "عطل حساس إذابة الجليد بالمبخر", "افصل الثلاجة 12 ساعة كحل مؤقت واطلب تبديل الحساس."),
        ErrorCodeEntry("Beko", "غسالة", "H5", "خلل في مضخة التصريف أو انسدادها", "أفرغ الفلتر وتأكد من دوران ريشة المضخة."),
        ErrorCodeEntry("Beko", "غسالة", "E18", "عدم توازن الحمولة أثناء العصر السريع", "وزّع الغسيل بالتساوي داخل الحلة.")
    )

    val dailyTips = listOf(
        "الأحد: نظف فلاتر المكيف كل أسبوعين في مناخ تندوف الغباري لتخفيض فاتورة الكهرباء بنسبة 18%.",
        "الإثنين: اترك مسافة 10 سم خلف الثلاجة لتهوية المكثف وتجنب احتراق الضاغط في الصيف.",
        "الثلاثاء: استخدم منظم جهد كهربائي (Stabilisateur) لحماية بطاقات الإنفرتر الحساسة.",
        "الأربعاء: اترك باب الغسالة مفتوحاً 20 دقيقة بعد كل غسلة لمنع الروائح وتلف الجوان المطاطي.",
        "الخميس: افحص خرطوم الغاز وصمام السخان دورياً بالماء والصابون ولا تهمل رائحة الغاز أبداً.",
        "الجمعة: يوم راحة للوقاية — استخدم دورة غسيل ساخنة بخل الطعام مرة شهرياً لإزالة الكلس.",
        "السبت: اضبط المكيف على 24°م بدل 16°م للحفاظ على برودة مستقرة وعمر أطول للضاغط."
    )

    fun getTodayTip(): String {
        val day = Calendar.getInstance().get(Calendar.DAY_OF_WEEK) // 1=Sun..7=Sat
        return dailyTips.getOrElse((day - 1).coerceIn(0, dailyTips.lastIndex)) { dailyTips.first() }
    }

    val faqs = listOf(
        FaqItem("هل التشخيص والكشف مجاني داخل تندوف؟", "نعم! المعاينة الفنية والتشخيص داخل تندوف مجاني بالكامل (0 دج) مع تقديم تقييم واضح قبل أي إصلاح."),
        FaqItem("هل تقدمون ضماناً على الصيانة؟", "نعم! جميع أعمال الصيانة وقطع الغيار الأصلية مشمولة بضمان رسمي لمدة 30 يوماً من تاريخ الإنجاز مع فاتورة QR."),
        FaqItem("ما هي أوقات العمل وهل توجد خدمة طوارئ؟", "نعمل من السبت إلى الخميس من 08:00 إلى 19:00، والجمعة مغلق. خدمة الطوارئ للغاز والماس الكهربائي متاحة على مدار الساعة."),
        FaqItem("كيف أستخدم نقاط الولاء وكوبونات الخصم؟", "كل طلب مكتمل يمنحك 50 نقطة ولاء، وعند 3 و5 و10 و20 طلباً تحصل تلقائياً على كوبون هدية GIFTXXXX."),
        FaqItem("هل توفرون قطع الغيار الأصلية؟", "نعم، نحتفظ بمخزون لقطع الغيار الأصلية للماركات الشائعة مثل LG وSamsung وCondor وBeko وBrandt."),
        FaqItem("هل يمكن الحجز دون اتصال بالإنترنت؟", "نعم! يُحفظ طلبك محلياً بأمان وتتم مزامنته تلقائياً بمجرد عودة الاتصال."),
        FaqItem("ما هي البلديات التي تغطونها؟", "نغطي مدينة تندوف وكافة أحيائها (القصابي، النصر، الرماضين، موساني، أم العسل) بالإضافة للاستشارات للولايات المجاورة."),
        FaqItem("كيف يعمل ضمان الـ30 يوماً من التطبيق؟", "من تبويب طلباتي، يظهر عداد تنازلي للضمان على الطلب المكتمل مع زر مباشر لفتح طلب ضمان مرتبط بالطلب الأصلي.")
    )

    val videos = listOf(
        VideoLesson("طريقة تنظيف فلاتر المكيف السبليت في 5 دقائق", "04:30", "https://www.tiktok.com/@yacine.froid37"),
        VideoLesson("كيف تعرف نقص غاز المكيف قبل توقف التبريد", "06:15", "https://www.tiktok.com/@yacine.froid37"),
        VideoLesson("تنظيف فلتر مضخة الغسالة وحل مشكلة عدم التصريف", "05:00", "https://www.tiktok.com/@yacine.froid37"),
        VideoLesson("أفضل درجة حرارة للثلاجة والمكيف صيفاً في تندوف", "03:45", "https://www.tiktok.com/@yacine.froid37"),
        VideoLesson("نصائح أمان مهمة لسخانات الماء بالغاز", "05:20", "https://www.tiktok.com/@yacine.froid37"),
        VideoLesson("متى تحتاج إلى منظم جهد كهربائي؟", "04:10", "https://www.tiktok.com/@yacine.froid37")
    )

    val whatsappTemplates = listOf(
        WhatsAppTemplate("استفسار عن شحن غاز المكيف", "السلام عليكم ياسين، أريد الاستفسار عن تكلفة شحن غاز المكيف في تندوف وتوفر الموعد اليوم."),
        WhatsAppTemplate("عطل ثلاجة لا تبرد", "السلام عليكم، الثلاجة تعمل لكن لا تبرد في الجزء السفلي. الموديل: ... الموقع: تندوف."),
        WhatsAppTemplate("طلب غسيل وتعقيم مكيف", "مرحباً، أرغب في حجز غسيل شامل للمكيف قبل موجة الحر. حي ...، تندوف."),
        WhatsAppTemplate("استعجال غسالة متوقفة", "السلام عليكم، الغسالة متوقفة وفيها ماء لا يُصرّف (رمز عطل: ...). أحتاج فحصاً مستعجلاً."),
        WhatsAppTemplate("طلب اشتراك الصيانة السنوي", "مرحباً فريق YACINE LDF PRO، أود الاشتراك في باقة الصيانة الوقائية السنوية.")
    )

    val loyaltyLevels = listOf(
        LoyaltyLevel("برونزي", 0, "🥉", "ترحيب وخصم 10% أولى"),
        LoyaltyLevel("فضي", 3, "🥈", "أولوية في المواعيد + كوبون هدية"),
        LoyaltyLevel("ذهبي", 6, "🥇", "فحص مجاني + خصم 15%"),
        LoyaltyLevel("بلاتيني", 11, "💎", "أولوية قصوى للطوارئ + خصم 20%"),
        LoyaltyLevel("ماسي VIP", 20, "👑", "رعاية VIP شاملة وعروض حصرية")
    )

    val badges = listOf(
        BadgeItem("b1", "أول خطوة", "أول طلب صيانة مسجل", 1),
        BadgeItem("b2", "عميل وفي", "إكمال 3 طلبات صيانة", 3),
        BadgeItem("b3", "صديق البيئة", "تنظيف وقائي للمكيف", 2),
        BadgeItem("b4", "نجم تندوف", "إكمال 5 طلبات صيانة", 5),
        BadgeItem("b5", "سفير ياسين", "مشاركة التطبيق مع صديق", 1),
        BadgeItem("b6", "حارس الأجهزة", "تسجيل جهازين في السجل", 2),
        BadgeItem("b7", "بطل الجودة", "كتابة تقييم بعد الصيانة", 1),
        BadgeItem("b8", "نخبة الذهبي", "الوصول إلى 10 طلبات", 10),
        BadgeItem("b9", "عضو بلاتيني", "الوصول إلى 15 طلباً", 15),
        BadgeItem("b10", "الأسطورة الماسية", "إكمال 20 طلباً بنجاح", 20)
    )

    fun loyaltyLevelForOrders(completedOrders: Int): LoyaltyLevel {
        return loyaltyLevels.lastOrNull { completedOrders >= it.minOrders } ?: loyaltyLevels.first()
    }

    fun giftCodeForMilestone(completedOrders: Int): String? {
        return when {
            completedOrders >= 20 -> "GIFT2020"
            completedOrders >= 10 -> "GIFT1010"
            completedOrders >= 5 -> "GIFT5050"
            completedOrders >= 3 -> "GIFT3030"
            else -> null
        }
    }

    fun evaluateCoupon(code: String): Pair<Int, String>? {
        val norm = code.trim().uppercase()
        return when {
            norm == "YACINE10" -> 10 to "خصم 10% ترحيبي على اليد العاملة"
            norm == "WELCOME15" -> 15 to "خصم 15% للعملاء الجدد"
            norm == "WINTER20" -> 20 to "خصم 20% على صيانة التدفئة والأجهزة"
            norm.startsWith("GIFT") && norm.length >= 6 -> 15 to "كوبون هدية تلقائي (خصم 15%)"
            else -> null
        }
    }

    fun isWorkingHoursNow(calendar: Calendar = Calendar.getInstance()): Boolean {
        val day = calendar.get(Calendar.DAY_OF_WEEK)
        if (day == Calendar.FRIDAY) return false
        val hour = calendar.get(Calendar.HOUR_OF_DAY)
        return hour in 8..18
    }

    /** Approximate Sonelgaz 2026 residential kWh calculation in DZD */
    fun estimateMonthlyElectricityDzd(watts: Int, hoursPerDay: Double): Pair<Double, Double> {
        val kwhPerMonth = (watts * hoursPerDay * 30.0) / 1000.0
        val tariffAvg = 4.6 // DZD per kWh tier avg
        return kwhPerMonth to (kwhPerMonth * tariffAvg)
    }

    fun estimateDeviceRemainingYears(deviceType: String, purchaseYear: Int, regularMaintenance: Boolean): Int {
        val baseLife = when {
            deviceType.contains("مكيف") -> 11
            deviceType.contains("ثلاجة") -> 13
            deviceType.contains("غسالة") -> 9
            else -> 10
        }
        val bonus = if (regularMaintenance) 3 else 0
        val age = (Calendar.getInstance().get(Calendar.YEAR) - purchaseYear).coerceAtLeast(0)
        return (baseLife + bonus - age).coerceAtLeast(1)
    }

    fun localSymptomDiagnosis(deviceType: String, symptomText: String): String {
        val text = symptomText.lowercase()
        return when {
            text.contains("غاز") || text.contains("حرق") || text.contains("دخان") || text.contains("شرارة") ->
                "⚠️ تنبيه سلامة فوري: أغلق صمام الغاز أو القاطع الرئيسي فوراً ولا تشغل أي مفتاح كهربائي. تواصل مع ياسين عبر زر الطوارئ (0669311364)."
            deviceType.contains("مكيف") && (text.contains("لا يبرد") || text.contains("ساخن") || text.contains("ثلج")) ->
                "تشخيص أولي للمكيف: غالباً السبب اتساخ الفلاتر/المبخر أو نقص في غاز R410A/R32 أو ضعف كاباسيتور الضاغط. يُنصح بتنظيف الفلتر أولاً ثم طلب فحص الضغط."
            deviceType.contains("ثلاجة") && (text.contains("تجميد") || text.contains("لا تبرد") || text.contains("ثلج")) ->
                "تشخيص أولي للثلاجة: في ثلاجات No-Frost يكون السبب عادة تعطل سخان الذوبان أو حساس الثيرموفوز أو المروحة الداخلية، ما يمنع وصول الهواء البارد للأسفل."
            deviceType.contains("غسالة") && (text.contains("ماء") || text.contains("تصريف") || text.contains("oe") || text.contains("5e")) ->
                "تشخيص أولي للغسالة: انسداد في فلتر المضخة السفلي أو تلف مضخة التصريف. افحص الفلتر الأمامي السفلي بعد فصل الكهرباء."
            else ->
                "تشخيص أولي ($deviceType): يُنصح بفصل الجهاز 10 دقائق وفحص مأخذ الكهرباء. لنتيجة أدق مع شرح خطوة بخطوة، اضغط (تحليل ذكي عبر Gemini AI) أو أرفق صورة العطل."
        }
    }
}
