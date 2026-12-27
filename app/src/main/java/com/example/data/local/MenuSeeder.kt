package com.example.data.local

/**
 * Seeds the complete authentic YANISUSHI menu extracted from all 18 original menu images.
 * Every price, name, description, and original image asset path matches the attached photos.
 * Items with ambiguous spellings, mismatched piece counts, or missing details on the printed
 * menu are flagged with needsReview = true so the manager can verify them in Admin.
 */
object MenuSeeder {

    const val RESTAURANT_NAME = "YANISUSHI"
    const val RESTAURANT_SLOGAN = "Eat Clean, Roll Fresh"
    const val RESTAURANT_ADDRESS = "LOT ENNASR 379 BENGUERIR"
    const val RESTAURANT_WHATSAPP = "+212 660250449"
    const val RESTAURANT_PHONE = "05 25 66 66 59"
    const val RESTAURANT_EMAIL = "yanisushi.ma@gmail.com"
    const val RESTAURANT_SOCIAL = "yanisushi.ma"

    suspend fun ensureSeeded(categoryDao: CategoryDao, productDao: ProductDao) {
        if (categoryDao.count() > 0) return

        val categorySpecs = listOf(
            CategoryEntity(slug = "california", nameFr = "California Rolls", nameAr = "كاليفورنيا رولز", subtitleFr = "4 PCS", heroImagePath = "asset:menu/cali_cream_cheese.jpg", sortOrder = 1),
            CategoryEntity(slug = "special_yanisushi", nameFr = "Special Yanisushi", nameAr = "سبيسيال يانيسوشي", subtitleFr = "4 PCS", heroImagePath = "asset:menu/spec_speciale_salmon.jpg", sortOrder = 2),
            CategoryEntity(slug = "makis", nameFr = "Makis", nameAr = "ماكي", subtitleFr = "6 PCS", heroImagePath = "asset:menu/maki_saumon_avocat.jpg", sortOrder = 3),
            CategoryEntity(slug = "aromaki", nameFr = "Aromaki", nameAr = "أروماكي", subtitleFr = "6 PCS", heroImagePath = "asset:menu/aro_yanisushi.jpg", sortOrder = 4),
            CategoryEntity(slug = "fry_rolls", nameFr = "Fry Rolls", nameAr = "فراي رولز", subtitleFr = "7 PCS", heroImagePath = "asset:menu/fry_hero.jpg", sortOrder = 5),
            CategoryEntity(slug = "tacos", nameFr = "Tacos", nameAr = "تاكوس سوشي", subtitleFr = "2 PCS", heroImagePath = "asset:menu/tacos_hero.jpg", sortOrder = 6),
            CategoryEntity(slug = "nigiri", nameFr = "Nigiri", nameAr = "نيجيري", subtitleFr = "2 PCS", heroImagePath = "asset:menu/nigiri_hero.jpg", sortOrder = 7),
            CategoryEntity(slug = "sashimi", nameFr = "Sashimi", nameAr = "ساشيمي", subtitleFr = "4–6 PCS", heroImagePath = "asset:menu/sashimi_hero.jpg", sortOrder = 8),
            CategoryEntity(slug = "chirashi", nameFr = "Chirashi", nameAr = "تشيراشي", subtitleFr = "Fraîcheur & Saveurs", heroImagePath = "asset:menu/chirashi_hero.jpg", sortOrder = 9),
            CategoryEntity(slug = "box_plateaux", nameFr = "Box & Plateaux", nameAr = "بوكس وبلاتوهات", subtitleFr = "12–100 PCS", heroImagePath = "asset:menu/box_boat_hero.jpg", sortOrder = 10),
            CategoryEntity(slug = "brochettes", nameFr = "Brochettes", nameAr = "بروشيت", subtitleFr = "3 PCS", heroImagePath = "asset:menu/brochette_hero.jpg", sortOrder = 11),
            CategoryEntity(slug = "starters", nameFr = "Starters", nameAr = "مقبلات", subtitleFr = "Fraîcheur & Saveurs", heroImagePath = "asset:menu/starter_hero.jpg", sortOrder = 12),
            CategoryEntity(slug = "soupes", nameFr = "Soupes", nameAr = "شوربات", subtitleFr = "Chaudes & Réconfortantes", heroImagePath = "asset:menu/soupe_hero.jpg", sortOrder = 13),
            CategoryEntity(slug = "salades", nameFr = "Salades", nameAr = "سلطات", subtitleFr = "Fraîcheur & Saveurs", heroImagePath = "asset:menu/salade_hero.jpg", sortOrder = 14),
            CategoryEntity(slug = "tartares", nameFr = "Tartares", nameAr = "تارتار", subtitleFr = "Au riz & quinoa", heroImagePath = "asset:menu/tartare_hero.jpg", sortOrder = 15),
            CategoryEntity(slug = "poke_bowl", nameFr = "Poke Bowl", nameAr = "بوكي بول", subtitleFr = "POKE BOWLE", heroImagePath = "asset:menu/poke_hero.jpg", sortOrder = 16),
            CategoryEntity(slug = "bento", nameFr = "Bento & Kid's", nameAr = "بينتو وقائمة الأطفال", subtitleFr = "Midi – 15h00", heroImagePath = "asset:menu/bento_hero.jpg", sortOrder = 17),
            CategoryEntity(slug = "kitchen_thai", nameFr = "Kitchen Thai", nameAr = "مطبخ تايلاندي", subtitleFr = "Saveurs de Thaïlande", heroImagePath = "asset:menu/thai_hero.jpg", sortOrder = 18),
            CategoryEntity(slug = "wok_special", nameFr = "Wok Special", nameAr = "ووك سبيسيال", subtitleFr = "Plaisir généreux", heroImagePath = "asset:menu/wok_lok_lak.jpg", sortOrder = 19),
            CategoryEntity(slug = "desserts", nameFr = "Desserts", nameAr = "حلويات", subtitleFr = "Touche sucrée", heroImagePath = "asset:menu/des_cheesecake.jpg", sortOrder = 20),
            CategoryEntity(slug = "jus", nameFr = "Jus", nameAr = "عصائر", subtitleFr = "Frais", heroImagePath = "asset:menu/jus_hero.jpg", sortOrder = 21),
            CategoryEntity(slug = "cafe", nameFr = "Café", nameAr = "قهوة", subtitleFr = "Boissons chaudes", heroImagePath = "asset:menu/cafe_hero.jpg", sortOrder = 22),
            CategoryEntity(slug = "softs", nameFr = "Softs", nameAr = "مشروبات غازية وماء", subtitleFr = "Fraîches", heroImagePath = "asset:menu/soft_hero.jpg", sortOrder = 23)
        )

        val ids = mutableMapOf<String, Long>()
        for (cat in categorySpecs) {
            val inserted = categoryDao.insertIgnore(cat)
            ids[cat.slug] = if (inserted > 0) inserted else (categoryDao.getIdBySlug(cat.slug) ?: continue)
        }

        val allProducts = buildList {
            fun addItem(
                cat: String,
                nameFr: String,
                price: Int,
                img: String,
                desc: String = "",
                portion: String = "",
                nameAr: String = "",
                review: Boolean = false,
                reviewNote: String = "",
                order: Int = size
            ) {
                val cid = ids[cat] ?: return
                add(
                    ProductEntity(
                        categoryId = cid,
                        nameFr = nameFr,
                        nameAr = nameAr,
                        descriptionFr = desc,
                        priceMad = price,
                        imagePath = "asset:menu/$img",
                        portionLabel = portion,
                        isAvailable = true,
                        needsReview = review,
                        reviewNote = reviewNote,
                        sortOrder = order
                    )
                )
            }

            // 1. CALIFORNIA ROLLS (WA0041) - 4 PCS
            addItem("california", "Saumon Cheese", 50, "cali_saumon_cheese.jpg", "Saumon, cream cheese", "4 PCS")
            addItem("california", "Sato", 45, "cali_sato.jpg", "Saumon, avocat, gambas, oignons frits", "4 PCS")
            addItem("california", "Cream Cheese", 50, "cali_cream_cheese.jpg", "Saumon, surimi, avocat, cream cheese", "4 PCS")
            addItem("california", "Tiger Roll", 50, "cali_tiger_roll.jpg", "Gambas, avocat, tobiko, cream cheese", "4 PCS")
            addItem("california", "Shaki Yaki", 40, "cali_shaki_yaki.jpg", "Saumon cuit, avocat, tobiko", "4 PCS")
            addItem("california", "Ebi Fry", 40, "cali_ebi_fry.jpg", "Gambas panées, avocat, ciboulette", "4 PCS")
            addItem("california", "Saumon Avocat", 45, "cali_saumon_avocat.jpg", "Saumon, avocat", "4 PCS")
            addItem("california", "Spicy Tuna", 45, "cali_spicy_tuna.jpg", "Thon, avocat, shichimi, sésame", "4 PCS")
            addItem("california", "Tuna Épinard", 50, "cali_tuna_epinard.jpg", "Thon épicé, tobiko, épinard", "4 PCS")
            addItem("california", "Avocado", 50, "cali_avocat.jpg", "Saumon, avocat, cream cheese", "4 PCS")

            // 2. SPECIAL YANISUSHI (WA0041) - 4 PCS
            addItem("special_yanisushi", "Wakame Roll", 55, "spec_wakame_roll.jpg", "Saumon braisé, gambas, surimi pané, avocat, wakame", "4 PCS")
            addItem("special_yanisushi", "Exotic Roll", 55, "spec_exotic_roll.jpg", "Saumon cuit, mangue, avocat, concombre", "4 PCS")
            addItem("special_yanisushi", "Spéciale Salmon", 65, "spec_speciale_salmon.jpg", "Saumon flambé, saumon mariné, avocat, cream cheese", "4 PCS")
            addItem("special_yanisushi", "Mango Roll", 60, "spec_mango_roll.jpg", "Gambas panées, crabe, cream cheese, saumon, mangue", "4 PCS")
            addItem("special_yanisushi", "Ebi Roll", 65, "spec_ebi_roll.jpg", "Saumon pané, gambas panées, ebi, cream cheese", "4 PCS")
            addItem("special_yanisushi", "Sunshine", 65, "spec_sunshine.jpg", "Saumon, cheddar, crabe, ciboulette, tobiko, surimi et gambas panées", "4 PCS")
            addItem("special_yanisushi", "Avocado Roll", 60, "spec_avocado_roll.jpg", "Saumon, gambas, avocat, cream cheese", "4 PCS")

            // 3. MAKIS (WA0048) - 6 PCS
            addItem("makis", "Maki Saumon Avocat", 40, "maki_saumon_avocat.jpg", "Saumon, avocat", "6 PCS")
            addItem("makis", "Maki Saumon Cheese", 40, "maki_saumon_cheese.jpg", "Saumon, cream cheese", "6 PCS")
            addItem("makis", "Maki Mango", 35, "maki_mango.jpg", "Mangue", "6 PCS")
            addItem("makis", "Maki Thon Rouge", 35, "maki_thon_rouge.jpg", "Thon rouge", "6 PCS")
            addItem("makis", "Maki Crevette Cheese", 40, "maki_crevette_cheese.jpg", "Crevette, cream cheese", "6 PCS")
            addItem("makis", "Maki Avocat", 25, "maki_avocat.jpg", "Avocat", "6 PCS")
            addItem("makis", "Maki Surimi Cheese", 30, "maki_surimi_cheese.jpg", "Surimi, cream cheese", "6 PCS")
            addItem("makis", "Maki Concombre", 20, "maki_concombre.jpg", "Concombre", "6 PCS")

            // 4. AROMAKI (WA0048) - 6 PCS
            addItem("aromaki", "Aromaki Saumon Mangue", 65, "aro_saumon_mangue.jpg", "Saumon, mangue, crabe, cream cheese, tobiko", "6 PCS")
            addItem("aromaki", "Aromaki Saumon Cuit", 65, "aro_saumon_cuit.jpg", "Saumon cuit, surimi pané, tobiko, gambas panées, cream cheese", "6 PCS")
            addItem("aromaki", "Aromaki Crevette Saumon", 65, "aro_crevette_saumon.jpg", "Gambas panées, saumon, avocat, cream cheese, tobiko, salade", "6 PCS")
            addItem("aromaki", "Aromaki Yanisushi", 70, "aro_yanisushi.jpg", "Saumon, basilic, gambas, avocat, cream cheese, tobiko", "6 PCS")
            addItem("aromaki", "Aromaki Crevette", 60, "aro_crevette.jpg", "Gambas panées, surimi, avocat, cream cheese, tobiko", "6 PCS")

            // 5. FRY ROLLS (WA0045) - 7 PCS
            addItem("fry_rolls", "Dragon Eye", 60, "fry_hero.jpg", "Saumon, poireaux, ciboulette", "7 PCS")
            addItem("fry_rolls", "Fry Ebi Fry", 60, "fry_hero.jpg", "Gambas panées, avocat, cream cheese", "7 PCS")
            addItem("fry_rolls", "Chicken Fry", 55, "fry_hero.jpg", "Poulet pané, ciboulette, parmesan", "7 PCS")
            addItem("fry_rolls", "Crispy Roll", 65, "fry_hero.jpg", "Galette de riz, surimi, crabe, gambas panées, cream cheese", "7 PCS")
            addItem("fry_rolls", "Ebi Fry (Fry Roll)", 55, "fry_hero.jpg", "Gambas panées, cream cheese", "7 PCS")
            addItem("fry_rolls", "Crunchy Saumon", 65, "fry_hero.jpg", "Galette de riz, saumon, avocat, surimi, cream cheese", "7 PCS")
            addItem("fry_rolls", "Pizza Royale", 80, "fry_hero.jpg", "Saumon, daurade, crevettes, avocat, mozzarella", "6 PCS", review = true, reviewNote = "Indiquée 6 PCS dans la section Fry Rolls (7 PCS)")

            // 6. TACOS (WA0045) - 2 PCS
            addItem("tacos", "Tacos Saumon Avocat", 45, "tacos_hero.jpg", "Tacos sushi au saumon et avocat", "2 PCS")
            addItem("tacos", "Tacos Thon Avocat", 55, "tacos_hero.jpg", "Tacos sushi au thon et avocat", "2 PCS")
            addItem("tacos", "Tacos Crevettes Mangue", 55, "tacos_hero.jpg", "Tacos sushi aux crevettes et mangue", "2 PCS")
            addItem("tacos", "Tacos Mixte 3PCs", 80, "tacos_hero.jpg", "Assortiment Tacos mixte", "3 PCS", review = true, reviewNote = "En-tête Tacos indique 2PCS, cet article indique 3PCs")

            // 7. NIGIRI (WA0055) - 2 PCS
            addItem("nigiri", "Nigiri Thon rouge", 35, "nigiri_hero.jpg", "", "2 PCS")
            addItem("nigiri", "Nigiri Saumon braisé", 35, "nigiri_hero.jpg", "", "2 PCS")
            addItem("nigiri", "Nigiri Ebi", 35, "nigiri_hero.jpg", "", "2 PCS")
            addItem("nigiri", "Nigiri Saumon", 35, "nigiri_hero.jpg", "", "2 PCS")
            addItem("nigiri", "Nigiri Daurade", 35, "nigiri_hero.jpg", "", "2 PCS")
            addItem("nigiri", "Nigiri Saumon avocat", 35, "nigiri_hero.jpg", "", "2 PCS")

            // 8. SASHIMI (WA0053)
            addItem("sashimi", "Sashimi Saumon", 60, "sashimi_hero.jpg", "Saumon frais, avocat, ciboulette et sauce maison.", "4 pcs")
            addItem("sashimi", "Sashimi Thon", 65, "sashimi_hero.jpg", "Thon frais, avocat, sésame, ciboulette et sauce maison.", "4 pcs")
            addItem("sashimi", "Sashimi Daurade", 60, "sashimi_hero.jpg", "Daurade fraîche, avocat, sésame, ciboulette et sauce maison.", "4 pcs")
            addItem("sashimi", "Sashimi Mixte", 80, "sashimi_hero.jpg", "Assortiment de saumon, thon et daurade, avocat, sésame, ciboulette et sauce maison.", "6 pcs")

            // 9. CHIRASHI (WA0052)
            addItem("chirashi", "Chirashi Saumon", 60, "chirashi_hero.jpg", "Saumon frais, avocat, ciboulette et sauce maison.")
            addItem("chirashi", "Chirashi Thon Rouge", 65, "chirashi_hero.jpg", "Thon frais, avocat, sésame, ciboulette et sauce maison.")
            addItem("chirashi", "Chirashi Mixte", 75, "chirashi_hero.jpg", "Saumon et thon, avocat, sésame, ciboulette et sauce maison.")

            // 10. BOX & PLATEAUX (WA0043)
            addItem("box_plateaux", "Tokyo Fusion Mix", 95, "box_boat_hero.jpg", "Cream Cheese 4 pcs, Ebi Fry 7 pcs, Nigiri Saumon 1 pc", "12 PCS")
            addItem("box_plateaux", "Yanisushi Box", 360, "box_boat_hero.jpg", "Aromaki Yanisushi 6 pcs, Saumon cheese 6 pcs, Avocado 4 pcs, Spicy Thona 4 pcs, Cream cheese 4 pcs, Fry Ebi fry 7 pcs, Ebi Fry 4 pcs, Nigi Saumon Avocat 1 pc", "36 PCS", review = true, reviewNote = "Orthographe à vérifier sur la carte : 'Spicy Thona' / 'Nigi Saumon Avocat'")
            addItem("box_plateaux", "Sakura Fry Rolls", 120, "box_boat_hero.jpg", "Ebi Fry 7 pcs, Dragon Eye 7 pcs, Cheesy Ball 2 pcs", "16 PCS")
            addItem("box_plateaux", "Samurai Selection", 140, "box_boat_hero.jpg", "Chicken Fry 7 pcs, California Saumon Avocat 4 pcs, California Ebi Fry 4 pcs, Nigiri 1 pc", "16 PCS")
            addItem("box_plateaux", "Dragon Deluxe Set", 210, "box_boat_hero.jpg", "Maki Saumon Cheese 6 pcs, California Shaki Yaki 4 pcs, California Avocado 4 pcs, Ebi Fry 7 pcs, Sashimi Saumon 3 pcs", "24 PCS")
            addItem("box_plateaux", "Ocean Fresh Combo", 360, "box_boat_hero.jpg", "California Ebi Fry 4 pcs, Sashimi Saumon 4 pcs, California Cream Cheese 4 pcs, Gambas Fancènes 5 pcs, Maki Crevettes Cheese 6 pcs, Aromaki Saumon Cuit 6 pcs", "36 PCS", review = true, reviewNote = "Somme listée = 29 pcs vs titre 36 PCS ; 'Gambas Fancènes' à vérifier")
            addItem("box_plateaux", "Plateau 40 PCS", 390, "box_boat_hero.jpg", "Assortiment 40 pièces", "40 PCS", review = true, reviewNote = "Composition exacte non détaillée sur la carte")
            addItem("box_plateaux", "Plateau 50 PCS", 450, "box_boat_hero.jpg", "Assortiment 50 pièces", "50 PCS", review = true, reviewNote = "Composition exacte non détaillée sur la carte")
            addItem("box_plateaux", "Plateau 60 PCS", 540, "box_boat_hero.jpg", "Assortiment 60 pièces", "60 PCS", review = true, reviewNote = "Composition exacte non détaillée sur la carte")
            addItem("box_plateaux", "Plateau 80 PCS", 720, "box_boat_hero.jpg", "Assortiment 80 pièces", "80 PCS", review = true, reviewNote = "Composition exacte non détaillée sur la carte")
            addItem("box_plateaux", "Plateau 100 PCS", 900, "box_boat_hero.jpg", "Assortiment 100 pièces", "100 PCS", review = true, reviewNote = "Composition exacte non détaillée sur la carte")

            // 11. BROCHETTES (WA0043) - 3 PCS
            addItem("brochettes", "Shaki Yaki (Saumon)", 55, "brochette_hero.jpg", "Carré de saumon sauce Teriyaki", "3 PCS")
            addItem("brochettes", "Fromag Chaplure", 55, "brochette_hero.jpg", "Fromage pané", "3 PCS", review = true, reviewNote = "Orthographe originale : 'FROMAG CHAPLURE'")
            addItem("brochettes", "Chicken Satay", 60, "brochette_hero.jpg", "Blanc de poulet sauce cacahuètes", "3 PCS")
            addItem("brochettes", "Boeuf Fromag", 60, "brochette_hero.jpg", "Beuf avec sauce Teriyaki", "3 PCS", review = true, reviewNote = "Orthographe originale : 'BOEUF FROMAG / Beuf'")
            addItem("brochettes", "Boeuf Fromagie Pané", 60, "brochette_hero.jpg", "Beuf pané sauce Teriyaki", "3 PCS", review = true, reviewNote = "Orthographe originale : 'FROMAGIE PANÉ / Beuf'")

            // 12. STARTERS (WA0049)
            addItem("starters", "Nems aux épinards — Poulet", 45, "starter_hero.jpg", "Nems aux épinards au poulet", "3 pcs")
            addItem("starters", "Nems aux épinards — Crevettes", 50, "starter_hero.jpg", "Nems aux épinards aux crevettes", "3 pcs")
            addItem("starters", "Gambas Panées", 50, "starter_hero.jpg", "Gambas panées", "5 pcs")
            addItem("starters", "Croquettes Fromage — Poulet & Fromage", 55, "starter_hero.jpg", "Poulet & fromage", "4 pcs")
            addItem("starters", "Croquettes Fromage — Saumon & Fromage", 55, "starter_hero.jpg", "Saumon & fromage", "4 pcs")
            addItem("starters", "Edamame", 40, "starter_hero.jpg", "Fèves de soja japonaises légèrement salées")
            addItem("starters", "Dim Sum — Poulet", 45, "starter_hero.jpg", "Dim Sum au poulet", "4 pcs")
            addItem("starters", "Dim Sum — Crevettes", 55, "starter_hero.jpg", "Dim Sum aux crevettes", "4 pcs")
            addItem("starters", "Rouleaux de printemps — Saumon avocat", 40, "starter_hero.jpg", "Saumon avocat", "2 pcs")
            addItem("starters", "Rouleaux de printemps — Poulet", 40, "starter_hero.jpg", "Poulet", "2 pcs")
            addItem("starters", "Rouleaux de printemps — Crevettes mango", 40, "starter_hero.jpg", "Crevettes mango", "2 pcs")
            addItem("starters", "Cheesy Ball — Poulet", 55, "starter_hero.jpg", "Poulet", "5 pcs")
            addItem("starters", "Cheesy Ball — Crevettes", 65, "starter_hero.jpg", "Crevettes", "5 pcs")

            // 13. SOUPES (WA0042)
            addItem("soupes", "Soupe Tom Yum aux Gambas", 60, "soupe_hero.jpg", "Oignons, champignons, tomates, céleri, coriandre et citronnelle.")
            addItem("soupes", "Soupe Miso au Saumon", 30, "soupe_hero.jpg", "Wakame, shiitaké, poireaux et saumon.")
            addItem("soupes", "Soupe Tom Kha Kai au Poulet", 60, "soupe_hero.jpg", "Lait de coco, oignons, champignons, tomates, coriandre et citronnelle.")
            addItem("soupes", "Soupe Vietnamienne aux Fruits de Mer", 70, "soupe_hero.jpg", "Champignons, oignons, céleri, coriandre, shiitaké, gingembre, ail et étoile d'anis.")

            // 14. SALADES (WA0054)
            addItem("salades", "Salade yum woon sen", 50, "salade_hero.jpg", "Vermicelles, poulet et gambas. Oignons, tomates cerises, concombre, carottes, céleri, coriandre, ciboulette, poudre de riz, champignons noirs et menthe fraîche.")
            addItem("salades", "Salade wakame spéciale", 40, "salade_hero.jpg", "Saumon, avocat, surimi et graines de sésame.")
            addItem("salades", "Salade avocat crevettes pané", 65, "salade_hero.jpg", "Salade verte, avocat, crevettes et sauce maison.")
            addItem("salades", "Salade de choux", 30, "salade_hero.jpg", "Chou blanc, carottes et sauce mayonnaise.")
            addItem("salades", "Salade poulet pané", 55, "salade_hero.jpg", "Poulet pané, salade verte, avocat et sauce maison.")
            addItem("salades", "Salade fruits de saison & gambas", 50, "salade_hero.jpg", "Fruits de saison frais accompagnés de gambas.")

            // 15. TARTARES (WA0050)
            addItem("tartares", "Tartare avocat & saumon", 70, "tartare_hero.jpg", "Saumon frais, avocat, oignons rouges, ciboulette et sauce maison.")
            addItem("tartares", "Tartare avocat & thon", 70, "tartare_hero.jpg", "Thon frais, avocat, sésame, ciboulette et sauce maison.")
            addItem("tartares", "Tartare gambas & mangue", 75, "tartare_hero.jpg", "Gambas marinées, mangue fraîche, ciboulette et sauce maison.")
            addItem("tartares", "Tartare saumon, avocat & crabe", 85, "tartare_hero.jpg", "Saumon frais, avocat, chair de crabe, ciboulette et sauce maison.")

            // 16. POKE BOWLE (WA0056)
            addItem("poke_bowl", "Poke Bowl Saumon", 95, "poke_hero.jpg", "Saumon, avocat, edamame, mango, wakami")
            addItem("poke_bowl", "Poke Bowl Gambas Pané", 110, "poke_hero.jpg", "Gambas pané, mango, concombre, avocat, brocolis")
            addItem("poke_bowl", "Exotic Poke Bowl", 120, "poke_hero.jpg", "Saumon, gambas, ananas, mango, avocat, wakami")

            // 17. BENTO & KID'S MENU (WA0057)
            addItem("bento", "Bento Étudiant", 49, "bento_hero.jpg", "Riz sauté au poulet / 1pc nems / maki saumon", "12h–15h")
            addItem("bento", "Bento A", 69, "bento_hero.jpg", "1pc Nems crevette / salade gambas avocat / 6pc maki avocat / nouilles sauté au poulet", "12h–15h")
            addItem("bento", "Bento B", 75, "bento_hero.jpg", "4pc California ebi tempura / salade wakami / maki avocat / 2pc gambas pané", "12h–15h")
            addItem("bento", "Bento C", 85, "bento_hero.jpg", "Wok crevettes / 4pc cream cheese / 2pc nigiri saumon / 2pc cheesy ball", "12h–15h")
            addItem("bento", "Bento D", 90, "bento_hero.jpg", "Riz fruit de mer / 2pc croquettes poulet / 4pc California saumon avocat / 1pc prouchette saumon", "12h–15h", review = true, reviewNote = "Orthographe originale : 'prouchette saumon' ; horaire 12h–15h00")
            addItem("bento", "Kid's Menu", 85, "kids_hero.jpg", "Riz thai poulet, 2 cheesy ball, 2 makis crevettes cheese, salade de fruits de saison")

            // 18. KITCHEN THAI (WA0040)
            val rizDesc = "Poivrons mixés, carotte, oignon"
            addItem("kitchen_thai", "Riz sautés — Poulet", 55, "thai_hero.jpg", rizDesc)
            addItem("kitchen_thai", "Riz sautés — Bœuf", 60, "thai_hero.jpg", rizDesc)
            addItem("kitchen_thai", "Riz sautés — Gambas", 70, "thai_hero.jpg", rizDesc)
            addItem("kitchen_thai", "Riz sautés — Fruit de mer", 85, "thai_hero.jpg", rizDesc)

            val wokDesc = "Carotte, bamboo maïs épis, champignon par., champignon noir, courgettes, poivrons, oignons, chou blanc, brocolis. Base: Riz ou Nouilles. Sauces: Dragon (salé), Sakura (sucré), Spicy Tokyo."
            addItem("kitchen_thai", "Wok — Légume", 50, "thai_hero.jpg", wokDesc)
            addItem("kitchen_thai", "Wok — Poulet", 55, "thai_hero.jpg", wokDesc)
            addItem("kitchen_thai", "Wok — Bœuf", 60, "thai_hero.jpg", wokDesc)
            addItem("kitchen_thai", "Wok — Gambas", 70, "thai_hero.jpg", wokDesc)
            addItem("kitchen_thai", "Wok — Fruit de mer", 85, "thai_hero.jpg", wokDesc)

            val nouillesDesc = "Carotte, chou blanc, oignons, gingembre, cacahuètes"
            addItem("kitchen_thai", "Nouilles sautées — Poulet", 55, "thai_hero.jpg", nouillesDesc)
            addItem("kitchen_thai", "Nouilles sautées — Bœuf", 65, "thai_hero.jpg", nouillesDesc)
            addItem("kitchen_thai", "Nouilles sautées — Gambas", 75, "thai_hero.jpg", nouillesDesc)
            addItem("kitchen_thai", "Nouilles sautées — Fruit de mer", 90, "thai_hero.jpg", nouillesDesc)

            val padThaiDesc = "Carotte, chou blanc, oignons, cacahuètes, œuf plat"
            addItem("kitchen_thai", "Pad thaï — Poulet", 60, "thai_hero.jpg", padThaiDesc)
            addItem("kitchen_thai", "Pad thaï — Bœuf", 75, "thai_hero.jpg", padThaiDesc)
            addItem("kitchen_thai", "Pad thaï — Gambas", 80, "thai_hero.jpg", padThaiDesc)
            addItem("kitchen_thai", "Pad thaï — Fruit de mer", 95, "thai_hero.jpg", padThaiDesc)

            val vermDesc = "Carotte, champignon par., tomate cerises, champignon noir, courgettes, oignons, chou blanc, brocolis"
            addItem("kitchen_thai", "Sauté vermicelles — Poulet", 55, "thai_hero.jpg", vermDesc)
            addItem("kitchen_thai", "Sauté vermicelles — Bœuf", 65, "thai_hero.jpg", vermDesc)
            addItem("kitchen_thai", "Sauté vermicelles — Gambas", 75, "thai_hero.jpg", vermDesc)
            addItem("kitchen_thai", "Sauté vermicelles — Fruit de mer", 90, "thai_hero.jpg", vermDesc)

            addItem("kitchen_thai", "Ramène — Bœuf", 80, "thai_hero.jpg", "Ramen au bœuf", review = true, reviewNote = "Orthographe originale : 'Ramène'")
            addItem("kitchen_thai", "Ramène — Poulet", 70, "thai_hero.jpg", "Ramen au poulet", review = true, reviewNote = "Orthographe originale : 'Ramène'")

            val curryDesc = "Rouge / Vert / Jaune. Carotte, bamboo, champignon par., champignon noir, courgettes, poivrons, brocolis."
            addItem("kitchen_thai", "Curry thaï avec riz — Poulet", 60, "thai_hero.jpg", curryDesc)
            addItem("kitchen_thai", "Curry thaï avec riz — Bœuf", 70, "thai_hero.jpg", curryDesc)
            addItem("kitchen_thai", "Curry thaï avec riz — Gambas", 80, "thai_hero.jpg", curryDesc)

            // 19. WOK SPECIAL (WA0047)
            addItem("wok_special", "Wok Bœuf Lok Lak (riz)", 120, "wok_lok_lak.jpg", "Oignon, tomate, riz mariné, œuf")
            addItem("wok_special", "Wok Poulet Pané Acajou (riz)", 95, "wok_poulet_acajou.jpg", "Acajou, courgettes, champignons, poivrons mixés, oignons, tomates")
            addItem("wok_special", "Wok Bœuf Basilic Épicé (riz)", 120, "wok_boeuf_basilic.jpg", "Poivrons vert, oignons, champignons noir, champignons frais, basilic, piment")
            addItem("wok_special", "Wok Spécial Fruits de mer (riz)", 120, "wok_fruits_mer.jpg", "Champignons noir, champignons frais, oignons, champignons shiitake")

            // 20. DESSERTS (WA0044)
            addItem("desserts", "Tiramisu", 45, "des_tiramisu.jpg")
            addItem("desserts", "Brownie", 50, "des_brownie.jpg")
            addItem("desserts", "Cheesecake", 50, "des_cheesecake.jpg")
            addItem("desserts", "Banoffee pie", 50, "des_banoffee.jpg")
            addItem("desserts", "Thai mango sticky rice", 50, "des_mango_sticky.jpg")
            addItem("desserts", "Fondant au chocolat (25min)", 55, "des_fondant.jpg", "Temps de préparation : 25 min")
            addItem("desserts", "Salade de fruits de saison", 40, "des_salade_fruits.jpg")

            // 21. JUS (WA0039)
            addItem("jus", "Jus d'orange", 15, "jus_hero.jpg")
            addItem("jus", "Jus de citron à la menthe", 18, "jus_hero.jpg")
            addItem("jus", "Jus de citron au gingembre", 18, "jus_hero.jpg")
            addItem("jus", "Jus de mangue", 20, "jus_hero.jpg")
            addItem("jus", "Jus de carotte orange gingembre", 25, "jus_hero.jpg")
            addItem("jus", "Jus d'ananas", 25, "jus_hero.jpg")
            addItem("jus", "Jus de citron", 18, "jus_hero.jpg")

            // 22. CAFE (WA0039)
            addItem("cafe", "Espresso (Eau)", 18, "cafe_hero.jpg")
            addItem("cafe", "Double Espresso (Eau)", 20, "cafe_hero.jpg")
            addItem("cafe", "Café Allongé (Eau)", 20, "cafe_hero.jpg")

            // 23. SOFTS (WA0039)
            addItem("softs", "Eau Minérale 0.33 L", 5, "soft_hero.jpg")
            addItem("softs", "Eau Minérale 0.5 L", 7, "soft_hero.jpg")
            addItem("softs", "Eau Minérale 1.5 L", 12, "soft_hero.jpg")
            addItem("softs", "Soda 0.25 L", 12, "soft_hero.jpg")
            addItem("softs", "Soda 0.33 L", 16, "soft_hero.jpg", review = true, reviewNote = "Même prix (16 DH) que Soda 0.5 L sur la carte")
            addItem("softs", "Soda 0.5 L", 16, "soft_hero.jpg", review = true, reviewNote = "Même prix (16 DH) que Soda 0.33 L sur la carte")
        }

        productDao.insertAll(allProducts)
    }
}
