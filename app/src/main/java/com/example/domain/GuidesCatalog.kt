package com.example.domain

import androidx.annotation.DrawableRes
import com.example.R

data class SolarGuide(
    val id: String,
    val title: String,
    val category: String,
    val readTimeMin: Int,
    val summary: String,
    @DrawableRes val imageRes: Int,
    val sections: List<Pair<String, String>>,
    val keyTip: String
)

object GuidesCatalog {
    val guides: List<SolarGuide> = listOf(
        SolarGuide(
            id = "elegir_inversor",
            title = "Cómo elegir un inversor adecuado",
            category = "Inversores",
            readTimeMin = 4,
            summary = "Diferencias entre onda pura, híbrido y aislado, y cómo calcular el pico de arranque.",
            imageRes = R.drawable.img_guide_panels_1798243632747,
            sections = listOf(
                "Potencia continua vs. pico" to "La potencia nominal (ej. 3.500 W) es lo que el inversor soporta todo el tiempo. Motores como el refrigerador o la bomba de agua piden entre 2,5× y 3,5× su potencia durante el primer segundo.",
                "Voltaje del banco" to "Para consumos pequeños (hasta 1.5 kW) sirve 12 V. Entre 2 y 3 kW conviene 24 V. Para 3.5 kW o aire acondicionado usa siempre 48 V: reduce corriente, calor y grosor del cable.",
                "Onda senoidal pura obligatoria" to "Evita inversores de onda modificada para compresores, televisores y laptops; provocan zumbidos, sobrecalentamiento y fallas prematuras."
            ),
            keyTip = "Deja al menos un 20% a 25% de margen libre sobre tu consumo máximo simultáneo."
        ),
        SolarGuide(
            id = "litio_vs_agm",
            title = "Baterías de litio (LiFePO4) vs. AGM",
            category = "Baterías",
            readTimeMin = 5,
            summary = "Por qué una batería LiFePO4 rinde casi el doble de energía útil y dura muchos años más.",
            imageRes = R.drawable.img_guide_battery_1798243633623,
            sections = listOf(
                "Profundidad de descarga (DoD)" to "Una AGM no debería descargarse más del 50% para evitar sulfatación rápida. Una LiFePO4 tolera entre 80% y 90% de forma rutinaria.",
                "Ciclos de vida en Cuba" to "Con cortes eléctricos diarios, una AGM suele durar 1–2 años (400–600 ciclos). Una LiFePO4 bien ventilada supera los 4.000–6.000 ciclos.",
                "Protección BMS integrada" to "El litio incluye gestión electrónica que protege contra cortocircuitos, exceso de temperatura y descarga profunda."
            ),
            keyTip = "Ejemplo real: una LiFePO4 de 48 V 100 Ah entrega ~4,1 kWh útiles frente a ~2,4 kWh de una AGM equivalente."
        ),
        SolarGuide(
            id = "calcular_autonomia",
            title = "Cómo calcular la autonomía real",
            category = "Cálculos",
            readTimeMin = 4,
            summary = "No dividas Ah entre W directamente: aprende a incluir eficiencia, pérdidas y DoD.",
            imageRes = R.drawable.img_guide_panels_1798243632747,
            sections = listOf(
                "Energía nominal" to "Multiplica Voltaje × Ah. Ejemplo: 48 V × 100 Ah = 4.800 Wh (4,8 kWh).",
                "Aplica pérdidas reales" to "Multiplica por la profundidad de descarga (0,85 litio / 0,50 AGM), por la eficiencia del inversor (0,90–0,94) y por un factor de pérdidas de cableado/calor (~0,95).",
                "Divide entre tu carga media" to "Si consumes 350 W continuos de noche y te quedan 3.600 Wh útiles, tu autonomía será de ~10 horas y 15 minutos."
            ),
            keyTip = "Usa la Calculadora de la pestaña Herramientas para probar combinaciones antes de encender un equipo pesado."
        ),
        SolarGuide(
            id = "serie_vs_paralelo",
            title = "Paneles en serie vs. paralelo",
            category = "Instalación",
            readTimeMin = 5,
            summary = "Cuándo sumar voltaje o corriente para aprovechar al máximo tu regulador MPPT.",
            imageRes = R.drawable.img_guide_panels_1798243632747,
            sections = listOf(
                "Conexión en serie" to "Suma voltajes y mantiene la misma corriente. Ideal para tiradas largas de cable porque reduce pérdidas y permite usar cables más delgados. ¡Nunca superes el Voc máximo del MPPT!",
                "Conexión en paralelo" to "Suma corrientes y mantiene el voltaje. Útil cuando hay sombras parciales en una zona del techo, pero requiere cables más gruesos y fusibles por rama.",
                "Arreglos mixtos (2S2P)" to "En sistemas de 4 a 8 paneles suele combinarse en cadenas equilibradas para respetar el rango de voltaje óptimo del inversor híbrido."
            ),
            keyTip = "Revisa siempre la etiqueta trasera del panel: el voltaje de circuito abierto (Voc) sube en mañanas frescas."
        ),
        SolarGuide(
            id = "cuidado_baterias",
            title = "Cómo cuidar tus baterías en clima cálido",
            category = "Mantenimiento",
            readTimeMin = 3,
            summary = "Ventilación, torque de bornes y ajustes de reserva para alargar la vida útil.",
            imageRes = R.drawable.img_guide_battery_1798243633623,
            sections = listOf(
                "Evita calor directo" to "Por cada 10 °C sobre 25 °C la vida química de una batería se reduce drásticamente. Ubícalas en lugar ventilado y sin sol directo.",
                "Configura una reserva mínima" to "Mantener un corte de descarga entre 15% y 20% en litio evita apagados bruscos del BMS y cuida las celdas.",
                "Inspección trimestral" to "Revisa visualmente que no existan bornes flojos, sulfatación ni calentamiento anormal en cables."
            ),
            keyTip = "Un borne apenas flojo genera puntos calientes capaces de derretir terminales durante cargas altas."
        ),
        SolarGuide(
            id = "detectar_problemas",
            title = "Cómo detectar problemas frecuentes",
            category = "Diagnóstico",
            readTimeMin = 4,
            summary = "Qué hacer ante baja generación, apagones súbitos del inversor o batería que no carga.",
            imageRes = R.drawable.img_guide_panels_1798243632747,
            sections = listOf(
                "Baja producción solar al mediodía" to "Comprueba polvo, excrementos de aves o sombras de tanques/cables. Incluso una sombra pequeña sobre un panel en serie reduce toda la cadena.",
                "El inversor se apaga al arrancar el frío" to "El pico de arranque supera la capacidad de la batería o los cables son muy largos/delgados causando caída de tensión.",
                "La batería llega rápido al 100% y cae rápido" to "En baterías AGM suele indicar celdas agotadas. En litio revisa la configuración de voltajes de absorción y flotación."
            ),
            keyTip = "Anota diariamente tu generación en la pestaña Análisis para notar caídas anormales antes de que fallen los equipos."
        )
    )
}
