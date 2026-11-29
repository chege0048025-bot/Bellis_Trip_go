package com.example.data.local

data class SeedMenuItemSpec(
    val name: String,
    val priceKsh: Int,
    val category: String,
    val description: String = "",
    val featured: Boolean = false
)

data class SeedHotelSpec(
    val hotel: HotelEntity,
    val items: List<SeedMenuItemSpec>
)

object RealHotelCatalog {
    val legacyFakeHotelNames = listOf(
        "The Grill Master Njoro",
        "Mess B Main",
        "Njokerio Delight",
        "Gate 420 Kitchen"
    )

    val realHotels: List<SeedHotelSpec> = listOf(
        // 1. THE SPOT KITCHEN (Page 1)
        SeedHotelSpec(
            hotel = HotelEntity(
                name = "The Spot Kitchen",
                category = "Fast Food & Grill",
                area = "Njokerio & Gate",
                deliveryTime = "15-25 min",
                rating = "4.9",
                priceRange = "$-$$",
                coverKey = "grill"
            ),
            items = listOf(
                // Rice Dishes
                SeedMenuItemSpec("Rice Beef", 120, "Rice", "Steamed rice with tender beef stew.", true),
                SeedMenuItemSpec("Rice Chicken", 150, "Rice", "Steamed rice served with spiced chicken."),
                SeedMenuItemSpec("Rice Beans", 70, "Rice", "Rice with slow-cooked Kenyan beans."),
                SeedMenuItemSpec("Rice Ndengu", 70, "Rice", "Rice served with green grams (ndengu)."),
                SeedMenuItemSpec("Rice Minji", 80, "Rice", "Rice with green peas stew."),
                SeedMenuItemSpec("Rice Kamande", 80, "Rice", "Rice served with lentil stew."),
                SeedMenuItemSpec("Rice Karanga", 80, "Rice", "Rice with potato & veggie karanga."),
                SeedMenuItemSpec("Pilau", 100, "Rice", "Fragrant spiced Kenyan pilau.", true),
                // Ugali Dishes
                SeedMenuItemSpec("Ugali Plain", 30, "Ugali", "Hot fresh white ugali."),
                SeedMenuItemSpec("Ugali Sukuma Wiki", 50, "Ugali", "Ugali with sautéed sukuma wiki."),
                SeedMenuItemSpec("Ugali Mix", 60, "Ugali", "Ugali with mixed greens & stew."),
                SeedMenuItemSpec("Ugali Managu", 70, "Ugali", "Ugali with traditional black nightshade greens."),
                SeedMenuItemSpec("Ugali Omena", 80, "Ugali", "Ugali with crispy fried Lake Victoria omena."),
                SeedMenuItemSpec("Ugali Matumbo", 100, "Ugali", "Ugali with seasoned beef tripe."),
                SeedMenuItemSpec("Ugali Mayai", 90, "Ugali", "Ugali served with fried eggs."),
                SeedMenuItemSpec("Ugali Bamba", 100, "Ugali", "Loaded ugali special platter."),
                SeedMenuItemSpec("Ugali Kuku", 120, "Ugali", "Ugali served with chicken stew."),
                SeedMenuItemSpec("Ugali Fish", 150, "Ugali", "Ugali served with fried fish."),
                SeedMenuItemSpec("Ugali Beef 1/4", 200, "Ugali", "Ugali with generous quarter-kg beef."),
                // Chapati Dishes
                SeedMenuItemSpec("Chapo (2) + Beans", 70, "Chapati", "Two soft chapatis with beans."),
                SeedMenuItemSpec("Chapo (2) + Ndengu", 70, "Chapati", "Two chapatis served with ndengu."),
                SeedMenuItemSpec("Chapo (2) + Minji", 80, "Chapati", "Two chapatis served with green peas."),
                SeedMenuItemSpec("Chapo (2) + Kamande", 80, "Chapati", "Two chapatis served with kamande."),
                SeedMenuItemSpec("Chapo (1) + Matumbo", 90, "Chapati", "One chapati with matumbo stew."),
                SeedMenuItemSpec("Chapo (1) + Beef", 100, "Chapati", "One chapati with beef stew."),
                // Chips & Fast Foods
                SeedMenuItemSpec("Chips", 100, "Chips & Fast Food", "Crispy golden potato chips.", true),
                SeedMenuItemSpec("Chips Zege", 150, "Chips & Fast Food", "Loaded chips omelette (zege)."),
                SeedMenuItemSpec("Chips Masala", 200, "Chips & Fast Food", "Spiced tangy masala chips.", true),
                SeedMenuItemSpec("Spicy Chips", 150, "Chips & Fast Food", "Hot chili-tossed chips."),
                SeedMenuItemSpec("Chips Kuku", 200, "Chips & Fast Food", "Crispy fries with fried chicken."),
                SeedMenuItemSpec("Kebab", 80, "Chips & Fast Food", "Savory spiced beef kebab."),
                SeedMenuItemSpec("Smocha", 60, "Chips & Fast Food", "Chapati wrap with smokie & kachumbari."),
                SeedMenuItemSpec("Smokie", 40, "Chips & Fast Food", "Hot smokie with kachumbari."),
                SeedMenuItemSpec("Sausage", 50, "Chips & Fast Food", "Grilled beef sausage."),
                // Burger & Crispy Chicken Combo Meals
                SeedMenuItemSpec("Chicken Burger + Soda", 350, "Chips & Fast Food", "Crispy chicken burger combo with chilled soda.", true),
                SeedMenuItemSpec("Beef Burger + Soda", 350, "Chips & Fast Food", "Juicy beef burger combo with chilled soda."),
                SeedMenuItemSpec("Crispy 2pc Chicken + Soda", 350, "Chips & Fast Food", "Two pieces crispy chicken with soda."),
                SeedMenuItemSpec("Crispy 3pc Chicken + Soda", 500, "Chips & Fast Food", "Three pieces crispy chicken with soda."),
                SeedMenuItemSpec("Double Beef Burger + Soda", 450, "Chips & Fast Food", "Double patty beef burger with soda."),
                SeedMenuItemSpec("Chicken Wrap + Soda", 400, "Chips & Fast Food", "Loaded chicken wrap combo with soda."),
                SeedMenuItemSpec("Chicken Wings + Soda (Megabox)", 600, "Chips & Fast Food", "Megabox crispy chicken wings with soda."),
                // Burgers
                SeedMenuItemSpec("Big Burger", 500, "Chips & Fast Food", "Jumbo double-layered house burger."),
                SeedMenuItemSpec("Small Burger", 200, "Chips & Fast Food", "Classic student snack burger."),
                // Crispy Chicken
                SeedMenuItemSpec("2pc Chicken", 200, "Chips & Fast Food", "Two pieces golden crispy chicken."),
                SeedMenuItemSpec("3pc Chicken", 300, "Chips & Fast Food", "Three pieces golden crispy chicken."),
                SeedMenuItemSpec("5pc Chicken", 500, "Chips & Fast Food", "Five pieces sharing crispy chicken."),
                SeedMenuItemSpec("Megabox Wings", 600, "Chips & Fast Food", "Full megabox of crispy chicken wings."),
                // Specials & Extras
                SeedMenuItemSpec("Nyama Plain", 90, "Sides & Extras", "Plate of seasoned beef stew."),
                SeedMenuItemSpec("Matumbo Plain", 70, "Sides & Extras", "Plate of savory matumbo."),
                SeedMenuItemSpec("Mayai Fry", 60, "Sides & Extras", "Freshly fried eggs."),
                SeedMenuItemSpec("Extra Chapati", 20, "Sides & Extras", "Single soft layered chapati."),
                SeedMenuItemSpec("Extra Ugali", 20, "Sides & Extras", "Additional portion of ugali."),
                SeedMenuItemSpec("Extra Rice", 20, "Sides & Extras", "Additional portion of rice."),
                SeedMenuItemSpec("Extra Chips", 50, "Sides & Extras", "Side portion of crispy chips."),
                // Dairy & Cold Drinks
                SeedMenuItemSpec("Mala", 40, "Drinks", "Chilled fermented milk (mala)."),
                SeedMenuItemSpec("Fresh Milk (300ml)", 60, "Drinks", "Fresh farm milk 300ml."),
                SeedMenuItemSpec("Soda 300ml", 50, "Drinks", "Chilled 300ml bottle soda."),
                SeedMenuItemSpec("Soda 500ml", 70, "Drinks", "Chilled 500ml bottle soda."),
                SeedMenuItemSpec("Water 500ml", 40, "Drinks", "Bottled drinking water 500ml."),
                SeedMenuItemSpec("Water 1 Litre", 60, "Drinks", "Bottled drinking water 1 Litre.")
            )
        ),

        // 2. N'S BUTCHERY & TEA ROOM (Pages 2 & 3)
        SeedHotelSpec(
            hotel = HotelEntity(
                name = "N's Butchery & Tea Room",
                category = "Kenyan Classics",
                area = "Njokerio & Gate",
                deliveryTime = "15-20 min",
                rating = "4.6",
                priceRange = "$",
                coverKey = "mess"
            ),
            items = listOf(
                SeedMenuItemSpec("Rice Nyama", 100, "Rice", "Steamed rice with fresh butchery beef.", true),
                SeedMenuItemSpec("Ugali Nyama", 100, "Ugali", "Hot ugali with tender butchery beef.", true),
                SeedMenuItemSpec("Rice Matumbo", 90, "Rice", "Steamed rice with slow-cooked matumbo."),
                SeedMenuItemSpec("Ugali Matumbo", 80, "Ugali", "Ugali served with spiced matumbo."),
                SeedMenuItemSpec("Rice Special", 80, "Rice", "House special seasoned rice."),
                SeedMenuItemSpec("Ugali Mix", 70, "Ugali", "Ugali served with mixed greens."),
                SeedMenuItemSpec("Ugali Omena", 70, "Ugali", "Ugali with crispy fried omena."),
                SeedMenuItemSpec("Rice Plain", 40, "Rice", "Plain steamed white rice."),
                SeedMenuItemSpec("Ugali Plain", 30, "Ugali", "Plain hot ugali."),
                SeedMenuItemSpec("Milk", 40, "Drinks", "Fresh hot or cold milk."),
                SeedMenuItemSpec("Chai", 20, "Drinks", "Fresh brewed Kenyan tea.", true)
            )
        ),

        // 3. FURAHA HOTEL (Page 4)
        SeedHotelSpec(
            hotel = HotelEntity(
                name = "Furaha Hotel",
                category = "Kenyan Classics",
                area = "Njokerio & Egerton",
                deliveryTime = "15-25 min",
                rating = "4.7",
                priceRange = "$",
                coverKey = "mess"
            ),
            items = listOf(
                // Beverages
                SeedMenuItemSpec("Uji", 30, "Drinks", "Warm nutritious Kenyan porridge."),
                SeedMenuItemSpec("Tea", 20, "Drinks", "Freshly brewed spiced chai."),
                SeedMenuItemSpec("Mala with Sugar", 50, "Drinks", "Sweetened chilled mala."),
                SeedMenuItemSpec("Mala with No Sugar", 40, "Drinks", "Natural chilled mala."),
                // Chapati & Breakfast
                SeedMenuItemSpec("Chapati", 20, "Chapati", "Soft layered golden chapati."),
                SeedMenuItemSpec("Chapati Special", 80, "Chapati", "Chapati served with chef special stew.", true),
                SeedMenuItemSpec("Chapati Cabbage", 80, "Chapati", "Chapati served with sautéed cabbage."),
                SeedMenuItemSpec("2 Chapati Ndengu", 60, "Chapati", "Two chapatis with green grams.", true),
                SeedMenuItemSpec("2 Chapati Beans", 60, "Chapati", "Two chapatis with Kenyan beans."),
                SeedMenuItemSpec("Karanga 3 Chapo", 80, "Chapati", "Three chapatis with savory karanga."),
                SeedMenuItemSpec("Mandazi", 10, "Breakfast", "Warm sweet Kenyan mandazi."),
                // Rice Dishes
                SeedMenuItemSpec("Rice Beef", 130, "Rice", "Steamed rice with tender beef.", true),
                SeedMenuItemSpec("Pilau", 100, "Rice", "Fragrant spiced coastal pilau.", true),
                SeedMenuItemSpec("Rice Matumbo", 90, "Rice", "Steamed rice with matumbo."),
                SeedMenuItemSpec("Rice Special", 80, "Rice", "Seasoned house special rice."),
                SeedMenuItemSpec("Rice Githeri", 70, "Rice", "Rice served with traditional githeri."),
                SeedMenuItemSpec("Rice Ndengu / Beans", 60, "Rice", "Rice with choice of ndengu or beans."),
                SeedMenuItemSpec("Rice Cabbage", 60, "Rice", "Rice served with braised cabbage."),
                SeedMenuItemSpec("Rice Plain", 40, "Rice", "Plain steamed white rice."),
                // Ugali Dishes
                SeedMenuItemSpec("Ugali Bamba", 130, "Ugali", "Hearty Furaha ugali special platter."),
                SeedMenuItemSpec("Ugali 3 Mayai Fry", 120, "Ugali", "Ugali with three fried eggs."),
                SeedMenuItemSpec("Ugali Matumbo", 100, "Ugali", "Ugali served with matumbo stew."),
                SeedMenuItemSpec("Ugali 2 Mayai Scramble", 100, "Ugali", "Ugali with two scrambled eggs."),
                SeedMenuItemSpec("Ugali Mix", 80, "Ugali", "Ugali with mixed vegetables & stew."),
                SeedMenuItemSpec("Ugali Omena", 70, "Ugali", "Ugali with fried Lake omena."),
                SeedMenuItemSpec("Ugali Sukuma / Cabbage", 60, "Ugali", "Ugali with sukuma wiki or cabbage."),
                SeedMenuItemSpec("Ugali Beans", 60, "Ugali", "Ugali served with rich bean stew."),
                SeedMenuItemSpec("Ugali Sosa", 20, "Ugali", "Light ugali side portion."),
                // Sides & Specials
                SeedMenuItemSpec("Fulu", 90, "Sides & Extras", "Savory local fish delicacy."),
                SeedMenuItemSpec("Scramble Plain", 80, "Breakfast", "Fluffy seasoned scrambled eggs."),
                SeedMenuItemSpec("Matumbo Plain", 70, "Sides & Extras", "Bowl of seasoned matumbo."),
                SeedMenuItemSpec("Mayai Plain", 60, "Breakfast", "Two fried eggs."),
                SeedMenuItemSpec("Githeri", 60, "Sides & Extras", "Traditional Kenyan maize & beans."),
                SeedMenuItemSpec("Chafua", 60, "Sides & Extras", "Student favorite mixed dish."),
                SeedMenuItemSpec("Omena Plain", 50, "Sides & Extras", "Fried crispy omena."),
                SeedMenuItemSpec("Karanga", 40, "Sides & Extras", "Stewed potatoes & peas karanga."),
                SeedMenuItemSpec("Managu Plain", 30, "Sides & Extras", "Traditional managu greens."),
                SeedMenuItemSpec("Beans", 20, "Sides & Extras", "Side serving of beans."),
                SeedMenuItemSpec("Ndengu", 20, "Sides & Extras", "Side serving of green grams."),
                SeedMenuItemSpec("Sukuma Sosa", 20, "Sides & Extras", "Sautéed sukuma greens side.")
            )
        ),

        // 4. IBSA HOTEL (Pages 5 & 6)
        SeedHotelSpec(
            hotel = HotelEntity(
                name = "Ibsa Hotel",
                category = "Kenyan Classics",
                area = "Njokerio & Egerton",
                deliveryTime = "15-25 min",
                rating = "4.8",
                priceRange = "$",
                coverKey = "food_hero"
            ),
            items = listOf(
                SeedMenuItemSpec("Rice Nyama", 110, "Rice", "Steamed rice with tender beef stew.", true),
                SeedMenuItemSpec("Ugali Nyama", 100, "Ugali", "Hot ugali with authentic beef stew.", true),
                SeedMenuItemSpec("Ugali Mayai (2 Eggs)", 90, "Ugali", "Ugali served with two fried eggs."),
                SeedMenuItemSpec("Ugali Matumbo", 80, "Ugali", "Ugali with freshly prepared matumbo."),
                SeedMenuItemSpec("Ugali Managu", 80, "Ugali", "Ugali with fresh traditional managu."),
                SeedMenuItemSpec("Ugali Omena", 70, "Ugali", "Ugali with crispy fried omena."),
                SeedMenuItemSpec("Beef Stew", 70, "Sides & Extras", "Rich slow-simmered beef stew."),
                SeedMenuItemSpec("Ugali Yai (1 Egg)", 65, "Ugali", "Ugali served with one fried egg."),
                SeedMenuItemSpec("Rice Beans / Ndengu", 60, "Rice", "Rice with choice of beans or ndengu.", true),
                SeedMenuItemSpec("Ugali Sukuma / Cabbage", 50, "Ugali", "Ugali with sukuma wiki or cabbage."),
                SeedMenuItemSpec("Rice Plain", 40, "Rice", "Steamed plain white rice."),
                SeedMenuItemSpec("Ugali Plain", 40, "Ugali", "Hot plain ugali."),
                SeedMenuItemSpec("Beans / Ndengu", 20, "Sides & Extras", "Side bowl of beans or ndengu."),
                SeedMenuItemSpec("Smokie", 40, "Breakfast", "Hot smokie with kachumbari."),
                SeedMenuItemSpec("Boiled Eggs (with Kachumbari)", 30, "Breakfast", "Fresh boiled eggs with kachumbari."),
                SeedMenuItemSpec("Hot Chapati", 20, "Chapati", "Warm freshly rolled chapati."),
                SeedMenuItemSpec("Tea", 20, "Drinks", "Hot milky Kenyan tea."),
                SeedMenuItemSpec("Crispy Samosa", 10, "Breakfast", "Crispy golden triangle samosa.", true)
            )
        ),

        // 5. SUNSPRIN GS HOTEL (Pages 7 & 8)
        SeedHotelSpec(
            hotel = HotelEntity(
                name = "Sunsprin GS Hotel",
                category = "Budget Eats",
                area = "Njokerio & Egerton",
                deliveryTime = "10-20 min",
                rating = "4.6",
                priceRange = "$",
                coverKey = "mess"
            ),
            items = listOf(
                SeedMenuItemSpec("Ugali 2 Mayai", 90, "Ugali", "Hot ugali with two eggs.", true),
                SeedMenuItemSpec("Ugali Matumbo Special", 80, "Ugali", "Special ugali with tender matumbo.", true),
                SeedMenuItemSpec("Ugali Omena", 80, "Ugali", "Ugali served with omena."),
                SeedMenuItemSpec("Ugali 1 Mayai", 65, "Ugali", "Ugali served with one egg."),
                SeedMenuItemSpec("2 Chapo Beans", 60, "Chapati", "Two soft chapatis with beans.", true),
                SeedMenuItemSpec("2 Chapo Ndengu", 60, "Chapati", "Two soft chapatis with ndengu."),
                SeedMenuItemSpec("Rice Ndengu", 50, "Rice", "Steamed rice with green grams."),
                SeedMenuItemSpec("Rice Beans", 50, "Rice", "Steamed rice with beans."),
                SeedMenuItemSpec("Ugali Sukuma", 50, "Ugali", "Ugali with sukuma wiki."),
                SeedMenuItemSpec("Ugali Cabbage", 50, "Ugali", "Ugali with sautéed cabbage."),
                SeedMenuItemSpec("Rice Plain", 40, "Rice", "Plain steamed rice."),
                SeedMenuItemSpec("Ugali Plain", 40, "Ugali", "Plain hot ugali."),
                SeedMenuItemSpec("Githeri", 40, "Sides & Extras", "Classic Kenyan githeri."),
                SeedMenuItemSpec("1 Chapo", 20, "Chapati", "Single warm chapati."),
                SeedMenuItemSpec("Ndengu", 20, "Sides & Extras", "Side bowl of ndengu."),
                SeedMenuItemSpec("Chai", 20, "Drinks", "Hot Kenyan chai."),
                SeedMenuItemSpec("Chai Special", 20, "Drinks", "Rich house special chai."),
                SeedMenuItemSpec("Uji", 20, "Drinks", "Warm Kenyan uji."),
                SeedMenuItemSpec("Mandazi", 10, "Breakfast", "Fresh warm mandazi.")
            )
        ),

        // 6. CAL HOTEL (Page 9)
        SeedHotelSpec(
            hotel = HotelEntity(
                name = "Cal Hotel",
                category = "Kenyan Classics",
                area = "Njokerio & Egerton",
                deliveryTime = "15-20 min",
                rating = "4.6",
                priceRange = "$",
                coverKey = "food_hero"
            ),
            items = listOf(
                SeedMenuItemSpec("Rice Nyama", 110, "Rice", "Steamed rice with beef stew.", true),
                SeedMenuItemSpec("Rice Matumbo", 100, "Rice", "Steamed rice with matumbo."),
                SeedMenuItemSpec("Ugali Nyama", 100, "Ugali", "Hot ugali with beef stew.", true),
                SeedMenuItemSpec("Ugali Mayai (2 eggs)", 90, "Ugali", "Ugali with two fried eggs."),
                SeedMenuItemSpec("Ugali Managu", 80, "Ugali", "Ugali with traditional managu greens."),
                SeedMenuItemSpec("Ugali Matumbo", 80, "Ugali", "Ugali with savory matumbo."),
                SeedMenuItemSpec("Ugali Omena", 70, "Ugali", "Ugali with crispy fried omena."),
                SeedMenuItemSpec("Ugali Yai (1 egg)", 65, "Ugali", "Ugali with one fried egg."),
                SeedMenuItemSpec("Rice Beans / Ndengu", 60, "Rice", "Rice with beans or ndengu.", true),
                SeedMenuItemSpec("Ugali Sukuma / Cabbage", 50, "Ugali", "Ugali with sukuma or cabbage."),
                SeedMenuItemSpec("Chai", 20, "Drinks", "Fresh milky Kenyan chai."),
                SeedMenuItemSpec("Chapo", 20, "Chapati", "Soft freshly made chapati.")
            )
        ),

        // 7. UNIBITES HOTEL (Page 10)
        SeedHotelSpec(
            hotel = HotelEntity(
                name = "Unibites Hotel",
                category = "Campus Favorites",
                area = "Egerton & Njokerio",
                deliveryTime = "15-20 min",
                rating = "4.8",
                priceRange = "$",
                coverKey = "food_hero"
            ),
            items = listOf(
                // Rice Meals
                SeedMenuItemSpec("Rice Nyama", 110, "Rice", "Steamed rice with beef stew.", true),
                SeedMenuItemSpec("Rice Mayai", 90, "Rice", "Steamed rice with fried eggs."),
                SeedMenuItemSpec("Rice Karanga", 80, "Rice", "Steamed rice with karanga stew."),
                SeedMenuItemSpec("Rice Beans", 60, "Rice", "Steamed rice with beans."),
                SeedMenuItemSpec("Rice Ndengu", 60, "Rice", "Steamed rice with ndengu."),
                SeedMenuItemSpec("Rice Cabbage", 50, "Rice", "Steamed rice with cabbage."),
                SeedMenuItemSpec("Rice Plain", 40, "Rice", "Plain steamed rice."),
                // Ugali & Sides
                SeedMenuItemSpec("Ugali + Nyama", 110, "Ugali", "Hot ugali with tender beef stew.", true),
                SeedMenuItemSpec("Ugali + Mix", 70, "Ugali", "Ugali with mixed vegetables."),
                SeedMenuItemSpec("Ugali + Managu", 70, "Ugali", "Ugali with traditional managu."),
                SeedMenuItemSpec("Ugali + Omena", 60, "Ugali", "Ugali with fried omena."),
                SeedMenuItemSpec("Ugali + Sukuma", 50, "Ugali", "Ugali with sukuma wiki."),
                SeedMenuItemSpec("Ugali + Cabbage", 50, "Ugali", "Ugali with sautéed cabbage."),
                SeedMenuItemSpec("Ugali + Plain", 30, "Ugali", "Plain hot ugali."),
                SeedMenuItemSpec("Karanga", 40, "Sides & Extras", "Potato & vegetable karanga."),
                SeedMenuItemSpec("Beans", 20, "Sides & Extras", "Side portion of beans."),
                SeedMenuItemSpec("Ndengu", 20, "Sides & Extras", "Side portion of ndengu."),
                // Drinks & Snacks
                SeedMenuItemSpec("Soda 500ml", 70, "Drinks", "Chilled 500ml soda."),
                SeedMenuItemSpec("Soda 300ml", 50, "Drinks", "Chilled 300ml soda."),
                SeedMenuItemSpec("Chai", 20, "Drinks", "Fresh hot Kenyan chai."),
                SeedMenuItemSpec("Ndazi", 10, "Breakfast", "Sweet golden mandazi.", true),
                SeedMenuItemSpec("Chapo", 10, "Chapati", "Affordable soft student chapo."),
                SeedMenuItemSpec("Samosa", 10, "Breakfast", "Crispy hot samosa.")
            )
        ),

        // 8. HORIZON HOTEL (Page 11)
        SeedHotelSpec(
            hotel = HotelEntity(
                name = "Horizon Hotel",
                category = "Campus Favorites",
                area = "Njokerio & Egerton",
                deliveryTime = "15-25 min",
                rating = "4.7",
                priceRange = "$",
                coverKey = "food_hero"
            ),
            items = listOf(
                // Breakfast & Snacks
                SeedMenuItemSpec("Tea", 20, "Drinks", "Fresh brewed Kenyan tea."),
                SeedMenuItemSpec("Uji", 20, "Drinks", "Warm nutritious porridge."),
                SeedMenuItemSpec("Fresh milk", 40, "Drinks", "Fresh cup of warm milk."),
                SeedMenuItemSpec("Ndazi", 10, "Breakfast", "Freshly fried mandazi."),
                SeedMenuItemSpec("Chapati", 10, "Chapati", "Soft golden chapati."),
                SeedMenuItemSpec("Samosa", 10, "Breakfast", "Crispy spiced samosa."),
                SeedMenuItemSpec("Fried egg", 60, "Breakfast", "Freshly fried eggs."),
                SeedMenuItemSpec("Boiled egg", 35, "Breakfast", "Boiled egg with seasoning."),
                SeedMenuItemSpec("Smokie", 40, "Breakfast", "Hot grilled smokie."),
                SeedMenuItemSpec("Scrambled egg", 70, "Breakfast", "Creamy scrambled eggs."),
                // Rice & Other Dishes
                SeedMenuItemSpec("Beans", 20, "Sides & Extras", "Side serving of beans."),
                SeedMenuItemSpec("Dengu", 20, "Sides & Extras", "Side serving of green grams."),
                SeedMenuItemSpec("Plain rice", 40, "Rice", "Plain steamed white rice."),
                SeedMenuItemSpec("Plain ugali", 30, "Ugali", "Hot plain ugali."),
                SeedMenuItemSpec("Rice + dengu", 60, "Rice", "Steamed rice with green grams."),
                SeedMenuItemSpec("Rice + beans", 60, "Rice", "Steamed rice with Kenyan beans."),
                // Rice Specials
                SeedMenuItemSpec("Rice + mayai", 100, "Rice", "Steamed rice with fried eggs."),
                SeedMenuItemSpec("Rice + matumbo", 100, "Rice", "Steamed rice with matumbo."),
                SeedMenuItemSpec("Rice + cabbage", 60, "Rice", "Steamed rice with cabbage."),
                SeedMenuItemSpec("Rice + sukuma", 60, "Rice", "Steamed rice with sukuma wiki."),
                SeedMenuItemSpec("Rice + omena", 80, "Rice", "Steamed rice with fried omena."),
                SeedMenuItemSpec("Rice + nyama", 120, "Rice", "Steamed rice with beef stew.", true),
                // Ugali & Main Dishes
                SeedMenuItemSpec("Ugali + sukuma", 50, "Ugali", "Hot ugali with sukuma wiki."),
                SeedMenuItemSpec("Ugali + cabbage", 50, "Ugali", "Hot ugali with sautéed cabbage."),
                SeedMenuItemSpec("Ugali + omena", 70, "Ugali", "Hot ugali with fried omena."),
                SeedMenuItemSpec("Ugali + matumbo", 90, "Ugali", "Hot ugali with matumbo."),
                SeedMenuItemSpec("Ugali + mayai", 100, "Ugali", "Hot ugali with fried eggs."),
                SeedMenuItemSpec("Ugali + nyama", 110, "Ugali", "Hot ugali with beef stew.", true),
                SeedMenuItemSpec("Pilau", 100, "Rice", "Fragrant spiced pilau.", true),
                SeedMenuItemSpec("Chips", 100, "Chips & Fast Food", "Crispy golden potato chips.")
            )
        ),

        // 9. HOTEL BIZZY (Page 12)
        SeedHotelSpec(
            hotel = HotelEntity(
                name = "Hotel Bizzy",
                category = "Breakfast & Kenyan",
                area = "Njokerio & Gate",
                deliveryTime = "15-25 min",
                rating = "4.6",
                priceRange = "$",
                coverKey = "mess"
            ),
            items = listOf(
                SeedMenuItemSpec("Coffee", 30, "Drinks", "Hot brewed coffee."),
                SeedMenuItemSpec("White Tea", 20, "Drinks", "Hot milky Kenyan tea."),
                SeedMenuItemSpec("Soda", 40, "Drinks", "Chilled bottle soda."),
                SeedMenuItemSpec("Uji", 20, "Drinks", "Warm Kenyan porridge."),
                SeedMenuItemSpec("Chapati", 20, "Chapati", "Soft golden chapati."),
                SeedMenuItemSpec("Andazi", 10, "Breakfast", "Warm sweet mandazi."),
                SeedMenuItemSpec("Boiled egg (1)", 25, "Breakfast", "Single boiled egg."),
                SeedMenuItemSpec("Fried egg (2)", 60, "Breakfast", "Two freshly fried eggs."),
                SeedMenuItemSpec("Bamba Chapo (2)", 100, "Chapati", "Loaded 2 chapo bamba special.", true),
                SeedMenuItemSpec("Bamba Ugali", 100, "Ugali", "Loaded ugali bamba platter."),
                SeedMenuItemSpec("Ugali Mix", 70, "Ugali", "Ugali with mixed vegetables & stew."),
                SeedMenuItemSpec("Ugali Matumbo", 70, "Ugali", "Ugali with tender matumbo."),
                SeedMenuItemSpec("Ugali Omena", 70, "Ugali", "Ugali with fried omena."),
                SeedMenuItemSpec("Ugali Plain", 30, "Ugali", "Plain hot ugali."),
                SeedMenuItemSpec("Fried eggs + Ugali", 80, "Ugali", "Ugali served with fried eggs."),
                SeedMenuItemSpec("Ugali Mboga", 50, "Ugali", "Ugali with fresh greens."),
                SeedMenuItemSpec("Chips Plain", 100, "Chips & Fast Food", "Crispy golden chips."),
                SeedMenuItemSpec("Chips + Soda", 140, "Chips & Fast Food", "Crispy chips combo with soda.", true),
                SeedMenuItemSpec("Pilau", 100, "Rice", "Spiced Kenyan pilau.", true),
                SeedMenuItemSpec("Chapati Ndengu (2)", 60, "Chapati", "Two chapatis with green grams."),
                SeedMenuItemSpec("Chapati Beans (2)", 60, "Chapati", "Two chapatis with beans."),
                SeedMenuItemSpec("Chapati Matumbo (2)", 90, "Chapati", "Two chapatis with matumbo."),
                SeedMenuItemSpec("Rice Beans", 70, "Rice", "Steamed rice with beans."),
                SeedMenuItemSpec("Rice Matumbo", 90, "Rice", "Steamed rice with matumbo.")
            )
        ),

        // 10. HILTON CAFE (Page 13)
        SeedHotelSpec(
            hotel = HotelEntity(
                name = "Hilton Cafe",
                category = "Campus Favorites",
                area = "Njokerio & Egerton",
                deliveryTime = "15-25 min",
                rating = "4.7",
                priceRange = "$",
                coverKey = "food_hero"
            ),
            items = listOf(
                SeedMenuItemSpec("Tea", 20, "Drinks", "Fresh brewed Kenyan tea."),
                SeedMenuItemSpec("Uji", 20, "Drinks", "Warm nutritious porridge."),
                SeedMenuItemSpec("Fresh milk", 40, "Drinks", "Fresh glass of warm milk."),
                SeedMenuItemSpec("Ndazi", 10, "Breakfast", "Warm sweet mandazi."),
                SeedMenuItemSpec("Chapati", 10, "Chapati", "Soft layered chapati."),
                SeedMenuItemSpec("Samosa", 10, "Breakfast", "Crispy spiced samosa."),
                SeedMenuItemSpec("Fried egg", 60, "Breakfast", "Freshly fried eggs."),
                SeedMenuItemSpec("Boiled egg", 35, "Breakfast", "Fresh boiled egg."),
                SeedMenuItemSpec("Smokie", 40, "Breakfast", "Hot grilled smokie."),
                SeedMenuItemSpec("Scrambled egg", 70, "Breakfast", "Fluffy scrambled eggs."),
                SeedMenuItemSpec("Beans", 20, "Sides & Extras", "Side portion of beans."),
                SeedMenuItemSpec("Dengu", 20, "Sides & Extras", "Side portion of green grams."),
                SeedMenuItemSpec("Plain rice", 40, "Rice", "Plain steamed white rice."),
                SeedMenuItemSpec("Plain ugali", 30, "Ugali", "Hot plain ugali."),
                SeedMenuItemSpec("Rice + dengu", 60, "Rice", "Steamed rice with ndengu."),
                SeedMenuItemSpec("Rice + beans", 60, "Rice", "Steamed rice with beans."),
                SeedMenuItemSpec("Rice + mayai", 100, "Rice", "Steamed rice with fried eggs."),
                SeedMenuItemSpec("Rice + matumbo", 100, "Rice", "Steamed rice with matumbo."),
                SeedMenuItemSpec("Rice + cabbage", 60, "Rice", "Steamed rice with cabbage."),
                SeedMenuItemSpec("Rice + sukuma", 60, "Rice", "Steamed rice with sukuma wiki."),
                SeedMenuItemSpec("Rice + omena", 80, "Rice", "Steamed rice with fried omena."),
                SeedMenuItemSpec("Rice + nyama", 120, "Rice", "Steamed rice with beef stew.", true),
                SeedMenuItemSpec("Ugali + sukuma", 50, "Ugali", "Ugali with sukuma wiki."),
                SeedMenuItemSpec("Ugali + cabbage", 50, "Ugali", "Ugali with sautéed cabbage."),
                SeedMenuItemSpec("Ugali + omena", 70, "Ugali", "Ugali with fried omena."),
                SeedMenuItemSpec("Ugali + matumbo", 90, "Ugali", "Ugali with matumbo."),
                SeedMenuItemSpec("Ugali + mayai", 100, "Ugali", "Ugali with fried eggs."),
                SeedMenuItemSpec("Ugali + nyama", 110, "Ugali", "Ugali with beef stew.", true),
                SeedMenuItemSpec("Pilau", 100, "Rice", "Fragrant spiced pilau.", true),
                SeedMenuItemSpec("Chips", 100, "Chips & Fast Food", "Crispy golden potato chips.")
            )
        ),

        // 11. CAMPUS BITE CENTRAL (Page 14)
        SeedHotelSpec(
            hotel = HotelEntity(
                name = "Campus Bite Central",
                category = "Student Deals",
                area = "Njokerio CBD",
                deliveryTime = "10-20 min",
                rating = "4.8",
                priceRange = "$",
                coverKey = "grill"
            ),
            items = listOf(
                SeedMenuItemSpec("Nyama Rice", 110, "Rice", "Steamed rice with tender beef stew.", true),
                SeedMenuItemSpec("Ugali Nyama", 100, "Ugali", "Hot ugali with tender beef stew.", true),
                SeedMenuItemSpec("Ugali Mayai (2 Eggs)", 90, "Ugali", "Ugali with two fried eggs."),
                SeedMenuItemSpec("Ugali Matumbo", 80, "Ugali", "Ugali with seasoned matumbo."),
                SeedMenuItemSpec("Beef Stew", 70, "Sides & Extras", "Rich Kenyan beef stew."),
                SeedMenuItemSpec("Ugali Sukuma / Cabbage", 50, "Ugali", "Ugali with sukuma or cabbage."),
                SeedMenuItemSpec("Ugali Plain", 40, "Ugali", "Plain hot ugali."),
                SeedMenuItemSpec("Chips (Fries)", 100, "Chips & Fast Food", "Crispy golden fries."),
                SeedMenuItemSpec("Pilau (Plain)", 60, "Rice", "Student-deal spiced pilau.", true),
                SeedMenuItemSpec("Plain Rice", 40, "Rice", "Plain steamed white rice."),
                SeedMenuItemSpec("Smokies", 40, "Breakfast", "Hot smokies with kachumbari."),
                SeedMenuItemSpec("Boiled Egg", 30, "Breakfast", "Fresh boiled egg."),
                SeedMenuItemSpec("Samosas", 30, "Breakfast", "Crispy savory samosas."),
                SeedMenuItemSpec("Chapati", 20, "Chapati", "Soft freshly rolled chapati."),
                SeedMenuItemSpec("Beans / Ndengu", 20, "Sides & Extras", "Side bowl of beans or ndengu."),
                SeedMenuItemSpec("Tea", 20, "Drinks", "Hot Kenyan milky tea.")
            )
        ),

        // 12. KING'ANG'I HOTEL (Page 15)
        SeedHotelSpec(
            hotel = HotelEntity(
                name = "King'ang'i Hotel",
                category = "Kenyan Classics",
                area = "Njokerio & Gate",
                deliveryTime = "15-25 min",
                rating = "4.8",
                priceRange = "$-$$",
                coverKey = "grill"
            ),
            items = listOf(
                // Rice Dishes
                SeedMenuItemSpec("Chips Kuku", 200, "Chips & Fast Food", "Crispy chips with roasted/fried chicken.", true),
                SeedMenuItemSpec("Rice Beef", 140, "Rice", "Steamed rice with rich beef stew.", true),
                SeedMenuItemSpec("Rice Kuku (Large)", 140, "Rice", "Large portion of rice & chicken."),
                SeedMenuItemSpec("Rice Kuku", 100, "Rice", "Steamed rice served with chicken."),
                SeedMenuItemSpec("Rice Mayai", 100, "Rice", "Steamed rice with fried eggs."),
                SeedMenuItemSpec("Pilau Special", 100, "Rice", "Special spiced beef pilau.", true),
                SeedMenuItemSpec("Rice Matumbo", 90, "Rice", "Steamed rice with matumbo."),
                SeedMenuItemSpec("Pilau Plain", 80, "Rice", "Fragrant spiced plain pilau."),
                SeedMenuItemSpec("Rice Special", 80, "Rice", "House special seasoned rice."),
                SeedMenuItemSpec("Rice Karanga", 80, "Rice", "Steamed rice with karanga stew."),
                SeedMenuItemSpec("Rice Kamande", 80, "Rice", "Steamed rice with kamande lentils."),
                SeedMenuItemSpec("Rice Minji", 80, "Rice", "Steamed rice with green peas."),
                SeedMenuItemSpec("Rice Cabbage", 60, "Rice", "Steamed rice with sautéed cabbage."),
                SeedMenuItemSpec("Rice Plain", 40, "Rice", "Plain steamed white rice."),
                // Ugali Dishes
                SeedMenuItemSpec("Ugali Kuku Managu (Large)", 150, "Ugali", "Large ugali with chicken & managu."),
                SeedMenuItemSpec("Ugali Fish", 150, "Ugali", "Hot ugali with whole fried fish.", true),
                SeedMenuItemSpec("Ugali Beef", 130, "Ugali", "Hot ugali with beef stew."),
                SeedMenuItemSpec("Ugali Kuku (Large)", 130, "Ugali", "Large ugali with chicken."),
                SeedMenuItemSpec("Ugali Kuku Managu", 110, "Ugali", "Ugali with chicken & traditional managu."),
                SeedMenuItemSpec("Ugali Kuku", 90, "Ugali", "Ugali served with chicken."),
                SeedMenuItemSpec("Ugali Mayai", 90, "Ugali", "Ugali served with fried eggs."),
                SeedMenuItemSpec("Ugali Matumbo", 80, "Ugali", "Ugali with seasoned matumbo."),
                SeedMenuItemSpec("Ugali Omena", 80, "Ugali", "Ugali with crispy fried omena."),
                SeedMenuItemSpec("Ugali Managu", 70, "Ugali", "Ugali with fresh managu greens."),
                SeedMenuItemSpec("Ugali Mix", 60, "Ugali", "Ugali with mixed vegetables."),
                SeedMenuItemSpec("Ugali Mboga", 50, "Ugali", "Ugali with fresh greens."),
                // Githeri & Mukimo
                SeedMenuItemSpec("Mukimo Special", 90, "Sides & Extras", "Mashed potatoes & greens special."),
                SeedMenuItemSpec("Githeri Special", 80, "Sides & Extras", "Loaded seasoned githeri special."),
                SeedMenuItemSpec("Mukimo", 70, "Sides & Extras", "Traditional Kenyan mukimo."),
                SeedMenuItemSpec("Githeri", 60, "Sides & Extras", "Hearty maize & beans githeri."),
                SeedMenuItemSpec("Matumbo Plain", 60, "Sides & Extras", "Side plate of matumbo."),
                // Snacks & Drinks
                SeedMenuItemSpec("Rolex", 80, "Breakfast", "Chapati rolled omelette (Rolex).", true),
                SeedMenuItemSpec("Fried Eggs (2)", 60, "Breakfast", "Two freshly fried eggs."),
                SeedMenuItemSpec("Ndazi", 10, "Breakfast", "Fresh warm mandazi."),
                SeedMenuItemSpec("White Coffee", 50, "Drinks", "Hot milky white coffee."),
                SeedMenuItemSpec("Soda (Regular)", 40, "Drinks", "Chilled soda bottle."),
                SeedMenuItemSpec("Soda (Small)", 20, "Drinks", "Chilled small soda."),
                SeedMenuItemSpec("Black Coffee", 30, "Drinks", "Fresh brewed black coffee."),
                SeedMenuItemSpec("Chai", 20, "Drinks", "Hot Kenyan milky tea."),
                SeedMenuItemSpec("Bone Soup", 10, "Drinks", "Rich warm beef bone soup."),
                // Extras & Sides
                SeedMenuItemSpec("Kamande", 40, "Sides & Extras", "Side bowl of kamande lentils."),
                SeedMenuItemSpec("Minji", 40, "Sides & Extras", "Side bowl of green peas."),
                SeedMenuItemSpec("Karanga", 40, "Sides & Extras", "Side bowl of karanga stew."),
                SeedMenuItemSpec("Special", 40, "Sides & Extras", "Side special sauce/stew."),
                SeedMenuItemSpec("Green Beans", 30, "Sides & Extras", "Side serving of green beans."),
                SeedMenuItemSpec("Chapati / Chapo", 20, "Chapati", "Soft freshly rolled chapati."),
                SeedMenuItemSpec("Ndengu", 20, "Sides & Extras", "Side bowl of green grams.")
            )
        )
    )
}
