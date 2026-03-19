package com.example.myapplication

import android.content.Context
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.database.*
import com.google.firebase.database.database
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.*

object CropRepository {
    private val _database = MutableStateFlow<DatabaseReference?>(null)

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private const val DB_URL = "https://agriplanner-a8745-default-rtdb.firebaseio.com"

    fun init(context: Context) {
        if (_database.value == null) {
            try {
                val dbInstance = FirebaseDatabase.getInstance(DB_URL)
                dbInstance.setPersistenceEnabled(true)
                _database.value = dbInstance.reference
                Log.d("CropRepository", "Database initialized with URL: $DB_URL")
            } catch (e: Exception) {
                Log.e("CropRepository", "Database init failed: ${e.message}")
                try {
                    _database.value = FirebaseDatabase.getInstance(DB_URL).reference
                } catch (e2: Exception) {
                    Log.e("CropRepository", "Fallback init failed: ${e2.message}")
                }
            }
        }
    }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val crops: Flow<List<CropEntry>> = _database.flatMapLatest { db ->
        if (db == null) return@flatMapLatest flowOf(emptyList())
        callbackFlow {
            val cropsRef = db.child("crops")
            val listener = object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val cropsList = snapshot.children.mapNotNull { it.getValue(CropEntry::class.java) }
                    trySend(cropsList)
                }
                override fun onCancelled(error: DatabaseError) {}
            }
            cropsRef.addValueEventListener(listener)
            awaitClose { cropsRef.removeEventListener(listener) }
        }
    }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val vegetablePrices: Flow<List<VegetablePrice>> = _database.flatMapLatest { db ->
        if (db == null) return@flatMapLatest flowOf(emptyList())
        callbackFlow {
            val pricesRef = db.child("vegetable_prices")
            val listener = object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val pricesList = snapshot.children.mapNotNull { it.getValue(VegetablePrice::class.java) }
                    trySend(pricesList)
                }
                override fun onCancelled(error: DatabaseError) {}
            }
            pricesRef.addValueEventListener(listener)
            awaitClose { pricesRef.removeEventListener(listener) }
        }
    }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val metadata: Flow<Metadata> = _database.flatMapLatest { db ->
        if (db == null) return@flatMapLatest flowOf(Metadata())
        callbackFlow {
            val metadataRef = db.child("metadata")
            val listener = object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val data = snapshot.getValue(Metadata::class.java) ?: Metadata()
                    trySend(data)
                }
                override fun onCancelled(error: DatabaseError) {}
            }
            metadataRef.addValueEventListener(listener)
            awaitClose { metadataRef.removeEventListener(listener) }
        }
    }

    suspend fun updateMetadata(newMetadata: Metadata): Boolean {
        val db = _database.value ?: return false
        return try {
            db.child("metadata").setValue(newMetadata).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun addCropMetadata(name: String): Boolean {
        val meta = metadata.first()
        if (meta.highland_crops.contains(name)) return false
        val newList = (meta.highland_crops + name).sorted()
        val success = updateMetadata(meta.copy(highland_crops = newList))
        if (success) {
            val prices = vegetablePrices.first()
            if (prices.none { it.name == name }) {
                addVegetablePrice(name)
            }
        }
        return success
    }

    suspend fun deleteCropMetadata(name: String): Boolean {
        val meta = metadata.first()
        val newList = meta.highland_crops.filter { it != name }
        val success = updateMetadata(meta.copy(highland_crops = newList))
        if (success) {
            val prices = vegetablePrices.first()
            prices.find { it.name == name }?.let { 
                deleteVegetablePrice(it.id)
            }
        }
        return success
    }

    suspend fun updateVegetablePrice(price: VegetablePrice): Boolean {
        val db = _database.value ?: return false
        return try {
            db.child("vegetable_prices").child(price.id).setValue(price).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    private suspend fun addVegetablePrice(name: String): Boolean {
        val db = _database.value ?: return false
        val key = db.child("vegetable_prices").push().key ?: UUID.randomUUID().toString()
        val newPrice = VegetablePrice(id = key, name = name, minPrice = 0.0, maxPrice = 0.0, unit = "kg")
        return try {
            db.child("vegetable_prices").child(key).setValue(newPrice).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    private suspend fun deleteVegetablePrice(id: String): Boolean {
        val db = _database.value ?: return false
        return try {
            db.child("vegetable_prices").child(id).removeValue().await()
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun addUser(user: User): Boolean {
        val db = _database.value ?: return false
        return try {
            val snapshot = db.child("users").orderByChild("username").equalTo(user.username).get().await()
            if (snapshot.exists()) return false
            
            val finalId = UUID.randomUUID().toString()
            val finalUser = user.copy(id = finalId)
            
            db.child("users").child(finalId).setValue(finalUser).await()
            _currentUser.value = finalUser
            true
        } catch (e: Exception) {
            return false
        }
    }

    suspend fun updateUser(user: User): Boolean {
        val db = _database.value ?: return false
        return try {
            db.child("users").child(user.id).setValue(user).await()
            _currentUser.value = user
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun login(username: String, password: String): Boolean {
        if (username.isBlank() || password.isBlank()) return false
        val db = _database.value ?: return false
        return try {
            val snapshot = db.child("users").get().await()
            if (snapshot.exists()) {
                for (userSnapshot in snapshot.children) {
                    val user = userSnapshot.getValue(User::class.java)
                    if (user?.username == username && user.password == password) {
                        _currentUser.value = user
                        return true
                    }
                }
            }
            false
        } catch (e: Exception) {
            false
        }
    }

    fun addCrop(crop: CropEntry) {
        val db = _database.value ?: return
        val key = db.child("crops").push().key ?: UUID.randomUUID().toString()
        val entry = crop.copy(id = key)
        db.child("crops").child(key).setValue(entry)
    }

    fun logout() {
        _currentUser.value = null
    }

    suspend fun getStats(
        province: String? = null, 
        municipality: String? = null, 
        tradingPost: String? = null,
        targetMonth: String? = null
    ): List<CropStat> {
        val allCrops = crops.first()
        var filteredCrops = allCrops
        
        if (!province.isNullOrBlank() && province != "All Provinces") {
            filteredCrops = filteredCrops.filter { it.province == province }
        }
        if (!municipality.isNullOrBlank() && municipality != "All Municipalities") {
            filteredCrops = filteredCrops.filter { it.municipality == municipality }
        }
        if (!tradingPost.isNullOrBlank() && tradingPost != "All Markets") {
            filteredCrops = filteredCrops.filter { it.tradingPost == tradingPost }
        }
        
        if (!targetMonth.isNullOrBlank()) {
            filteredCrops = filteredCrops.filter { crop ->
                try {
                    val date = SimpleDateFormat("MM/dd/yyyy", Locale.US).parse(crop.harvestingDate)
                    if (targetMonth.startsWith("YEAR:")) {
                        val year = targetMonth.substringAfter("YEAR:")
                        val cropYear = SimpleDateFormat("yyyy", Locale.US).format(date!!)
                        cropYear == year
                    } else {
                        val monthYear = SimpleDateFormat("MM/yyyy", Locale.US).format(date!!)
                        monthYear == targetMonth
                    }
                } catch (e: Exception) { false }
            }
        }

        if (filteredCrops.isEmpty()) return emptyList()
        val total = filteredCrops.size
        return filteredCrops.groupBy { it.cropName }
            .map { (name, list) ->
                CropStat(
                    cropName = name,
                    count = list.size,
                    percentage = (list.size.toFloat() / total) * 100,
                    projectedYieldKg = list.sumOf { it.expectedYieldKg }
                )
            }
            .sortedByDescending { it.count }
    }

    suspend fun getDetailedStats(cropName: String, targetYear: String? = null): DetailedCropStats {
        val allCrops = try { crops.first() } catch (e: Exception) { emptyList() }.filter { it.cropName == cropName }
        val yearToUse = targetYear ?: Calendar.getInstance().get(Calendar.YEAR).toString()
        
        val meta = metadata.first()
        val monthNames = if (meta.months.isNotEmpty()) meta.months.map { it.take(3) } else listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
        
        val monthlySupply = monthNames.mapIndexed { index, name ->
            val yield = allCrops.filter { 
                try {
                    val date = SimpleDateFormat("MM/dd/yyyy", Locale.US).parse(it.harvestingDate)
                    val cal = Calendar.getInstance().apply { time = date!! }
                    val cropYear = cal.get(Calendar.YEAR).toString()
                    cropYear == yearToUse && cal.get(Calendar.MONTH) == index
                } catch (e: Exception) { false }
            }.sumOf { it.expectedYieldKg }
            MonthlySupply(name, yield)
        }

        val marketSupply = meta.trading_posts.map { market ->
            val yield = allCrops.filter { it.tradingPost == market }.sumOf { it.expectedYieldKg }
            MarketSupply(market, yield)
        }

        return DetailedCropStats(monthlySupply, marketSupply)
    }
}
