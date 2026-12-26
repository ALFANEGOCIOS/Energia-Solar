package com.example.data

import androidx.annotation.DrawableRes
import com.example.R

enum class HouseModel(
    val id: String,
    val label: String,
    val subtitle: String,
    @DrawableRes val drawableRes: Int
) {
    MODERN(
        id = "modern",
        label = "Moderna",
        subtitle = "Casa blanca con garaje",
        drawableRes = R.drawable.img_solar_house_hero_1798243632394
    ),
    COLONIAL(
        id = "colonial",
        label = "Colonial",
        subtitle = "Portal clásico cubano",
        drawableRes = R.drawable.img_solar_house_colonial_1798244444612
    ),
    BUSINESS(
        id = "business",
        label = "Negocio",
        subtitle = "Terraza 2 plantas",
        drawableRes = R.drawable.img_solar_house_business_1798244444890
    );

    companion object {
        fun fromId(id: String?): HouseModel =
            entries.firstOrNull { it.id == id } ?: MODERN
    }
}

enum class AppCurrency(val code: String, val symbol: String, val label: String) {
    USD("USD", "$", "Dólar (USD)"),
    CUP("CUP", "CUP ", "Peso Cubano (CUP)"),
    EUR("EUR", "€", "Euro (EUR)")
}

data class CurrencySettings(
    val active: AppCurrency = AppCurrency.USD,
    val cupPerUsd: Double = 320.0,
    val eurPerUsd: Double = 0.92
) {
    fun convertFromUsd(amountUsd: Double): Double = when (active) {
        AppCurrency.USD -> amountUsd
        AppCurrency.CUP -> amountUsd * cupPerUsd
        AppCurrency.EUR -> amountUsd * eurPerUsd
    }

    fun format(amountUsd: Double, decimals: Int = if (active == AppCurrency.CUP) 0 else 2): String {
        val value = convertFromUsd(amountUsd)
        val formatted = if (decimals == 0) {
            "%,.0f".format(value).replace(',', ' ')
        } else {
            "%,.${decimals}f".format(value)
        }
        return when (active) {
            AppCurrency.USD -> "$$formatted"
            AppCurrency.CUP -> "$formatted CUP"
            AppCurrency.EUR -> "€$formatted"
        }
    }
}

data class CubaProvince(
    val name: String,
    val lat: Double,
    val lon: Double,
    val avgPsh: Double,
    val municipalities: List<String>
)

object CubaCatalog {
    val provinces: List<CubaProvince> = listOf(
        CubaProvince("La Habana", 23.1136, -82.3666, 5.2, listOf("Plaza de la Revolución", "Playa", "Centro Habana", "Boyeros", "Diez de Octubre", "Marianao", "La Lisa", "Guanabacoa")),
        CubaProvince("Artemisa", 22.8136, -82.7633, 5.2, listOf("Artemisa", "San Antonio de los Baños", "Bauta", "Güira de Melena", "Mariel")),
        CubaProvince("Mayabeque", 22.9222, -82.1489, 5.2, listOf("San José de las Lajas", "Güines", "Bejucal", "Jaruco", "Santa Cruz del Norte")),
        CubaProvince("Pinar del Río", 22.4175, -83.6978, 5.1, listOf("Pinar del Río", "Viñales", "Consolación del Sur", "San Juan y Martínez")),
        CubaProvince("Matanzas", 23.0411, -81.5775, 5.3, listOf("Matanzas", "Cárdenas", "Varadero", "Colón", "Jovellanos", "Jagüey Grande")),
        CubaProvince("Villa Clara", 22.4069, -79.9647, 5.3, listOf("Santa Clara", "Caibarién", "Sagua la Grande", "Placetas", "Remedios")),
        CubaProvince("Cienfuegos", 22.1461, -80.4356, 5.4, listOf("Cienfuegos", "Cumanayagua", "Rodas", "Cruces", "Palmira")),
        CubaProvince("Sancti Spíritus", 21.9297, -79.4425, 5.4, listOf("Sancti Spíritus", "Trinidad", "Cabaiguán", "Yaguajay", "Jatibonico")),
        CubaProvince("Ciego de Ávila", 21.8400, -78.7619, 5.5, listOf("Ciego de Ávila", "Morón", "Chambas", "Majagua")),
        CubaProvince("Camagüey", 21.3808, -77.9169, 5.5, listOf("Camagüey", "Florida", "Nuevitas", "Guáimaro", "Esmeralda")),
        CubaProvince("Las Tunas", 20.9617, -76.9544, 5.6, listOf("Las Tunas", "Puerto Padre", "Jobabo", "Colombia")),
        CubaProvince("Holguín", 20.8872, -76.2631, 5.5, listOf("Holguín", "Banes", "Gibara", "Moa", "Mayarí")),
        CubaProvince("Granma", 20.3817, -76.6431, 5.6, listOf("Bayamo", "Manzanillo", "Jiguaní", "Niquero")),
        CubaProvince("Santiago de Cuba", 20.0247, -75.8219, 5.7, listOf("Santiago de Cuba", "Palma Soriano", "Contramaestre", "Songo-La Maya")),
        CubaProvince("Guantánamo", 20.1444, -75.2092, 5.8, listOf("Guantánamo", "Baracoa", "Imías", "Maisí")),
        CubaProvince("Isla de la Juventud", 21.8842, -82.8019, 5.4, listOf("Nueva Gerona", "La Fe"))
    )

    fun provinceByName(name: String): CubaProvince =
        provinces.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: provinces.first()

    val listingCategories = listOf(
        "Todos",
        "Paneles solares",
        "Inversores",
        "Baterías LiFePO4",
        "Baterías AGM",
        "Reguladores MPPT",
        "Cables y protecciones",
        "Kits completos",
        "Instalación",
        "Mantenimiento"
    )

    val batteryTypes = listOf("LiFePO4", "AGM", "Gel", "Plomo-Ácido")
    val inverterVoltages = listOf(12, 24, 48)
    val installationTypes = listOf("Híbrido", "Aislado", "On Grid")
    val operationModes = listOf("Respaldo", "Autoconsumo", "Aislado")

    fun defaultDodForBattery(type: String): Double = when (type) {
        "LiFePO4" -> 0.85
        "Gel" -> 0.55
        "AGM" -> 0.50
        else -> 0.45
    }

    data class AppliancePreset(
        val name: String,
        val watts: Int,
        val surgeMultiplier: Double,
        val dayHours: Double,
        val nightHours: Double,
        val iconKey: String
    )

    val appliancePresets = listOf(
        AppliancePreset("Refrigerador", 150, 3.0, 6.0, 6.0, "fridge"),
        AppliancePreset("Televisor LED", 60, 1.0, 3.0, 3.0, "tv"),
        AppliancePreset("Ventilador", 50, 1.5, 4.0, 8.0, "fan"),
        AppliancePreset("Bombillos LED", 10, 1.0, 1.0, 5.0, "bulb"),
        AppliancePreset("Laptop", 65, 1.0, 4.0, 2.0, "laptop"),
        AppliancePreset("Router WiFi", 12, 1.0, 12.0, 12.0, "router"),
        AppliancePreset("Aire Split 12.000 BTU", 1100, 2.6, 2.0, 4.0, "ac"),
        AppliancePreset("Olla arrocera", 700, 1.0, 0.8, 0.5, "rice"),
        AppliancePreset("Bomba de agua 0.5 HP", 550, 3.5, 0.5, 0.0, "pump"),
        AppliancePreset("Lavadora", 450, 2.2, 1.0, 0.0, "washer"),
        AppliancePreset("Freezer horizontal", 180, 3.2, 5.0, 5.0, "fridge"),
        AppliancePreset("Microondas", 1000, 1.3, 0.3, 0.2, "microwave")
    )
}
