package com.abutaha.sweets.data

import com.abutaha.sweets.R
import com.abutaha.sweets.model.*

object SampleData {

    val weightOptions = listOf(
        WeightOption("1kg", "1 كجم", "1 Kg", 1.0),
        WeightOption("1.5kg", "1.5 كجم", "1.5 Kg", 1.5),
        WeightOption("2kg", "2 كجم", "2 Kg", 2.0),
        WeightOption("3kg", "3 كجم", "3 Kg", 3.0)
    )

    val products = listOf(
        Product(
            id = "prod_kunafa_nablusi",
            nameAr = "كنافة نابلسية",
            nameEn = "Nablus Kunafa",
            descriptionAr = "كنافة أصلية محضرة بأجود المكونات والجبن النابلسي المذاب مع السمن البلدي ورشة المكسرات الطبيعية.",
            descriptionEn = "Authentic Nablus kunafa prepared with premium ingredients, melted cheese, pure ghee and natural nuts.",
            basePrice = 320.0,
            originalPrice = 360.0,
            rating = 4.9,
            reviewsCount = 1248,
            imageRes = R.drawable.img_prod_kunafa,
            category = Category.KUNAFA,
            isBestSeller = true,
            isFavorite = true
        ),
        Product(
            id = "prod_basbousa_luxury",
            nameAr = "بسبوسة فاخرة",
            nameEn = "Luxury Basbousa",
            descriptionAr = "بسبوسة مرملة غنية بالسمن البلدي واللوز المحمص مع شربات خفيف متوازن.",
            descriptionEn = "Golden granulated basbousa rich with baladi ghee and roasted almonds.",
            basePrice = 320.0,
            rating = 4.8,
            reviewsCount = 980,
            imageRes = R.drawable.img_prod_basbousa,
            category = Category.BASBOUSA,
            isBestSeller = true,
            isFavorite = false
        ),
        Product(
            id = "prod_baklava_mixed",
            nameAr = "بقلاوة مشكلة",
            nameEn = "Assorted Baklava",
            descriptionAr = "رقائق هشة مقرمشة محشوة بأفخر أنواع الفستق الحلبي والجوز المتبل بماء الزهر.",
            descriptionEn = "Crispy golden layers filled with premium Aleppo pistachios and walnuts.",
            basePrice = 480.0,
            originalPrice = 520.0,
            rating = 4.9,
            reviewsCount = 1430,
            imageRes = R.drawable.img_prod_baklava,
            category = Category.BAKLAVA,
            isBestSeller = true,
            isFavorite = true
        ),
        Product(
            id = "prod_basbousa_cream",
            nameAr = "بسبوسة بالقشطة",
            nameEn = "Basbousa with Cream",
            descriptionAr = "طبقات بسبوسة ذهبية هشة محشوة بقشطة طازجة بلدي خفيفة مع رشة فستق حلبي.",
            descriptionEn = "Delicious basbousa layers generously filled with fresh baladi clotted cream.",
            basePrice = 270.0,
            rating = 4.7,
            reviewsCount = 612,
            imageRes = R.drawable.img_basbousa_cream,
            category = Category.BASBOUSA,
            isBestSeller = false,
            isFavorite = false
        ),
        Product(
            id = "prod_chocolate_torte",
            nameAr = "تورتة شوكولاتة ملوكية",
            nameEn = "Royal Chocolate Cake",
            descriptionAr = "تورتة شوكولاتة بلجيكية داكنة فاخرة مع حشوة الكريمة والفواكه الاستوائية الطازجة.",
            descriptionEn = "Decadent Belgian chocolate cake layered with rich ganache and berries.",
            basePrice = 420.0,
            rating = 4.9,
            reviewsCount = 420,
            imageRes = R.drawable.img_cat_torte,
            category = Category.TORTE,
            isBestSeller = false,
            isFavorite = false
        ),
        Product(
            id = "prod_oriental_mix",
            nameAr = "تشكيلة أصالة الشرقية",
            nameEn = "Oriental Specialty Assortment",
            descriptionAr = "تشكيلة مشكلة متكاملة من كول وشكر وأصابع زنود الست وميني بقلاوة بالفستق.",
            descriptionEn = "A signature collection of mini baklava rolls and Syrian delights.",
            basePrice = 550.0,
            rating = 4.8,
            reviewsCount = 310,
            imageRes = R.drawable.img_cat_other,
            category = Category.OTHER,
            isBestSeller = false,
            isFavorite = false
        )
    )

    val branches = listOf(
        Branch(
            id = "branch_giza",
            nameAr = "فرع ميدان الجيزة",
            nameEn = "Giza Square Branch",
            cityAr = "الجيزة",
            cityEn = "Giza",
            addressAr = "ميدان الجيزة - أمام محطة مترو الجيزة",
            addressEn = "Giza Square - In front of Giza Metro Station",
            workingHoursAr = "يومياً من 9:00 ص حتى 1:00 ص",
            workingHoursEn = "Daily from 9:00 AM to 1:00 AM",
            phone = "+20 100 741 9344",
            imageRes = R.drawable.img_branch_giza
        ),
        Branch(
            id = "branch_dokki",
            nameAr = "فرع الدقي",
            nameEn = "Dokki Branch",
            cityAr = "الجيزة",
            cityEn = "Giza",
            addressAr = "شارع التحرير - الدقي، بجوار بنك مصر",
            addressEn = "El Tahrir St. - Dokki, next to Banque Misr",
            workingHoursAr = "يومياً من 9:30 ص حتى 12:30 ص",
            workingHoursEn = "Daily from 9:30 AM to 12:30 AM",
            phone = "+20 101 234 5678",
            imageRes = R.drawable.img_branch_dokki
        ),
        Branch(
            id = "branch_october",
            nameAr = "فرع 6 أكتوبر",
            nameEn = "6th of October Branch",
            cityAr = "القاهرة",
            cityEn = "Cairo",
            addressAr = "الحي الأول - محور الكفراوي، مول العرب بوابة 4",
            addressEn = "1st District - Mall of Arabia Gate 4",
            workingHoursAr = "يومياً من 10:00 ص حتى 1:30 ص",
            workingHoursEn = "Daily from 10:00 AM to 1:30 AM",
            phone = "+20 102 987 6543",
            imageRes = R.drawable.img_branch_october
        )
    )

    val offers = listOf(
        Offer(
            id = "offer_family",
            titleAr = "عرض العائلة الفاخر",
            titleEn = "Luxury Family Bundle",
            descriptionAr = "3 كجم حلويات مشكلة (كنافة، بقلاوة، بسبوسة بالسمن البلدي)",
            descriptionEn = "3 Kg assorted desserts (Kunafa, Baklava, Basbousa)",
            currentPrice = 1200.0,
            oldPrice = 1440.0,
            discountPercent = 17,
            imageRes = R.drawable.img_prod_baklava,
            tagAr = "وفر 240 ج.م"
        ),
        Offer(
            id = "offer_kunafa",
            titleAr = "عرض ملوك الكنافة",
            titleEn = "Kunafa Kings Bundle",
            descriptionAr = "2 كجم كنافة نابلسية بالجبن الفاخر مع عبوة فستق حلبي إضافية مجاناً",
            descriptionEn = "2 Kg Nablus kunafa with free extra pistachios",
            currentPrice = 620.0,
            oldPrice = 700.0,
            discountPercent = 11,
            imageRes = R.drawable.img_prod_kunafa,
            tagAr = "الأكثر طلباً"
        ),
        Offer(
            id = "offer_baklava",
            titleAr = "عرض البقلاوة الشامية",
            titleEn = "Damascene Baklava Special",
            descriptionAr = "1 كجم بقلاوة مشكلة بالفستق الحلبي والكاجو الفاخر",
            descriptionEn = "1 Kg premium assorted baklava with nuts",
            currentPrice = 480.0,
            oldPrice = 560.0,
            discountPercent = 14,
            imageRes = R.drawable.img_prod_baklava,
            tagAr = "لفترة محدودة"
        )
    )

    val initialOrders = listOf(
        Order(
            id = "ord_1",
            orderNumber = "#12584",
            dateFormatted = "09 نوفمبر 2026",
            timeFormatted = "12:30 م",
            itemsSummaryAr = "كنافة نابلسية (1 كجم) + بقلاوة مشكلة",
            itemsCount = 3,
            totalAmount = 800.0,
            status = OrderStatus.PREPARING,
            deliveryAddress = "الجيزة - ميدان الجيزة، شارع جامعة الدول العربية، عمارة 15",
            trackingSteps = listOf(
                TrackingStep("تم استلام الطلب", "Order Received", "12:15 م", isCompleted = true, isCurrent = false),
                TrackingStep("قيد التجهيز", "In Preparation", "12:30 م", isCompleted = true, isCurrent = true),
                TrackingStep("قيد التوصيل", "Out for Delivery", "متوقع 01:10 م", isCompleted = false, isCurrent = false),
                TrackingStep("تم التسليم", "Delivered", "متوقع 01:30 م", isCompleted = false, isCurrent = false)
            )
        ),
        Order(
            id = "ord_2",
            orderNumber = "#12583",
            dateFormatted = "09 نوفمبر 2026",
            timeFormatted = "10:15 ص",
            itemsSummaryAr = "كنافة نابلسية (2 كجم) + بسبوسة فاخرة",
            itemsCount = 4,
            totalAmount = 1200.0,
            status = OrderStatus.PENDING,
            deliveryAddress = "الدقي - شارع مصدق، عمارة 4، الدور الثالث",
            trackingSteps = listOf(
                TrackingStep("تم استلام الطلب", "Order Received", "10:15 ص", isCompleted = true, isCurrent = true),
                TrackingStep("قيد التجهيز", "In Preparation", "--:--", isCompleted = false, isCurrent = false),
                TrackingStep("قيد التوصيل", "Out for Delivery", "--:--", isCompleted = false, isCurrent = false),
                TrackingStep("تم التسليم", "Delivered", "--:--", isCompleted = false, isCurrent = false)
            )
        ),
        Order(
            id = "ord_3",
            orderNumber = "#12276",
            dateFormatted = "06 نوفمبر 2026",
            timeFormatted = "05:40 م",
            itemsSummaryAr = "بقلاوة مشكلة (1 كجم)",
            itemsCount = 2,
            totalAmount = 620.0,
            status = OrderStatus.COMPLETED,
            deliveryAddress = "المهندسين - شارع سوريا",
            trackingSteps = listOf(
                TrackingStep("تم استلام الطلب", "Order Received", "05:00 م", isCompleted = true, isCurrent = false),
                TrackingStep("قيد التجهيز", "In Preparation", "05:15 م", isCompleted = true, isCurrent = false),
                TrackingStep("قيد التوصيل", "Out for Delivery", "05:35 م", isCompleted = true, isCurrent = false),
                TrackingStep("تم التسليم", "Delivered", "06:10 م", isCompleted = true, isCurrent = true)
            )
        ),
        Order(
            id = "ord_4",
            orderNumber = "#12190",
            dateFormatted = "02 نوفمبر 2026",
            timeFormatted = "11:20 ص",
            itemsSummaryAr = "بسبوسة بالقشطة + تورتة شوكولاتة",
            itemsCount = 3,
            totalAmount = 950.0,
            status = OrderStatus.COMPLETED,
            deliveryAddress = "6 أكتوبر - الحي المتميز",
            trackingSteps = listOf(
                TrackingStep("تم استلام الطلب", "Order Received", "11:00 ص", isCompleted = true, isCurrent = false),
                TrackingStep("قيد التجهيز", "In Preparation", "11:15 ص", isCompleted = true, isCurrent = false),
                TrackingStep("قيد التوصيل", "Out for Delivery", "11:45 ص", isCompleted = true, isCurrent = false),
                TrackingStep("تم التسليم", "Delivered", "12:15 م", isCompleted = true, isCurrent = true)
            )
        )
    )
}

