package com.example.data

import com.example.models.OfferDeal
import com.example.models.Product
import com.example.models.ProductCategory
import com.example.models.PromoCode
import com.example.models.StoreInfo

object SeedCatalog {

    val demoStores: List<StoreInfo> = listOf(
        StoreInfo(
            id = "store_mysuru",
            name = "QuickMart Supermarket",
            location = "Gokulam, Mysuru, Karnataka",
            status = "Demo Store • Smart Scales & Exit QR Online",
            isDemoStore = true,
            posAdapterName = "QuickBridge POS Sync v1.2 (Mysuru Pilot)"
        ),
        StoreInfo(
            id = "store_mangaluru",
            name = "QuickMart Coastal Hub",
            location = "Bejai, Mangaluru, Karnataka",
            status = "Demo Store • Express Checkout Active",
            isDemoStore = true,
            posAdapterName = "QuickBridge POS Sync v1.2 (Coastal)"
        ),
        StoreInfo(
            id = "store_bengaluru",
            name = "Namma Fresh Mart",
            location = "Indiranagar, Bengaluru, Karnataka",
            status = "Demo Store • Pilot Partner Simulation",
            isDemoStore = true,
            posAdapterName = "QuickBridge POS Sync v1.2 (Metro)"
        )
    )

    val promoCodes: List<PromoCode> = listOf(
        PromoCode(
            code = "MYSURU10",
            title = "10% Off Mysuru Launch",
            titleKn = "ಮೈಸೂರು ಲಾಂಚ್ 10% ರಿಯಾಯಿತಿ",
            description = "10% instant demo savings (up to ₹100) on orders ₹300+",
            minSubtotalInr = 300.0,
            flatDiscountInr = 0.0,
            percentDiscount = 10.0,
            maxDiscountInr = 100.0
        ),
        PromoCode(
            code = "QUICK50",
            title = "Extra ₹50 Smart Bonus",
            titleKn = "ಹೆಚ್ಚುವರಿ ₹50 ಸ್ಮಾರ್ಟ್ ಬೋನಸ್",
            description = "Flat ₹50 extra demo discount on carts ₹500+",
            minSubtotalInr = 500.0,
            flatDiscountInr = 50.0,
            percentDiscount = 0.0,
            maxDiscountInr = 50.0
        ),
        PromoCode(
            code = "FRESH20",
            title = "₹20 Fresh Basket Boost",
            titleKn = "₹20 ತಾಜಾ ಬುಟ್ಟಿ ರಿಯಾಯಿತಿ",
            description = "₹20 off on orders ₹150+ including produce & staples",
            minSubtotalInr = 150.0,
            flatDiscountInr = 20.0,
            percentDiscount = 0.0,
            maxDiscountInr = 20.0
        )
    )

    val storesById: Map<String, StoreInfo> by lazy {
        demoStores.associateBy { it.id }
    }

    val promoCodesByCode: Map<String, PromoCode> by lazy {
        promoCodes.associateBy { it.code.uppercase() }
    }

    val featuredOffers: List<OfferDeal> = listOf(
        OfferDeal(
            id = "offer_mysuru10",
            title = "10% Off with MYSURU10",
            subtitle = "Tap to apply on carts ₹300+ (up to ₹100 savings)",
            badge = "PROMO • MYSURU10",
            promoCode = "MYSURU10",
            minOrderInr = 300.0,
            discountAmountInr = 100.0
        ),
        OfferDeal(
            id = "offer_quick50",
            title = "Extra ₹50 Off • QUICK50",
            subtitle = "Stacks on Smart Basket orders ₹500 or more",
            badge = "PROMO • QUICK50",
            promoCode = "QUICK50",
            minOrderInr = 500.0,
            discountAmountInr = 50.0
        ),
        OfferDeal(
            id = "offer_fresh20",
            title = "₹20 Off • FRESH20",
            subtitle = "Quick ₹20 bonus on daily baskets ₹150+",
            badge = "PROMO • FRESH20",
            promoCode = "FRESH20",
            minOrderInr = 150.0,
            discountAmountInr = 20.0
        )
    )

    // 34 realistic Indian supermarket products across all 10 categories with English + Kannada metadata
    val products: List<Product> = listOf(
        // 1. Fruits and Vegetables (Loose & Packaged)
        Product(
            id = "p_onion",
            name = "Fresh Red Onions (Loose)",
            nameKn = "ತಾಜಾ ಕೆಂಪು ಈರುಳ್ಳಿ (ಬಿಡಿ)",
            brand = "Mysuru Farm Direct",
            barcode = "2000100000018",
            category = ProductCategory.FRUITS_VEGETABLES,
            unit = "1 kg (Loose)",
            priceInr = 42.0,
            mrpInr = 48.0,
            stock = 120,
            description = "Crisp, locally sourced Nashik/Karnataka red onions sold by simulated digital scale weight.",
            descriptionKn = "ಸ್ಥಳೀಯವಾಗಿ ಬೆಳೆದ ತಾಜಾ ಕೆಂಪು ಈರುಳ್ಳಿ, ಸ್ಮಾರ್ಟ್ ತೂಕ ಯಂತ್ರದಿಂದ ಅಳೆಯಲಾಗುತ್ತದೆ.",
            isLooseGrocery = true,
            isPopular = true
        ),
        Product(
            id = "p_tomato",
            name = "Nati Farm Tomatoes (Loose)",
            nameKn = "ನಾಟಿ ಫಾರ್ಮ್ ಟೊಮೇಟೊ (ಬಿಡಿ)",
            brand = "Mysuru Farm Direct",
            barcode = "2000100000025",
            category = ProductCategory.FRUITS_VEGETABLES,
            unit = "1 kg (Loose)",
            priceInr = 38.0,
            mrpInr = 45.0,
            stock = 95,
            description = "Fresh vine-ripened Nati tomatoes ideal for daily sambar and curries.",
            descriptionKn = "ಸಾಂಬಾರ್ ಮತ್ತು ದೈನಂದಿನ ಅಡುಗೆಗೆ ಸೂಕ್ತವಾದ ತಾಜಾ ನಾಟಿ ಟೊಮೇಟೊ.",
            isLooseGrocery = true,
            isRecommended = true
        ),
        Product(
            id = "p_potato",
            name = "Hassan Potatoes (Loose)",
            nameKn = "ಹಾಸನ ಆಲೂಗಡ್ಡೆ (ಬಿಡಿ)",
            brand = "Farm Harvest",
            barcode = "2000100000032",
            category = ProductCategory.FRUITS_VEGETABLES,
            unit = "1 kg (Loose)",
            priceInr = 36.0,
            mrpInr = 40.0,
            stock = 140,
            description = "Clean, medium-sized potatoes weighed via store smart scale.",
            descriptionKn = "ಶುದ್ಧ, ಮಧ್ಯಮ ಗಾತ್ರದ ಹಾಸನ ಆಲೂಗಡ್ಡೆಗಳು.",
            isLooseGrocery = true
        ),
        Product(
            id = "p_banana",
            name = "Yelakki Bananas (Loose)",
            nameKn = "ಏಲಕ್ಕಿ ಬಾಳೆಹಣ್ಣು (ಬಿಡಿ)",
            brand = "Nanjangud Orchards",
            barcode = "2000100000049",
            category = ProductCategory.FRUITS_VEGETABLES,
            unit = "1 kg (Loose)",
            priceInr = 78.0,
            mrpInr = 85.0,
            stock = 60,
            description = "Sweet Karnataka Yelakki bananas rich in potassium.",
            descriptionKn = "ಸಿಹಿಯಾದ ಕರ್ನಾಟಕದ ಏಲಕ್ಕಿ ಬಾಳೆಹಣ್ಣು.",
            isLooseGrocery = true,
            isRecommended = true
        ),

        // 2. Dairy Products
        Product(
            id = "p_amul_milk",
            name = "Amul Taaza Toned Milk",
            nameKn = "ಅಮುಲ್ ತಾಜಾ ಟೋನ್ಡ್ ಹಾಲು",
            brand = "Amul",
            barcode = "8901262010016",
            category = ProductCategory.DAIRY,
            unit = "500 ml",
            priceInr = 34.0,
            mrpInr = 34.0,
            stock = 85,
            description = "Fresh pasteurised toned milk pouch (500 ml) for everyday tea, coffee, and curd.",
            descriptionKn = "ದೈನಂದಿನ ಚಹಾ, ಕಾಫಿ ಮತ್ತು ಮೊಸರಿಗೆ ತಾಜಾ ಟೋನ್ಡ್ ಹಾಲು (500 ml).",
            isPopular = true
        ),
        Product(
            id = "p_nandini_curd",
            name = "Nandini Curd Cup",
            nameKn = "ನಂದಿನಿ ಮೊಸರು ಕಪ್",
            brand = "Nandini (KMF)",
            barcode = "8904008100123",
            category = ProductCategory.DAIRY,
            unit = "400 g",
            priceInr = 32.0,
            mrpInr = 35.0,
            stock = 64,
            description = "Thick, probiotic Karnataka dairy curd made from pure milk.",
            descriptionKn = "ಶುದ್ಧ ಹಾಲಿನಿಂದ ತಯಾರಿಸಿದ ಗಟ್ಟಿಯಾದ ನಂದಿನಿ ಮೊಸರು.",
            isRecommended = true
        ),
        Product(
            id = "p_amul_butter",
            name = "Amul Pasteurised Butter",
            nameKn = "ಅಮುಲ್ ಬೆಣ್ಣೆ",
            brand = "Amul",
            barcode = "8901262011020",
            category = ProductCategory.DAIRY,
            unit = "100 g",
            priceInr = 60.0,
            mrpInr = 62.0,
            stock = 50,
            description = "Classic salted table butter.",
            descriptionKn = "ಉಪ್ಪು ಸೇರಿಸಿದ ರುಚಿಕರ ಅಮುಲ್ ಬೆಣ್ಣೆ.",
            isPopular = true
        ),
        Product(
            id = "p_eggs",
            name = "Farm Fresh Eggs (6 Pack)",
            nameKn = "ಫಾರ್ಮ್ ತಾಜಾ ಮೊಟ್ಟೆಗಳು (6 ಪ್ಯಾಕ್)",
            brand = "Suguna Fresh",
            barcode = "8906001234015",
            category = ProductCategory.DAIRY,
            unit = "6 pcs pack",
            priceInr = 75.0,
            mrpInr = 80.0,
            stock = 42,
            description = "Hygienically packed protein-rich table eggs (6 count).",
            descriptionKn = "ಸ್ವಚ್ಛವಾಗಿ ಪ್ಯಾಕ್ ಮಾಡಿದ ಪ್ರೋಟೀನ್‌ಯುಕ್ತ 6 ಮೊಟ್ಟೆಗಳು."
        ),

        // 3. Rice and Grains
        Product(
            id = "p_atta",
            name = "Aashirvaad Whole Wheat Atta",
            nameKn = "ಆಶೀರ್ವಾದ್ ಗೋಧಿ ಹಿಟ್ಟು",
            brand = "Aashirvaad",
            barcode = "8901725121105",
            category = ProductCategory.RICE_GRAINS,
            unit = "5 kg",
            priceInr = 280.0,
            mrpInr = 310.0,
            stock = 40,
            description = "100% MP Sharbati whole wheat chakki atta for soft rotis.",
            descriptionKn = "ಮೃದುವಾದ ಚಪಾತಿಗಳಿಗೆ 100% ಶುದ್ಧ ಗೋಧಿ ಹಿಟ್ಟು (5 ಕೆಜಿ).",
            isPopular = true
        ),
        Product(
            id = "p_rice_pack",
            name = "Sona Masoori Steam Rice",
            nameKn = "ಸೋನಾ ಮಸೂರಿ ಸ್ಟೀಮ್ ಅಕ್ಕಿ",
            brand = "Royal Harvest",
            barcode = "8904043900114",
            category = ProductCategory.RICE_GRAINS,
            unit = "1 kg",
            priceInr = 65.0,
            mrpInr = 72.0,
            stock = 90,
            description = "Aged lightweight Karnataka Sona Masoori rice.",
            descriptionKn = "ಹಳೆಯ ಕರ್ನಾಟಕದ ಸೋನಾ ಮಸೂರಿ ಅಕ್ಕಿ (1 ಕೆಜಿ ಪ್ಯಾಕ್).",
            isPopular = true
        ),
        Product(
            id = "p_rice_loose",
            name = "Mysore Sona Masoori Rice (Loose)",
            nameKn = "ಮೈಸೂರು ಸೋನಾ ಮಸೂರಿ ಅಕ್ಕಿ (ಬಿಡಿ)",
            brand = "QuickMart Bulk",
            barcode = "2000100000056",
            category = ProductCategory.RICE_GRAINS,
            unit = "1 kg (Loose)",
            priceInr = 65.0,
            mrpInr = 72.0,
            stock = 250,
            description = "Loose premium Sona Masoori rice weighed accurately via digital scale.",
            descriptionKn = "ಡಿಜಿಟಲ್ ತೂಕ ಯಂತ್ರದಿಂದ ನಿಖರವಾಗಿ ಅಳೆಯುವ ಮೈಸೂರು ಸೋನಾ ಮಸೂರಿ ಅಕ್ಕಿ.",
            isLooseGrocery = true,
            isRecommended = true
        ),
        Product(
            id = "p_wheat_loose",
            name = "Whole Wheat Grains (Loose)",
            nameKn = "ಸಂಪೂರ್ಣ ಗೋಧಿ ಕಾಳುಗಳು (ಬಿಡಿ)",
            brand = "QuickMart Bulk",
            barcode = "2000100000063",
            category = ProductCategory.RICE_GRAINS,
            unit = "1 kg (Loose)",
            priceInr = 44.0,
            mrpInr = 50.0,
            stock = 180,
            description = "Cleaned whole wheat grains ready for custom milling.",
            descriptionKn = "ಹಿಟ್ಟು ಬೀಸಲು ಸಿದ್ಧವಾಗಿರುವ ಶುದ್ಧ ಗೋಧಿ ಕಾಳುಗಳು.",
            isLooseGrocery = true
        ),

        // 4. Pulses
        Product(
            id = "p_toor_dal",
            name = "Tata Sampann Toor Dal",
            nameKn = "ಟಾಟಾ ಸಂಪನ್ನ್ ತೊಗರಿ ಬೇಳೆ",
            brand = "Tata Sampann",
            barcode = "8904043901029",
            category = ProductCategory.PULSES,
            unit = "1 kg",
            priceInr = 160.0,
            mrpInr = 179.0,
            stock = 55,
            description = "Unpolished protein-rich arhar/toor dal.",
            descriptionKn = "ಪಾಲಿಶ್ ಮಾಡದ ಪ್ರೋಟೀನ್‌ಯುಕ್ತ ತೊಗರಿ ಬೇಳೆ (1 ಕೆಜಿ).",
            isPopular = true
        ),
        Product(
            id = "p_toor_loose",
            name = "Toor Dal Premium (Loose)",
            nameKn = "ಪ್ರೀಮಿಯಂ ತೊಗರಿ ಬೇಳೆ (ಬಿಡಿ)",
            brand = "QuickMart Bulk",
            barcode = "2000100000070",
            category = ProductCategory.PULSES,
            unit = "1 kg (Loose)",
            priceInr = 152.0,
            mrpInr = 170.0,
            stock = 140,
            description = "Farm-cleaned loose toor dal sold by exact weight.",
            descriptionKn = "ನಿಖರ ತೂಕದ ಪ್ರಕಾರ ಮಾರಾಟವಾಗುವ ಶುದ್ಧ ತೊಗರಿ ಬೇಳೆ.",
            isLooseGrocery = true
        ),
        Product(
            id = "p_green_gram",
            name = "Green Gram / Moong Whole (Loose)",
            nameKn = "ಹೆಸರು ಕಾಳು (ಬಿಡಿ)",
            brand = "QuickMart Bulk",
            barcode = "2000100000087",
            category = ProductCategory.PULSES,
            unit = "1 kg (Loose)",
            priceInr = 128.0,
            mrpInr = 142.0,
            stock = 100,
            description = "Nutritious whole green gram ideal for sprouts and dosa.",
            descriptionKn = "ಮೊಳಕೆ ಕಾಳು ಮತ್ತು ಪೆಸರಟ್ಟು ದೋಸೆಗೆ ಸೂಕ್ತವಾದ ಹೆಸರು ಕಾಳು.",
            isLooseGrocery = true
        ),
        Product(
            id = "p_sugar_loose",
            name = "Refined White Sugar (Loose)",
            nameKn = "ಬಿಳಿ ಸಕ್ಕರೆ (ಬಿಡಿ)",
            brand = "QuickMart Bulk",
            barcode = "2000100000094",
            category = ProductCategory.PULSES,
            unit = "1 kg (Loose)",
            priceInr = 48.0,
            mrpInr = 54.0,
            stock = 200,
            description = "Fine crystal cane sugar weighed directly on smart grocery scales.",
            descriptionKn = "ಸ್ಮಾರ್ಟ್ ತೂಕ ಯಂತ್ರದಿಂದ ಅಳೆಯಲಾಗುವ ಶುದ್ಧ ಬಿಳಿ ಸಕ್ಕರೆ.",
            isLooseGrocery = true,
            isRecommended = true
        ),

        // 5. Snacks
        Product(
            id = "p_biscuits",
            name = "Britannia Good Day Cashew",
            nameKn = "ಬ್ರಿಟಾನಿಯಾ ಗುಡ್ ಡೇ ಗೋಡಂಬಿ ಬಿಸ್ಕೆಟ್",
            brand = "Britannia",
            barcode = "8901063010017",
            category = ProductCategory.SNACKS,
            unit = "200 g",
            priceInr = 30.0,
            mrpInr = 35.0,
            stock = 110,
            description = "Crisp butter-cashew cookies perfect with evening chai.",
            descriptionKn = "ಸಂಜೆಯ ಚಹಾದೊಂದಿಗೆ ಗರಿಗರಿಯಾದ ಬೆಣ್ಣೆ-ಗೋಡಂಬಿ ಬಿಸ್ಕೆಟ್.",
            isPopular = true
        ),
        Product(
            id = "p_maggi",
            name = "Maggi 2-Minute Masala Noodles",
            nameKn = "ಮ್ಯಾಗಿ ಮಸಾಲಾ ನೂಡಲ್ಸ್ (4-ಪ್ಯಾಕ್)",
            brand = "Nestlé",
            barcode = "8901058000109",
            category = ProductCategory.SNACKS,
            unit = "280 g (4-Pack)",
            priceInr = 58.0,
            mrpInr = 60.0,
            stock = 90,
            description = "India's favourite masala instant noodles 4-pack.",
            descriptionKn = "ಭಾರತದ ನೆಚ್ಚಿನ ಮಸಾಲಾ ಇನ್‌ಸ್ಟಂಟ್ ನೂಡಲ್ಸ್ 4-ಪ್ಯಾಕ್.",
            isPopular = true
        ),
        Product(
            id = "p_lays",
            name = "Lay's India's Magic Masala",
            nameKn = "ಲೇಸ್ ಮ್ಯಾಜಿಕ್ ಮಸಾಲಾ ಚಿಪ್ಸ್",
            brand = "Lay's",
            barcode = "8901491101837",
            category = ProductCategory.SNACKS,
            unit = "50 g",
            priceInr = 20.0,
            mrpInr = 20.0,
            stock = 150,
            description = "Crunchy spiced potato chips.",
            descriptionKn = "ಗರಿಗರಿಯಾದ ಮಸಾಲಾ ಆಲೂಗಡ್ಡೆ ಚಿಪ್ಸ್."
        ),

        // 6. Beverages
        Product(
            id = "p_coffee",
            name = "MTR Madras Filter Coffee",
            nameKn = "ಎಂಟಿಆರ್ ಮದ್ರಾಸ್ ಫಿಲ್ಟರ್ ಕಾಫಿ",
            brand = "MTR",
            barcode = "8901042950011",
            category = ProductCategory.BEVERAGES,
            unit = "200 g",
            priceInr = 145.0,
            mrpInr = 160.0,
            stock = 48,
            description = "Authentic South Indian 80:20 coffee-chicory roast blend.",
            descriptionKn = "ದಕ್ಷಿಣ ಭಾರತದ ಅಸಲಿ 80:20 ಫಿಲ್ಟರ್ ಕಾಫಿ ಪುಡಿ.",
            isRecommended = true
        ),
        Product(
            id = "p_tea",
            name = "Tata Tea Gold",
            nameKn = "ಟಾಟಾ ಟೀ ಗೋಲ್ಡ್",
            brand = "Tata Consumer",
            barcode = "8901052001010",
            category = ProductCategory.BEVERAGES,
            unit = "250 g",
            priceInr = 148.0,
            mrpInr = 165.0,
            stock = 52,
            description = "Aromatic Assam tea with gently rolled long leaves.",
            descriptionKn = "ಸುವಾಸನೆಯುಕ್ತ ಅಸ್ಸಾಂ ಚಹಾ ಪುಡಿ (250 ಗ್ರಾಂ)."
        ),
        Product(
            id = "p_tropicana",
            name = "Real Mixed Fruit Juice",
            nameKn = "ರಿಯಲ್ ಮಿಕ್ಸ್‌ಡ್ ಫ್ರೂಟ್ ಜ್ಯೂಸ್",
            brand = "Dabur Real",
            barcode = "8901207011221",
            category = ProductCategory.BEVERAGES,
            unit = "1 L",
            priceInr = 115.0,
            mrpInr = 130.0,
            stock = 36,
            description = "Ready-to-serve fruit beverage with no added preservatives.",
            descriptionKn = "ತಾಜಾ ಹಣ್ಣುಗಳ ಮಿಶ್ರಿತ ಪಾನೀಯ (1 ಲೀಟರ್)."
        ),

        // 7. Personal Care
        Product(
            id = "p_colgate",
            name = "Colgate Strong Teeth Toothpaste",
            nameKn = "ಕೋಲ್ಗೇಟ್ ಸ್ಟ್ರಾಂಗ್ ಟೀತ್ ಪೇಸ್ಟ್",
            brand = "Colgate",
            barcode = "8901314010018",
            category = ProductCategory.PERSONAL_CARE,
            unit = "200 g",
            priceInr = 118.0,
            mrpInr = 132.0,
            stock = 70,
            description = "Calcium-boost anticavity toothpaste family pack.",
            descriptionKn = "ಕ್ಯಾಲ್ಸಿಯಂ ಯುಕ್ತ ಹಲ್ಲುಗಳ ರಕ್ಷಣೆಗೆ ಟೂತ್‌ಪೇಸ್ಟ್ (200 ಗ್ರಾಂ)."
        ),
        Product(
            id = "p_mysore_sandal",
            name = "Mysore Sandal Soap (Pack of 3)",
            nameKn = "ಮೈಸೂರು ಸ್ಯಾಂಡಲ್ ಸೋಪ್ (3 ಪ್ಯಾಕ್)",
            brand = "KS&DL",
            barcode = "8901287301014",
            category = ProductCategory.PERSONAL_CARE,
            unit = "3 x 75 g",
            priceInr = 132.0,
            mrpInr = 144.0,
            stock = 65,
            description = "Iconic Mysuru pure sandalwood oil bathing soap.",
            descriptionKn = "ಮೈಸೂರಿನ ಪ್ರಸಿದ್ಧ ಶುದ್ಧ ಶ್ರೀಗಂಧದ ಎಣ್ಣೆಯ ಸ್ನಾನದ ಸೋಪ್.",
            isRecommended = true
        ),
        Product(
            id = "p_dove",
            name = "Dove Daily Shine Shampoo",
            nameKn = "ಡವ್ ಡೈಲಿ ಶೈನ್ ಶಾಂಪೂ",
            brand = "Dove",
            barcode = "8901030702011",
            category = ProductCategory.PERSONAL_CARE,
            unit = "340 ml",
            priceInr = 265.0,
            mrpInr = 310.0,
            stock = 34,
            description = "Nourishing hair care shampoo with nutritive serum.",
            descriptionKn = "ಕೂದಲಿನ ಪೋಷಣೆಗಾಗಿ ಡವ್ ಡೈಲಿ ಶೈನ್ ಶಾಂಪೂ (340 ml)."
        ),

        // 8. Household Products
        Product(
            id = "p_salt",
            name = "Tata Salt Iodised",
            nameKn = "ಟಾಟಾ ಅಯೋಡೈಸ್ಡ್ ಉಪ್ಪು",
            brand = "Tata",
            barcode = "8904043900015",
            category = ProductCategory.HOUSEHOLD,
            unit = "1 kg",
            priceInr = 28.0,
            mrpInr = 28.0,
            stock = 160,
            description = "Vacuum-evaporated pure iodised cooking salt.",
            descriptionKn = "ಶುದ್ಧ ಅಯೋಡೈಸ್ಡ್ ಅಡುಗೆ ಉಪ್ಪು (1 ಕೆಜಿ).",
            isPopular = true
        ),
        Product(
            id = "p_fortune_oil",
            name = "Fortune Sunlite Sunflower Oil",
            nameKn = "ಫಾರ್ಚೂನ್ ಸನ್‌ಫ್ಲವರ್ ಅಡುಗೆ ಎಣ್ಣೆ",
            brand = "Fortune",
            barcode = "8906007280016",
            category = ProductCategory.HOUSEHOLD,
            unit = "1 L",
            priceInr = 145.0,
            mrpInr = 165.0,
            stock = 74,
            description = "Light, healthy refined sunflower oil pouch (1 Litre).",
            descriptionKn = "ಹಗುರ ಮತ್ತು ಆರೋಗ್ಯಕರ ಸೂರ್ಯಕಾಂತಿ ಅಡುಗೆ ಎಣ್ಣೆ (1 ಲೀಟರ್).",
            isPopular = true
        ),
        Product(
            id = "p_vim",
            name = "Vim Lemon Dishwash Gel",
            nameKn = "ವಿಮ್ ಲೆಮನ್ ಡಿಶ್‌ವಾಶ್ ಜೆಲ್",
            brand = "Vim",
            barcode = "8901030612006",
            category = ProductCategory.HOUSEHOLD,
            unit = "500 ml",
            priceInr = 109.0,
            mrpInr = 125.0,
            stock = 45,
            description = "Concentrated lemon power utensil cleaner.",
            descriptionKn = "ನಿಂಬೆ ಶಕ್ತಿಯುತ ಪಾತ್ರೆ ತೊಳೆಯುವ ಜೆಲ್ (500 ml)."
        ),
        Product(
            id = "p_surf",
            name = "Surf Excel Easy Wash Detergent",
            nameKn = "ಸರ್ಫ್ ಎಕ್ಸೆಲ್ ಡಿಟರ್ಜೆಂಟ್ ಪುಡಿ",
            brand = "Surf Excel",
            barcode = "8901030811010",
            category = ProductCategory.HOUSEHOLD,
            unit = "1 kg",
            priceInr = 138.0,
            mrpInr = 150.0,
            stock = 58,
            description = "Stain-removing laundry detergent powder.",
            descriptionKn = "ಕಲೆಗಳನ್ನು ತೆಗೆಯುವ ಬಟ್ಟೆ ಒಗೆಯುವ ಪುಡಿ (1 ಕೆಜಿ)."
        ),

        // 9. Bakery
        Product(
            id = "p_bread",
            name = "Harvest Gold Whole Wheat Bread",
            nameKn = "ಹಾರ್ವೆಸ್ಟ್ ಗೋಲ್ಡ್ ಗೋಧಿ ಬ್ರೆಡ್",
            brand = "Harvest Gold",
            barcode = "8906010501016",
            category = ProductCategory.BAKERY,
            unit = "400 g",
            priceInr = 45.0,
            mrpInr = 45.0,
            stock = 32,
            description = "Fresh daily-baked 100% whole wheat sandwich loaf.",
            descriptionKn = "ಪ್ರತಿದಿನ ಬೇಕ್ ಮಾಡಿದ ತಾಜಾ ಗೋಧಿ ಬ್ರೆಡ್ (400 ಗ್ರಾಂ)."
        ),
        Product(
            id = "p_bun",
            name = "Iyengar Bakery Fruit Buns (4 pcs)",
            nameKn = "ಅಯ್ಯಂಗಾರ್ ಬೇಕರಿ ಫ್ರೂಟ್ ಬನ್ (4 ಪೀಸ್)",
            brand = "Mysuru Fresh Bake",
            barcode = "8906010501023",
            category = ProductCategory.BAKERY,
            unit = "4 pcs",
            priceInr = 40.0,
            mrpInr = 45.0,
            stock = 28,
            description = "Soft sweet buns baked fresh every morning.",
            descriptionKn = "ಪ್ರತಿದಿನ ಬೆಳಿಗ್ಗೆ ಬೇಕ್ ಮಾಡಿದ ಮೃದುವಾದ ಸಿಹಿ ಬನ್‌ಗಳು."
        ),

        // 10. Frozen Foods
        Product(
            id = "p_peas",
            name = "Safal Frozen Green Peas",
            nameKn = "ಸಫಲ್ ಫ್ರೋಜನ್ ಹಸಿರು ಬಟಾಣಿ",
            brand = "Safal",
            barcode = "8901725901011",
            category = ProductCategory.FROZEN_FOODS,
            unit = "500 g",
            priceInr = 95.0,
            mrpInr = 110.0,
            stock = 35,
            description = "Sweet tender green peas flash-frozen to lock freshness.",
            descriptionKn = "ತಾಜಾತನವನ್ನು ಕಾಪಾಡಿದ ಸಿಹಿ ಹಸಿರು ಬಟಾಣಿ (500 ಗ್ರಾಂ)."
        ),
        Product(
            id = "p_paneer",
            name = "Amul Malai Fresh Paneer",
            nameKn = "ಅಮುಲ್ ಮಲೈ ತಾಜಾ ಪನೀರ್",
            brand = "Amul",
            barcode = "8901262040013",
            category = ProductCategory.FROZEN_FOODS,
            unit = "200 g",
            priceInr = 92.0,
            mrpInr = 98.0,
            stock = 44,
            description = "Soft, creamy cottage cheese block stored chilled.",
            descriptionKn = "ಮೃದುವಾದ ಮತ್ತು ಕೆನೆಭರಿತ ತಾಜಾ ಪನೀರ್ (200 ಗ್ರಾಂ)."
        ),
        Product(
            id = "p_fries",
            name = "McCain Classic French Fries",
            nameKn = "ಮೆಕೇನ್ ಫ್ರೆಂಚ್ ಫ್ರೈಸ್",
            brand = "McCain",
            barcode = "8906000610018",
            category = ProductCategory.FROZEN_FOODS,
            unit = "420 g",
            priceInr = 125.0,
            mrpInr = 140.0,
            stock = 30,
            description = "Crispy golden potato fries ready in 3 minutes.",
            descriptionKn = "3 ನಿಮಿಷಗಳಲ್ಲಿ ಸಿದ್ಧವಾಗುವ ಗರಿಗರಿಯಾದ ಫ್ರೆಂಚ್ ಫ್ರೈಸ್."
        )
    )
}
