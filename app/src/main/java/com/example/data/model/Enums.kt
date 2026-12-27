package com.example.data.model

enum class AppLanguage(val code: String) {
    FR("fr"),
    AR("ar");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            entries.firstOrNull { it.code == code } ?: FR
    }
}

enum class OrderType {
    SUR_PLACE,
    A_EMPORTER,
    LIVRAISON
}

enum class OrderStatus {
    NOUVEAU,
    EN_PREPARATION,
    PRET,
    LIVRE,
    ANNULE
}

enum class AppTab {
    POS,
    KITCHEN,
    ORDERS,
    ADMIN,
    SETTINGS
}

enum class AdminSubTab {
    DASHBOARD,
    PRODUCTS,
    CATEGORIES,
    REVIEW
}
