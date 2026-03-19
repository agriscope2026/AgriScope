package com.example.myapplication

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.firebase.database.IgnoreExtraProperties
import com.google.firebase.database.PropertyName
import java.util.UUID

@Entity(tableName = "users")
@IgnoreExtraProperties
data class User(
    @PrimaryKey
    var id: String = UUID.randomUUID().toString(),
    var username: String = "",
    var password: String = "",
    var province: String = "",
    var municipality: String = "",
    var barangay: String = ""
)

@Entity(tableName = "crops")
@IgnoreExtraProperties
data class CropEntry(
    @PrimaryKey
    var id: String = UUID.randomUUID().toString(),
    var userId: String = "",
    var cropName: String = "",
    var plantingDate: String = "",
    var harvestingDate: String = "",
    var expectedYieldKg: Double = 0.0,
    var fieldArea: Double = 0.0,
    var tradingPost: String = "",
    var barangay: String = "",
    var municipality: String = "",
    var province: String = "",
    var latitude: Double? = null,
    var longitude: Double? = null
)

data class CropStat(
    var cropName: String = "",
    var count: Int = 0,
    var percentage: Float = 0f,
    var projectedYieldKg: Double = 0.0
)

data class MonthlySupply(var monthYear: String = "", var yield: Double = 0.0)
data class MarketSupply(var market: String = "", var yield: Double = 0.0)
data class DetailedCropStats(
    var monthlySupply: List<MonthlySupply> = emptyList(),
    var marketSupply: List<MarketSupply> = emptyList()
)

@IgnoreExtraProperties
data class VegetablePrice(
    var id: String = "",
    var name: String = "",
    var minPrice: Double = 0.0,
    var maxPrice: Double = 0.0,
    var unit: String = "kg"
)

@IgnoreExtraProperties
data class Metadata(
    @get:PropertyName("highland_crops") @set:PropertyName("highland_crops")
    var highland_crops: List<String> = emptyList(),
    
    @get:PropertyName("provinces") @set:PropertyName("provinces")
    var provinces: List<String> = emptyList(),
    
    @get:PropertyName("municipalities") @set:PropertyName("municipalities")
    var municipalities: Map<String, List<String>> = emptyMap(),
    
    @get:PropertyName("barangays") @set:PropertyName("barangays")
    var barangays: Map<String, List<String>> = emptyMap(),
    
    @get:PropertyName("trading_posts") @set:PropertyName("trading_posts")
    var trading_posts: List<String> = emptyList(),
    
    @get:PropertyName("years") @set:PropertyName("years")
    var years: List<String> = emptyList(),
    
    @get:PropertyName("months") @set:PropertyName("months")
    var months: List<String> = emptyList()
)
