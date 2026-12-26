package com.example.data.remote

import com.example.BuildConfig
import com.example.data.local.MarketplaceListingEntity
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class SupabaseListingDto(
    @Json(name = "id") val id: String,
    @Json(name = "title") val title: String,
    @Json(name = "category") val category: String = "Kits completos",
    @Json(name = "price_usd") val priceUsd: Double = 0.0,
    @Json(name = "province") val province: String = "La Habana",
    @Json(name = "municipality") val municipality: String = "",
    @Json(name = "description") val description: String = "",
    @Json(name = "image_url") val imageUrl: String? = null,
    @Json(name = "seller_name") val sellerName: String = "Energía Solar Cuba",
    @Json(name = "whatsapp_phone") val whatsappPhone: String = "",
    @Json(name = "seller_type") val sellerType: String = "Tienda",
    @Json(name = "rating") val rating: Double = 5.0,
    @Json(name = "review_count") val reviewCount: Int = 0,
    @Json(name = "is_featured") val isFeatured: Boolean = false,
    @Json(name = "is_verified") val isVerified: Boolean = true,
    @Json(name = "is_active") val isActive: Boolean = true
)

interface SupabaseRestApi {
    @GET("rest/v1/solar_listings")
    suspend fun getActiveListings(
        @Header("apikey") apiKey: String,
        @Header("Authorization") bearer: String,
        @Query("select") select: String = "*",
        @Query("is_active") isActive: String = "eq.true",
        @Query("order") order: String = "is_featured.desc,created_at.desc"
    ): List<SupabaseListingDto>
}

class SupabaseCatalogRepository(
    private val baseUrl: String = BuildConfig.SUPABASE_URL,
    private val anonKey: String = BuildConfig.SUPABASE_ANON_KEY
) {
    val isConfigured: Boolean
        get() {
            val cleanUrl = baseUrl.trim()
            val cleanKey = anonKey.trim()
            return cleanUrl.startsWith("https://") &&
                !cleanUrl.contains("YOUR_SUPABASE", ignoreCase = true) &&
                cleanKey.length > 20 &&
                !cleanKey.contains("YOUR_SUPABASE", ignoreCase = true)
        }

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val client = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    private val api: SupabaseRestApi? by lazy {
        if (!isConfigured) return@lazy null
        val normalized = baseUrl.trim().trimEnd('/') + "/"
        runCatching {
            Retrofit.Builder()
                .baseUrl(normalized)
                .client(client)
                .addConverterFactory(MoshiConverterFactory.create(moshi))
                .build()
                .create(SupabaseRestApi::class.java)
        }.getOrNull()
    }

    suspend fun fetchActiveListings(): Result<List<MarketplaceListingEntity>> {
        val service = api ?: return Result.failure(IllegalStateException("Supabase no está configurado"))
        return runCatching {
            val key = anonKey.trim()
            val remote = service.getActiveListings(
                apiKey = key,
                bearer = "Bearer $key"
            )
            remote.mapNotNull { dto ->
                if (dto.title.isBlank() || dto.priceUsd <= 0.0) return@mapNotNull null
                val sanitizedImageUrl = dto.imageUrl
                    ?.trim()
                    ?.takeIf { it.startsWith("https://", ignoreCase = true) }
                MarketplaceListingEntity(
                    remoteId = dto.id,
                    title = dto.title.trim(),
                    category = dto.category.trim().ifEmpty { "Kits completos" },
                    priceUsd = dto.priceUsd,
                    province = dto.province.trim().ifEmpty { "La Habana" },
                    municipality = dto.municipality.trim().ifEmpty { dto.province },
                    description = dto.description.trim(),
                    imageUrl = sanitizedImageUrl,
                    sellerName = dto.sellerName.trim().ifEmpty { "Energía Solar Cuba" },
                    whatsappPhone = dto.whatsappPhone.trim(),
                    sellerType = dto.sellerType.trim().ifEmpty { "Tienda" },
                    rating = dto.rating.coerceIn(1.0, 5.0),
                    reviewCount = dto.reviewCount.coerceAtLeast(0),
                    isFeatured = dto.isFeatured,
                    isVerified = dto.isVerified,
                    isUserOwned = false
                )
            }
        }
    }
}
