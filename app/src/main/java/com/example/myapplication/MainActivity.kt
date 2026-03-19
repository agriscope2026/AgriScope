package com.example.myapplication

import android.Manifest
import android.annotation.SuppressLint
import android.app.DatePickerDialog
import android.location.Geocoder
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.myapplication.ui.theme.MyApplicationTheme
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CropRepository.init(this)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainNavigation()
            }
        }
    }
}

@Composable
fun MainNavigation() {
    val navController = rememberNavController()
    val currentUser by CropRepository.currentUser.collectAsState()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            if (currentUser != null && (currentRoute == "dashboard" || currentRoute == "stats" || currentRoute == "prices" || currentRoute == "profile" || currentRoute == "admin")) {
                NavigationBar {
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Home, contentDescription = null) },
                        label = { Text("Crops", fontSize = 10.sp) },
                        selected = currentRoute == "dashboard",
                        onClick = { navController.navigate("dashboard") }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.BarChart, contentDescription = null) },
                        label = { Text("Stats", fontSize = 10.sp) },
                        selected = currentRoute == "stats",
                        onClick = { navController.navigate("stats") }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Payments, contentDescription = null) },
                        label = { Text("Prices", fontSize = 10.sp) },
                        selected = currentRoute == "prices",
                        onClick = { navController.navigate("prices") }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Person, contentDescription = null) },
                        label = { Text("Profile", fontSize = 10.sp) },
                        selected = currentRoute == "profile",
                        onClick = { navController.navigate("profile") }
                    )
                    if (currentUser?.username == "admin") {
                        NavigationBarItem(
                            icon = { Icon(Icons.Default.Settings, contentDescription = null) },
                            label = { Text("Admin", fontSize = 10.sp) },
                            selected = currentRoute == "admin",
                            onClick = { navController.navigate("admin") }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = if (currentUser == null) "login" else "dashboard",
            modifier = Modifier.padding(innerPadding)
        ) {
            composable("login") { LoginScreen(navController) }
            composable("register") { RegisterScreen(navController) }
            composable("dashboard") { DashboardScreen(navController) }
            composable("stats") { MarketStatsScreen() }
            composable("prices") { VegetablePricesScreen() }
            composable("profile") { ProfileScreen(navController) }
            composable("add_crop") { AddCropScreen(navController) }
            composable("admin") { AdminPanelScreen() }
        }
    }
}

@Composable
fun LoginScreen(navController: NavController) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Agriculture,
            contentDescription = null,
            modifier = Modifier.size(80.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text("AgriPlanner", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
        Text("Sustainable Farming Projection", style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
        
        Spacer(modifier = Modifier.height(48.dp))
        
        OutlinedTextField(
            value = username, 
            onValueChange = { username = it }, 
            label = { Text("Username") },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(12.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = password, 
            onValueChange = { password = it }, 
            label = { Text("Password") },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = RoundedCornerShape(12.dp),
            visualTransformation = PasswordVisualTransformation()
        )
        
        if (error.isNotEmpty()) {
            Text(error, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Button(
            onClick = {
                if (username.isBlank() || password.isBlank()) {
                    error = "Please fill in all fields"
                    return@Button
                }
                scope.launch {
                    if (CropRepository.login(username, password)) {
                        navController.navigate("dashboard") {
                            popUpTo("login") { inclusive = true }
                        }
                    } else {
                        error = "Invalid credentials"
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Login", fontSize = 16.sp)
        }
        
        TextButton(onClick = { navController.navigate("register") }) {
            Text("Don't have an account? Create one")
        }
    }
}

@Composable
fun RegisterScreen(navController: NavController) {
    val metadata by CropRepository.metadata.collectAsState(initial = Metadata())
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var province by remember { mutableStateOf("") }
    var municipality by remember { mutableStateOf("") }
    var barangay by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Spacer(modifier = Modifier.height(40.dp))
        Text("Join AgriPlanner", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(24.dp))
        
        OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Username") }, modifier = Modifier.fillMaxWidth().height(56.dp), shape = RoundedCornerShape(12.dp))
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = password, 
            onValueChange = { password = it }, 
            label = { Text("Password") }, 
            modifier = Modifier.fillMaxWidth().height(56.dp), 
            shape = RoundedCornerShape(12.dp),
            visualTransformation = PasswordVisualTransformation()
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        Text("Your Location (Default)", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
        
        DropdownSelector(
            label = "Province",
            options = metadata.provinces,
            selectedOption = province,
            onOptionSelected = { 
                province = it
                municipality = ""
                barangay = ""
            },
            modifier = Modifier.height(56.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        DropdownSelector(
            label = "Municipality",
            options = metadata.municipalities[province] ?: emptyList(),
            selectedOption = municipality,
            onOptionSelected = { 
                municipality = it
                barangay = ""
            },
            modifier = Modifier.height(56.dp)
        )
        Spacer(modifier = Modifier.height(8.dp))
        DropdownSelector(
            label = "Barangay",
            options = metadata.barangays[municipality] ?: emptyList(),
            selectedOption = barangay,
            onOptionSelected = { barangay = it },
            modifier = Modifier.height(56.dp)
        )

        if (error.isNotEmpty()) {
            Text(error, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
        }

        Spacer(modifier = Modifier.height(32.dp))
        
        Button(
            onClick = {
                if (username.isBlank() || password.isBlank() || province.isBlank() || municipality.isBlank() || barangay.isBlank()) {
                    error = "Please fill in all fields"
                    return@Button
                }
                scope.launch {
                    val success = CropRepository.addUser(
                        User(
                            username = username, 
                            password = password,
                            province = province,
                            municipality = municipality,
                            barangay = barangay
                        )
                    )
                    if (success) {
                        navController.navigate("login")
                    } else {
                        error = "Username already exists or connection error"
                    }
                }
            },
            modifier = Modifier.fillMaxWidth().height(50.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Register")
        }
        
        TextButton(onClick = { navController.navigate("login") }) {
            Text("Already have an account? Login")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(navController: NavController) {
    val user by CropRepository.currentUser.collectAsState()
    val metadata by CropRepository.metadata.collectAsState(initial = Metadata())
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var province by remember { mutableStateOf("") }
    var municipality by remember { mutableStateOf("") }
    var barangay by remember { mutableStateOf("") }
    
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(user) {
        user?.let {
            username = it.username
            password = it.password
            province = it.province
            municipality = it.municipality
            barangay = it.barangay
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("My Profile") }) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier.padding(innerPadding).fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Account Information", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Username") }, modifier = Modifier.fillMaxWidth().height(56.dp), readOnly = true)
            OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") }, modifier = Modifier.fillMaxWidth().height(56.dp), visualTransformation = PasswordVisualTransformation())
            
            Spacer(modifier = Modifier.height(8.dp))
            Text("Default Location", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            
            DropdownSelector(
                label = "Province",
                options = metadata.provinces,
                selectedOption = province,
                onOptionSelected = { 
                    province = it
                    municipality = ""
                    barangay = ""
                },
                modifier = Modifier.height(56.dp)
            )
            DropdownSelector(
                label = "Municipality",
                options = metadata.municipalities[province] ?: emptyList(),
                selectedOption = municipality,
                onOptionSelected = { 
                    municipality = it
                    barangay = ""
                },
                modifier = Modifier.height(56.dp)
            )
            DropdownSelector(
                label = "Barangay",
                options = metadata.barangays[municipality] ?: emptyList(),
                selectedOption = barangay,
                onOptionSelected = { barangay = it },
                modifier = Modifier.height(56.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))
            
            Button(
                onClick = {
                    scope.launch {
                        user?.let {
                            val updatedUser = it.copy(
                                password = password,
                                province = province,
                                municipality = municipality,
                                barangay = barangay
                            )
                            if (CropRepository.updateUser(updatedUser)) {
                                snackbarHostState.showSnackbar("Profile updated successfully")
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("Save Changes")
            }
            
            OutlinedButton(
                onClick = {
                    CropRepository.logout()
                    navController.navigate("login") { popUpTo(0) }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.Red)
            ) {
                Text("Logout")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VegetablePricesScreen() {
    val prices by CropRepository.vegetablePrices.collectAsState(initial = emptyList())
    val user by CropRepository.currentUser.collectAsState()
    val isAdmin = user?.username == "admin"
    val scope = rememberCoroutineScope()
    
    var editingPrice by remember { mutableStateOf<VegetablePrice?>(null) }
    var minPriceValue by remember { mutableStateOf("") }
    var maxPriceValue by remember { mutableStateOf("") }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Vegetable Average Pricing") }) }
    ) { innerPadding ->
        if (prices.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Text("No price data available.", color = Color.Gray)
            }
        } else {
            LazyColumn(
                modifier = Modifier.padding(innerPadding).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(prices) { price ->
                    Card(
                        modifier = Modifier.fillMaxWidth().clickable(enabled = isAdmin) {
                            editingPrice = price
                            minPriceValue = price.minPrice.toString()
                            maxPriceValue = price.maxPrice.toString()
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(price.name, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                                Text("per ${price.unit}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                if (isAdmin) {
                                    Text("(Click to edit)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
                                }
                            }
                            Text("₱${price.minPrice.toInt()} - ₱${price.maxPrice.toInt()}", fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
                        }
                    }
                }
            }
        }

        if (editingPrice != null) {
            AlertDialog(
                onDismissRequest = { editingPrice = null },
                title = { Text("Edit Price Range for ${editingPrice!!.name}") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = minPriceValue,
                            onValueChange = { minPriceValue = it },
                            label = { Text("Min Price (₱)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = maxPriceValue,
                            onValueChange = { maxPriceValue = it },
                            label = { Text("Max Price (₱)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(onClick = {
                        val min = minPriceValue.toDoubleOrNull()
                        val max = maxPriceValue.toDoubleOrNull()
                        if (min != null && max != null) {
                            scope.launch {
                                CropRepository.updateVegetablePrice(editingPrice!!.copy(minPrice = min, maxPrice = max))
                                editingPrice = null
                            }
                        }
                    }) {
                        Text("Update")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { editingPrice = null }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(navController: NavController) {
    val crops by CropRepository.crops.collectAsState(initial = emptyList())
    val user by CropRepository.currentUser.collectAsState()
    val userCrops = crops.filter { it.userId == user?.id }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Column {
                        Text("Hello, ${user?.username ?: "Farmer"}", style = MaterialTheme.typography.titleMedium)
                        Text("My Farm Dashboard", style = MaterialTheme.typography.bodySmall)
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate("add_crop") },
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Crop")
            }
        }
    ) { innerPadding ->
        if (userCrops.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                Text("No crops recorded yet. Start planting!", color = Color.Gray)
            }
        } else {
            LazyColumn(
                modifier = Modifier.padding(innerPadding).fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(userCrops) { crop ->
                    CropCard(crop)
                }
            }
        }
    }
}

@Composable
fun CropCard(crop: CropEntry) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(40.dp).background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Eco, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(crop.cropName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("${crop.barangay}, ${crop.municipality}, ${crop.province}", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                }
            }
            
            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), thickness = 0.5.dp)
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                InfoItem(label = "Planting", value = crop.plantingDate, icon = Icons.Default.CalendarToday)
                InfoItem(label = "Harvest", value = crop.harvestingDate, icon = Icons.Default.Inventory)
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                InfoItem(label = "Trading Post", value = crop.tradingPost, icon = Icons.Default.Storefront)
                InfoItem(label = "Yield/Area", value = "${crop.expectedYieldKg}kg / ${crop.fieldArea} sqm", icon = Icons.Default.Scale)
            }
        }
    }
}

@Composable
fun InfoItem(label: String, value: String, icon: ImageVector) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.Gray)
        Spacer(modifier = Modifier.width(4.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall, color = Color.Gray)
            Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarketStatsScreen() {
    val metadata by CropRepository.metadata.collectAsState(initial = Metadata())
    var provinceFilter by remember { mutableStateOf("All Provinces") }
    var municipalityFilter by remember { mutableStateOf("All Municipalities") }
    var tradingPostFilter by remember { mutableStateOf("All Markets") }
    
    var monthNameFilter by remember { mutableStateOf("All Months") }
    var yearFilter by remember { mutableStateOf("All Years") }
    
    var stats by remember { mutableStateOf<List<CropStat>>(emptyList()) }
    var selectedCropName by remember { mutableStateOf<String?>(null) }
    
    val scope = rememberCoroutineScope()
    
    val monthNames = listOf("All Months") + metadata.months
    val years = listOf("All Years") + metadata.years

    fun updateStats() {
        scope.launch {
            val monthNum = monthNames.indexOf(monthNameFilter)
            val targetMonth = if (monthNum > 0 && yearFilter != "All Years") {
                "${monthNum.toString().padStart(2, '0')}/$yearFilter"
            } else {
                null
            }
            
            val effectiveTargetMonth = if (targetMonth == null && yearFilter != "All Years") {
                "YEAR:$yearFilter"
            } else {
                targetMonth
            }
            
            stats = CropRepository.getStats(
                province = provinceFilter,
                municipality = municipalityFilter,
                tradingPost = tradingPostFilter,
                targetMonth = effectiveTargetMonth
            )
        }
    }

    LaunchedEffect(Unit) {
        updateStats()
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Market Stats") })
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).fillMaxSize().padding(horizontal = 16.dp)) {
            Spacer(modifier = Modifier.height(8.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                CompactDropdown(
                    label = "Month",
                    options = monthNames,
                    selectedOption = monthNameFilter,
                    onOptionSelected = { monthNameFilter = it },
                    modifier = Modifier.weight(1.2f)
                )
                CompactDropdown(
                    label = "Year",
                    options = years,
                    selectedOption = yearFilter,
                    onOptionSelected = { yearFilter = it },
                    modifier = Modifier.weight(1f)
                )
            }
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                CompactDropdown(
                    label = "Province",
                    options = listOf("All Provinces") + metadata.provinces,
                    selectedOption = provinceFilter,
                    onOptionSelected = { 
                        provinceFilter = it
                        municipalityFilter = "All Municipalities" 
                    },
                    modifier = Modifier.weight(1f)
                )
                CompactDropdown(
                    label = "Municipality",
                    options = listOf("All Municipalities") + (metadata.municipalities[provinceFilter] ?: emptyList()),
                    selectedOption = municipalityFilter,
                    onOptionSelected = { municipalityFilter = it },
                    modifier = Modifier.weight(1f)
                )
            }
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                CompactDropdown(
                    label = "Market",
                    options = listOf("All Markets") + metadata.trading_posts,
                    selectedOption = tradingPostFilter,
                    onOptionSelected = { tradingPostFilter = it },
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = { updateStats() },
                    contentPadding = PaddingValues(horizontal = 12.dp),
                    modifier = Modifier.height(40.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("Confirm", fontSize = 12.sp)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(thickness = 0.5.dp)
            Spacer(modifier = Modifier.height(8.dp))

            if (stats.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No data available.")
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(stats) { stat ->
                        StatItem(stat, onClick = { selectedCropName = stat.cropName })
                    }
                }
            }
        }
    }

    selectedCropName?.let { cropName ->
        CropDetailDialog(
            cropName = cropName, 
            year = if (yearFilter == "All Years") null else yearFilter,
            onDismiss = { selectedCropName = null }
        )
    }
}

@Composable
fun StatItem(stat: CropStat, onClick: () -> Unit) {
    val color = when {
        stat.percentage > 40 -> Color(0xFFE57373)
        stat.percentage > 20 -> Color(0xFFFFB74D)
        else -> Color(0xFF81C784)
    }

    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(stat.cropName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text("${stat.count} Farmers", fontSize = 14.sp)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Yield: ${stat.projectedYieldKg.toInt()} kg", style = MaterialTheme.typography.bodySmall)
                Text("${stat.percentage.toInt()}% Share", style = MaterialTheme.typography.bodySmall)
            }
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { stat.percentage / 100f },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                color = color,
                trackColor = color.copy(alpha = 0.2f)
            )
            if (stat.percentage > 40) {
                Text("Oversupply Risk! Click for details", color = Color(0xFFD32F2F), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            } else {
                Text("Click to view supply trends", color = Color.Gray, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
fun CropDetailDialog(cropName: String, year: String?, onDismiss: () -> Unit) {
    var details by remember { mutableStateOf<DetailedCropStats?>(null) }

    LaunchedEffect(cropName, year) {
        details = CropRepository.getDetailedStats(cropName, year)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(modifier = Modifier.padding(16.dp).verticalScroll(rememberScrollState())) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(cropName, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.weight(1f))
                    IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, contentDescription = "Close") }
                }
                
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))

                if (details == null) {
                    Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                } else {
                    Text("Supply per Month (Possible Harvest)", fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 12.dp))
                    BarChart(
                        data = details!!.monthlySupply.map { it.monthYear to it.yield.toFloat() },
                        color = MaterialTheme.colorScheme.primary
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    Text("Supply per Trading Post (Possible Harvest)", fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 12.dp))
                    BarChart(
                        data = details!!.marketSupply.map { it.market to it.yield.toFloat() },
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                
                Spacer(modifier = Modifier.height(24.dp))
                Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                    Text("Close")
                }
            }
        }
    }
}

@Composable
fun BarChart(data: List<Pair<String, Float>>, color: Color) {
    val maxVal = data.maxOfOrNull { it.second } ?: 1f
    
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(280.dp)
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        data.forEach { (label, value) ->
            Column(
                modifier = Modifier.width(60.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Bottom
            ) {
                // Kg value at the top of the bar container
                Text(
                    text = "${value.toInt()}kg",
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = color,
                    textAlign = TextAlign.Center
                )
                
                Spacer(modifier = Modifier.height(4.dp))
                
                // Fixed height container for the bar
                Box(
                    modifier = Modifier
                        .width(24.dp)
                        .height(160.dp),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    // Track
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(color.copy(alpha = 0.05f), RoundedCornerShape(4.dp))
                    )
                    
                    val barHeightFraction = (value / maxVal).coerceIn(0.01f, 1f)
                    
                    // The Bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(barHeightFraction)
                            .background(color, RoundedCornerShape(4.dp))
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Label (Month/Market) below the bar
                Text(
                    text = label,
                    fontSize = 8.sp,
                    maxLines = 3,
                    lineHeight = 10.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.height(50.dp),
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompactDropdown(
    label: String,
    options: List<String>,
    selectedOption: String,
    onOptionSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selectedOption,
            onValueChange = {},
            readOnly = true,
            label = { Text(label, fontSize = 10.sp) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(8.dp),
            textStyle = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = Color.Transparent,
                focusedContainerColor = Color.Transparent
            )
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option, fontSize = 12.sp) },
                    onClick = {
                        onOptionSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownSelector(
    label: String,
    options: List<String>,
    selectedOption: String,
    onOptionSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selectedOption,
            onValueChange = {},
            readOnly = true,
            label = { Text(label, fontSize = 12.sp) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable, true).fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(8.dp),
            textStyle = MaterialTheme.typography.bodySmall
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(option, fontSize = 12.sp) },
                    onClick = {
                        onOptionSelected(option)
                        expanded = false
                    }
                )
            }
        }
    }
}

@SuppressLint("MissingPermission")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddCropScreen(navController: NavController) {
    val context = LocalContext.current
    val fusedLocationClient: FusedLocationProviderClient = remember { LocationServices.getFusedLocationProviderClient(context) }
    
    val user by CropRepository.currentUser.collectAsState()
    val metadata by CropRepository.metadata.collectAsState(initial = Metadata())
    
    var cropName by remember { mutableStateOf("") }
    var plantingDate by remember { mutableStateOf("") }
    var harvestingDate by remember { mutableStateOf("") }
    var yield by remember { mutableStateOf("") }
    var area by remember { mutableStateOf("") }
    
    var province by remember { mutableStateOf(user?.province ?: "") }
    var municipality by remember { mutableStateOf(user?.municipality ?: "") }
    var barangay by remember { mutableStateOf(user?.barangay ?: "") }
    var tradingPost by remember { mutableStateOf("") }
    
    var latLng by remember { mutableStateOf<Pair<Double, Double>?>(null) }
    var showConfirmDialog by remember { mutableStateOf(false) }
    
    val scrollState = rememberScrollState()
    
    val cropsFromMetadata = metadata.highland_crops

    val dateFormatter = SimpleDateFormat("MM/dd/yyyy", Locale.US)

    val showDatePicker = { onDateSelected: (String) -> Unit ->
        val calendar = Calendar.getInstance()
        val dialog = DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                calendar.set(year, month, dayOfMonth)
                onDateSelected(dateFormatter.format(calendar.time))
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )
        dialog.show()
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true || 
            permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true) {
            fusedLocationClient.lastLocation.addOnSuccessListener { location ->
                location?.let { loc ->
                    latLng = loc.latitude to loc.longitude
                    val geocoder = Geocoder(context, Locale.getDefault())
                    try {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            geocoder.getFromLocation(loc.latitude, loc.longitude, 1) { addresses ->
                                if (addresses.isNotEmpty()) {
                                    val address = addresses[0]
                                    province = address.adminArea ?: ""
                                    municipality = address.locality ?: ""
                                    barangay = address.subLocality ?: ""
                                }
                            }
                        } else {
                            @Suppress("DEPRECATION")
                            val addresses = geocoder.getFromLocation(loc.latitude, loc.longitude, 1)
                            if (!addresses.isNullOrEmpty()) {
                                val address = addresses[0]
                                province = address.adminArea ?: ""
                                municipality = address.locality ?: ""
                                barangay = address.subLocality ?: ""
                            }
                        }
                    } catch (e: Exception) {}
                }
            }
        }
    }

    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            title = { Text("Confirm Planting") },
            text = { Text("Are you sure you want to record this $cropName planting cycle?") },
            confirmButton = {
                TextButton(onClick = {
                    user?.let {
                        CropRepository.addCrop(
                            CropEntry(
                                userId = it.id,
                                cropName = cropName,
                                plantingDate = plantingDate,
                                harvestingDate = harvestingDate,
                                expectedYieldKg = yield.toDoubleOrNull() ?: 0.0,
                                fieldArea = area.toDoubleOrNull() ?: 0.0,
                                tradingPost = tradingPost,
                                barangay = barangay,
                                municipality = municipality,
                                province = province,
                                latitude = latLng?.first,
                                longitude = latLng?.second
                            )
                        )
                        showConfirmDialog = false
                        navController.popBackStack()
                    }
                }) {
                    Text("Confirm")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Record New Planting") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier.padding(innerPadding).fillMaxSize().padding(16.dp).verticalScroll(scrollState),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Crop Details", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
            
            DropdownSelector(
                label = "Select Crop",
                options = cropsFromMetadata,
                selectedOption = cropName,
                onOptionSelected = { cropName = it }
            )

            OutlinedTextField(
                value = plantingDate,
                onValueChange = {},
                readOnly = true,
                label = { Text("Planting Date", fontSize = 12.sp) },
                trailingIcon = { 
                    IconButton(onClick = { showDatePicker { plantingDate = it } }) {
                        Icon(Icons.Default.CalendarToday, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                },
                modifier = Modifier.fillMaxWidth().height(48.dp).clickable { showDatePicker { plantingDate = it } },
                shape = RoundedCornerShape(8.dp),
                textStyle = MaterialTheme.typography.bodySmall
            )

            OutlinedTextField(
                value = harvestingDate,
                onValueChange = {},
                readOnly = true,
                label = { Text("Est. Harvest Date", fontSize = 12.sp) },
                trailingIcon = { 
                    IconButton(onClick = { showDatePicker { harvestingDate = it } }) {
                        Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                },
                modifier = Modifier.fillMaxWidth().height(48.dp).clickable { showDatePicker { harvestingDate = it } },
                shape = RoundedCornerShape(8.dp),
                textStyle = MaterialTheme.typography.bodySmall
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = yield, 
                    onValueChange = { yield = it }, 
                    label = { Text("Yield (kg)", fontSize = 12.sp) }, 
                    modifier = Modifier.weight(1f).height(48.dp), 
                    shape = RoundedCornerShape(8.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    textStyle = MaterialTheme.typography.bodySmall
                )
                OutlinedTextField(
                    value = area, 
                    onValueChange = { area = it }, 
                    label = { Text("Area (sqm)", fontSize = 12.sp) }, 
                    modifier = Modifier.weight(1f).height(48.dp), 
                    shape = RoundedCornerShape(8.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    textStyle = MaterialTheme.typography.bodySmall
                )
            }
            
            Spacer(modifier = Modifier.height(4.dp))
            HorizontalDivider()
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Location", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.weight(1f))
                TextButton(onClick = {
                    permissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                }) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, modifier = Modifier.size(14.dp))
                    Text("Auto-detect", fontSize = 10.sp)
                }
            }

            DropdownSelector(
                label = "Province",
                options = metadata.provinces,
                selectedOption = province,
                onOptionSelected = { 
                    province = it
                    municipality = ""
                    barangay = ""
                }
            )

            DropdownSelector(
                label = "Municipality",
                options = metadata.municipalities[province] ?: emptyList(),
                selectedOption = municipality,
                onOptionSelected = { 
                    municipality = it
                    barangay = ""
                }
            )

            DropdownSelector(
                label = "Barangay",
                options = metadata.barangays[municipality] ?: emptyList(),
                selectedOption = barangay,
                onOptionSelected = { barangay = it }
            )

            DropdownSelector(
                label = "Target Trading Post",
                options = metadata.trading_posts,
                selectedOption = tradingPost,
                onOptionSelected = { tradingPost = it }
            )

            Spacer(modifier = Modifier.height(16.dp))
            
            Button(
                onClick = { showConfirmDialog = true },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                enabled = cropName.isNotEmpty() && barangay.isNotEmpty() && province.isNotEmpty() && yield.isNotEmpty(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Confirm Planting")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen() {
    val metadata by CropRepository.metadata.collectAsState(initial = Metadata())
    val scope = rememberCoroutineScope()
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Crops", "Provinces", "Municipalities", "Barangays", "Years", "Trading Posts")

    Scaffold(
        topBar = { TopAppBar(title = { Text("Admin Panel") }) }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            ScrollableTabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { index, title ->
                    Tab(selected = selectedTab == index, onClick = { selectedTab = index }, text = { Text(title) })
                }
            }
            
            when (selectedTab) {
                0 -> MetadataListManager(
                    title = "Manage Crops",
                    items = metadata.highland_crops,
                    onAdd = { name -> scope.launch { CropRepository.addCropMetadata(name) } },
                    onDelete = { name -> scope.launch { CropRepository.deleteCropMetadata(name) } }
                )
                1 -> MetadataListManager(
                    title = "Manage Provinces",
                    items = metadata.provinces,
                    onAdd = { name -> 
                        val newList = (metadata.provinces + name).sorted()
                        scope.launch { CropRepository.updateMetadata(metadata.copy(provinces = newList)) }
                    },
                    onDelete = { name ->
                        val newList = metadata.provinces.filter { it != name }
                        scope.launch { CropRepository.updateMetadata(metadata.copy(provinces = newList)) }
                    }
                )
                2 -> MunicipalityManager(metadata, scope)
                3 -> BarangayManager(metadata, scope)
                4 -> MetadataListManager(
                    title = "Manage Years",
                    items = metadata.years,
                    onAdd = { name ->
                        val newList = (metadata.years + name).sorted()
                        scope.launch { CropRepository.updateMetadata(metadata.copy(years = newList)) }
                    },
                    onDelete = { name ->
                        val newList = metadata.years.filter { it != name }
                        scope.launch { CropRepository.updateMetadata(metadata.copy(years = newList)) }
                    }
                )
                5 -> MetadataListManager(
                    title = "Manage Trading Posts",
                    items = metadata.trading_posts,
                    onAdd = { name ->
                        val newList = (metadata.trading_posts + name).sorted()
                        scope.launch { CropRepository.updateMetadata(metadata.copy(trading_posts = newList)) }
                    },
                    onDelete = { name ->
                        val newList = metadata.trading_posts.filter { it != name }
                        scope.launch { CropRepository.updateMetadata(metadata.copy(trading_posts = newList)) }
                    }
                )
            }
        }
    }
}

@Composable
fun MetadataListManager(
    title: String, 
    items: List<String>, 
    onAdd: (String) -> Unit,
    onDelete: (String) -> Unit
) {
    var text by remember { mutableStateOf("") }

    Column(modifier = Modifier.padding(16.dp).fillMaxSize()) {
        Text(title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = text, 
                onValueChange = { text = it }, 
                label = { Text("Add New Item") }, 
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(8.dp)
            )
            IconButton(onClick = { if (text.isNotBlank()) { onAdd(text); text = "" } }) {
                Icon(Icons.Default.Add, contentDescription = "Add")
            }
        }
        LazyColumn(modifier = Modifier.weight(1f)) {
            items(items) { item ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), 
                    horizontalArrangement = Arrangement.SpaceBetween, 
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(item)
                    IconButton(onClick = { onDelete(item) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red)
                    }
                }
            }
        }
    }
}

@Composable
fun MunicipalityManager(metadata: Metadata, scope: kotlinx.coroutines.CoroutineScope) {
    var selectedProvince by remember { mutableStateOf("") }
    var newMuni by remember { mutableStateOf("") }
    
    Column(modifier = Modifier.padding(16.dp).fillMaxSize()) {
        DropdownSelector(label = "Select Province", options = metadata.provinces, selectedOption = selectedProvince, onOptionSelected = { selectedProvince = it })
        
        if (selectedProvince.isNotEmpty()) {
            val munis = metadata.municipalities[selectedProvince] ?: emptyList()
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = newMuni, 
                    onValueChange = { newMuni = it }, 
                    label = { Text("Add Municipality") }, 
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp)
                )
                IconButton(onClick = {
                    if (newMuni.isNotBlank()) {
                        val newMap = metadata.municipalities.toMutableMap()
                        val current = newMap[selectedProvince]?.toMutableList() ?: mutableListOf()
                        current.add(newMuni)
                        newMap[selectedProvince] = current.sorted()
                        scope.launch { CropRepository.updateMetadata(metadata.copy(municipalities = newMap)) }
                        newMuni = ""
                    }
                }) { Icon(Icons.Default.Add, contentDescription = null) }
            }
            LazyColumn {
                items(munis) { muni ->
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(muni)
                        IconButton(onClick = {
                            val newMap = metadata.municipalities.toMutableMap()
                            val current = newMap[selectedProvince]?.toMutableList() ?: mutableListOf()
                            current.remove(muni)
                            newMap[selectedProvince] = current
                            scope.launch { CropRepository.updateMetadata(metadata.copy(municipalities = newMap)) }
                        }) { Icon(Icons.Default.Delete, contentDescription = null, tint = Color.Red) }
                    }
                }
            }
        }
    }
}

@Composable
fun BarangayManager(metadata: Metadata, scope: kotlinx.coroutines.CoroutineScope) {
    var selectedProvince by remember { mutableStateOf("") }
    var selectedMuni by remember { mutableStateOf("") }
    var newBrgy by remember { mutableStateOf("") }

    Column(modifier = Modifier.padding(16.dp).fillMaxSize()) {
        DropdownSelector(label = "Select Province", options = metadata.provinces, selectedOption = selectedProvince, onOptionSelected = { selectedProvince = it; selectedMuni = "" })
        DropdownSelector(label = "Select Municipality", options = metadata.municipalities[selectedProvince] ?: emptyList(), selectedOption = selectedMuni, onOptionSelected = { selectedMuni = it })
        
        if (selectedMuni.isNotEmpty()) {
            val brgys = metadata.barangays[selectedMuni] ?: emptyList()
            Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = newBrgy, 
                    onValueChange = { newBrgy = it }, 
                    label = { Text("Add Barangay") }, 
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp)
                )
                IconButton(onClick = {
                    if (newBrgy.isNotBlank()) {
                        val newMap = metadata.barangays.toMutableMap()
                        val current = newMap[selectedMuni]?.toMutableList() ?: mutableListOf()
                        current.add(newBrgy)
                        newMap[selectedMuni] = current.sorted()
                        scope.launch { CropRepository.updateMetadata(metadata.copy(barangays = newMap)) }
                        newBrgy = ""
                    }
                }) { Icon(Icons.Default.Add, contentDescription = null) }
            }
            LazyColumn {
                items(brgys) { brgy ->
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(brgy)
                        IconButton(onClick = {
                            val newMap = metadata.barangays.toMutableMap()
                            val current = newMap[selectedMuni]?.toMutableList() ?: mutableListOf()
                            current.remove(brgy)
                            newMap[selectedMuni] = current
                            scope.launch { CropRepository.updateMetadata(metadata.copy(barangays = newMap)) }
                        }) { Icon(Icons.Default.Delete, contentDescription = null, tint = Color.Red) }
                    }
                }
            }
        }
    }
}
