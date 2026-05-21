package com.example.a216381_cikguizwan_lab5

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import coil.compose.AsyncImage

data class BookingRecord(
    val id: String,
    val restaurantName: String,
    val restaurantImage: String,
    val customerName: String,
    val bookingDate: String
)

data class DeliveryRecord(
    val id: String,
    val foodName: String,
    val restaurantName: String,
    val customerName: String,
    val address: String,
    val price: String
)

data class MenuItem(val name: String, val price: String, val image: String)
data class Restaurant(
    val name: String, val rating: String, val distance: String, val location: String,
    val imageUrl: String, val category: String, val description: String, val menuItems: List<MenuItem>
)

data class BookingUiState(
    val customerName: String = "",
    val bookingDate: String = "",
    val selectedRestaurant: String = "",
    val restaurantImage: String = "",
    val lastActionSummary: String = "",
    val lastActionPrice: String = "",
    val confirmedBookings: List<BookingRecord> = emptyList(),
    val confirmedOrders: List<DeliveryRecord> = emptyList(),
    val userBio: String = "SDG 2: Zero Hunger Supporter",
    val userEmail: String = "",
    val userPhone: String = ""
)


class NomNomSqliteHelper(context: Context) : SQLiteOpenHelper(context, "NomNomNative.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE booking_table (id TEXT PRIMARY KEY, restaurantName TEXT, restaurantImage TEXT, customerName TEXT, bookingDate TEXT)")
        db.execSQL("CREATE TABLE delivery_table (id TEXT PRIMARY KEY, foodName TEXT, restaurantName TEXT, customerName TEXT, address TEXT, price TEXT)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS booking_table")
        db.execSQL("DROP TABLE IF EXISTS delivery_table")
        onCreate(db)
    }

    fun insertBooking(booking: BookingRecord) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("id", booking.id)
            put("restaurantName", booking.restaurantName)
            put("restaurantImage", booking.restaurantImage)
            put("customerName", booking.customerName)
            put("bookingDate", booking.bookingDate)
        }
        db.insert("booking_table", null, values)
    }

    fun getAllBookings(): List<BookingRecord> {
        val list = mutableListOf<BookingRecord>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM booking_table", null)
        if (cursor.moveToFirst()) {
            do {
                list.add(BookingRecord(
                    cursor.getString(0), cursor.getString(1), cursor.getString(2),
                    cursor.getString(3), cursor.getString(4)
                ))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun deleteBooking(id: String) {
        writableDatabase.delete("booking_table", "id = ?", arrayOf(id))
    }

    fun insertOrder(order: DeliveryRecord) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("id", order.id)
            put("foodName", order.foodName)
            put("restaurantName", order.restaurantName)
            put("customerName", order.customerName)
            put("address", order.address)
            put("price", order.price)
        }
        db.insert("delivery_table", null, values)
    }

    fun getAllOrders(): List<DeliveryRecord> {
        val list = mutableListOf<DeliveryRecord>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM delivery_table", null)
        if (cursor.moveToFirst()) {
            do {
                list.add(DeliveryRecord(
                    cursor.getString(0), cursor.getString(1), cursor.getString(2),
                    cursor.getString(3), cursor.getString(4), cursor.getString(5)
                ))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }

    fun deleteOrder(id: String) {
        writableDatabase.delete("delivery_table", "id = ?", arrayOf(id))
    }
}


class BookingViewModel(private val dbHelper: NomNomSqliteHelper) : ViewModel() {
    var uiState by mutableStateOf(BookingUiState())
        private set

    init {
        refreshData()
    }

    fun refreshData() {
        uiState = uiState.copy(
            confirmedBookings = dbHelper.getAllBookings(),
            confirmedOrders = dbHelper.getAllOrders()
        )
    }

    fun updateName(n: String) { uiState = uiState.copy(customerName = n) }
    fun updateDate(d: String) { uiState = uiState.copy(bookingDate = d) }
    fun updateBio(b: String) { uiState = uiState.copy(userBio = b) }
    fun updateEmail(e: String) { uiState = uiState.copy(userEmail = e) }
    fun updatePhone(p: String) { uiState = uiState.copy(userPhone = p) }
    fun setBookingDetails(n: String, img: String) { uiState = uiState.copy(selectedRestaurant = n, restaurantImage = img) }

    fun confirmTableBooking() {
        val new = BookingRecord(System.currentTimeMillis().toString(), uiState.selectedRestaurant, uiState.restaurantImage, uiState.customerName, uiState.bookingDate)
        dbHelper.insertBooking(new)
        uiState = uiState.copy(
            lastActionSummary = "Reserved for ${uiState.customerName} on ${uiState.bookingDate}",
            lastActionPrice = "Booking Confirmed"
        )
        refreshData()
    }

    fun confirmFoodOrder(food: String, res: String, custName: String, addr: String, price: String) {
        val new = DeliveryRecord(System.currentTimeMillis().toString(), food, res, custName, addr, price)
        dbHelper.insertOrder(new)
        uiState = uiState.copy(
            selectedRestaurant = res,
            lastActionSummary = "Ordered: $food\nReceiver: $custName\nDeliver to: $addr",
            lastActionPrice = price
        )
        refreshData()
    }

    fun removeOrder(orderId: String) {
        dbHelper.deleteOrder(orderId)
        refreshData()
    }

    fun removeBooking(bookingId: String) {
        dbHelper.deleteBooking(bookingId)
        refreshData()
    }
}

class BookingViewModelFactory(private val dbHelper: NomNomSqliteHelper) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BookingViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return BookingViewModel(dbHelper) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}

// Static Application Data Source
val restaurantList = listOf(
    Restaurant("BBQ House 🔥", "4.5", "1 km", "Kuala Lumpur", "https://images.unsplash.com/photo-1555939594-58d7cb561ad1?w=800", "Western", "Premium smoked meats and authentic BBQ flavors.",
        listOf(
            MenuItem("Signature Beef Ribs", "RM 45.00", "https://images.unsplash.com/photo-1544025162-d76694265947?w=400"),
            MenuItem("Grilled Chicken Wings", "RM 18.00", "https://images.unsplash.com/photo-1527477396000-e27163b481c2?w=400"),
            MenuItem("Lamb Chop", "RM 38.00", "https://www.internationalcuisine.com/wp-content/uploads/2017/07/New-Zealand-Lamb.-chops-1-684x1024.jpg"),
            MenuItem("Coleslaw Salad", "RM 6.00", "https://images.unsplash.com/photo-1550304943-4f24f54ddde9?w=400")
        )
    ),
    Restaurant("Sushi King 🍣", "4.2", "2 km", "Subang", "https://images.stockcake.com/public/a/5/8/a58f1cfe-fe92-4c01-8618-99c0f479a7f0_large/delicious-sushi-platter-stockcake.jpg", "Japanese", "Freshly sliced sashimi and hand-rolled maki.",
        listOf(
            MenuItem("Salmon Sashimi", "RM 32.00", "https://images.unsplash.com/photo-1583623025817-d180a2221d0a?w=400"),
            MenuItem("Tempura Prawn", "RM 22.00", "https://images.unsplash.com/photo-1599487488170-d11ec9c172f0?w=400"),
            MenuItem("Chicken Katsu Don", "RM 19.50", "https://www.marionskitchen.com/wp-content/uploads/2023/03/Katsudon-05.jpg"),
            MenuItem("Miso Soup", "RM 5.00", "https://cdn.foodaciously.com/static/recipes/4d87a644-f898-4736-86ec-f9f039503245/vegan-daikon-miso-soup-recipe-c952aaa4df61c8a62d5727501bd774dc-1280.webp")
        )
    ),
    Restaurant("Pizza Hut 🍕", "4.6", "1.5 km", "Bangi", "https://images.unsplash.com/photo-1513104890138-7c749659a591?w=800", "Western", "World-famous pizzas and pasta combos.",
        listOf(
            MenuItem("Hawaiian Chicken", "RM 25.00", "https://images.unsplash.com/photo-1565299624946-b28f40a0ae38?w=400"),
            MenuItem("Garlic Bread", "RM 8.50", "https://cookingwithmammac.com/wp-content/uploads/2024/02/Italian-Garlic-Bread-Pic.jpg"),
            MenuItem("Pepperoni Feast", "RM 32.00", "https://images.unsplash.com/photo-1604382354936-07c5d9983bd3?w=400"),
            MenuItem("Mushroom Soup", "RM 12.00", "https://images.unsplash.com/photo-1547592166-23ac45744acd?w=400")
        )
    ),
    Restaurant("Nasi Lemak Corner 🍛", "4.8", "0.5 km", "Bangi", "https://foreignfork.com/wp-content/uploads/2025/10/Feature-Image-Nasi-Lemak-25.jpg", "Malay", "Authentic Malaysian flavors with spicy sambal and fragrant coconut rice.",
        listOf(
            MenuItem("Nasi Lemak Ayam", "RM 12.50", "https://www.malaymail.com/uploads/imported_images/2018/2018-10/nasi_lemak_ayam_goreng_041018_1.jpg"),
            MenuItem("Rendang Daging", "RM 15.00", "https://images.unsplash.com/photo-1589302168068-964664d93dc0?w=400"),
            MenuItem("Sambal Sotong", "RM 8.00", "https://cdn.motherhood.com.my/wp-content/uploads/sites/2/2021/09/22111340/motherhoodcommy-5.jpg"),
            MenuItem("Teh Tarik Kaw", "RM 3.50", "https://media-cdn.tripadvisor.com/media/photo-s/15/1f/a6/79/teh-tarik-a-hot-milk.jpg")
        )
    )
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val context = LocalContext.current

            val dbHelper = remember { NomNomSqliteHelper(context) }
            val navController = rememberNavController()
            val bookingVM: BookingViewModel = viewModel(factory = BookingViewModelFactory(dbHelper))

            MaterialTheme {
                Scaffold(bottomBar = { BottomNavBar(navController) }) { padding ->
                    NavHost(navController, "home", Modifier.padding(padding)) {
                        composable("home") { MainScreen(navController, bookingVM) }
                        composable(route = "search_main?q={q}", arguments = listOf(navArgument("q") { defaultValue = "" })) {
                            SearchResultPage(navController, it.arguments?.getString("q") ?: "", bookingVM)
                        }
                        composable("saved") { SavedBookingsScreen(navController, bookingVM) }
                        composable("profile") { ProfileScreen(bookingVM) }
                        composable("booking_form") { BookingFormScreen(navController, bookingVM) }
                        composable("summary_screen") { SummaryScreen(navController, bookingVM) }
                        composable("menu_page/{resName}") { MenuPage(navController, it.arguments?.getString("resName") ?: "", bookingVM) }
                        composable("delivery_form/{food}/{res}/{price}") {
                            DeliveryFormScreen(navController, bookingVM, it.arguments?.getString("food") ?: "", it.arguments?.getString("res") ?: "", it.arguments?.getString("price") ?: "")
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun ProfileScreen(viewModel: BookingViewModel) {
    val state = viewModel.uiState
    var isEditing by remember { mutableStateOf(false) }
    val profileGradient = Brush.verticalGradient(listOf(Color(0xFF6366F1), Color(0xFFEC4899)))

    val isEmailValid = state.userEmail.contains("@") && state.userEmail.contains(".")
    val isPhoneValid = state.userPhone.length >= 10 && state.userPhone.all { it.isDigit() || it == '-' }

    Column(Modifier.fillMaxSize().background(Color(0xFFF8F9FF)).verticalScroll(rememberScrollState())) {
        Box(modifier = Modifier.fillMaxWidth().height(200.dp)) {
            Canvas(modifier = Modifier.fillMaxSize()) { drawRect(brush = profileGradient) }
            Column(
                Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Surface(Modifier.size(100.dp), shape = CircleShape, color = Color.White, shadowElevation = 8.dp) {
                    Icon(Icons.Default.Person, null, Modifier.padding(20.dp).size(60.dp), tint = Color(0xFF6366F1))
                }
                Spacer(Modifier.height(10.dp))
                Text(state.customerName.ifBlank { "NomNom Hero" }, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
            }
        }

        Surface(
            modifier = Modifier.fillMaxSize().offset(y = (-30).dp),
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
            color = Color.White
        ) {
            Column(Modifier.padding(24.dp)) {
                if (isEditing) {
                    Text("Edit Personal Details", fontWeight = FontWeight.Black, fontSize = 20.sp, color = Color(0xFF6366F1))
                    Spacer(Modifier.height(20.dp))

                    OutlinedTextField(state.customerName, { viewModel.updateName(it) }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                    Spacer(Modifier.height(16.dp))

                    OutlinedTextField(
                        value = state.userEmail,
                        onValueChange = { viewModel.updateEmail(it) },
                        label = { Text("Email Address") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        isError = !isEmailValid && state.userEmail.isNotEmpty()
                    )
                    if (!isEmailValid && state.userEmail.isNotEmpty()) {
                        Text("Please enter a valid email address", color = Color.Red, fontSize = 12.sp, modifier = Modifier.padding(start = 8.dp, top = 4.dp))
                    }
                    Spacer(Modifier.height(16.dp))

                    OutlinedTextField(
                        value = state.userPhone,
                        onValueChange = { viewModel.updatePhone(it) },
                        label = { Text("Phone Number") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        isError = !isPhoneValid && state.userPhone.isNotEmpty()
                    )
                    if (!isPhoneValid && state.userPhone.isNotEmpty()) {
                        Text("Please enter a correct phone number", color = Color.Red, fontSize = 12.sp, modifier = Modifier.padding(start = 8.dp, top = 4.dp))
                    }

                    Button(
                        onClick = { isEditing = false },
                        enabled = isEmailValid && isPhoneValid && state.customerName.isNotEmpty(),
                        modifier = Modifier.fillMaxWidth().padding(top = 24.dp).height(55.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1))
                    ) { Text("Save Profile", fontWeight = FontWeight.Bold, fontSize = 16.sp) }

                } else {
                    ProfileDetailItem("NAME", state.customerName.ifBlank { "Not Set" }, Icons.Default.Person)
                    ProfileDetailItem("EMAIL", state.userEmail.ifBlank { "Not Set" }, Icons.Default.Email)
                    ProfileDetailItem("PHONE", state.userPhone.ifBlank { "Not Set" }, Icons.Default.Phone)

                    Button(
                        onClick = { isEditing = true },
                        modifier = Modifier.fillMaxWidth().padding(top = 24.dp).height(50.dp),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Color(0xFF6366F1)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF6366F1))
                    ) { Text("Edit Profile", fontWeight = FontWeight.Bold) }
                }

                Spacer(Modifier.height(40.dp))

                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFFFDF2F8))) {
                    Column(Modifier.padding(20.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("😋", fontSize = 24.sp)
                            Spacer(Modifier.width(10.dp))
                            Text("NomNom", fontWeight = FontWeight.Black, color = Color(0xFFEC4899), fontSize = 18.sp)
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("NomNom — small bites, big smiles", fontSize = 13.sp, color = Color.DarkGray, lineHeight = 20.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileDetailItem(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(Modifier.fillMaxWidth().padding(vertical = 15.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(40.dp).background(Color(0xFFF0F2FF), CircleShape), contentAlignment = Alignment.Center) {
            Icon(icon, null, Modifier.size(18.dp), tint = Color(0xFF6366F1))
        }
        Spacer(Modifier.width(16.dp))
        Column {
            Text(label, fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
            Text(value, fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color.Black)
        }
    }
    HorizontalDivider(thickness = 0.5.dp, color = Color(0xFFF1F1F1))
}

@Composable
fun SummaryScreen(navController: NavController, viewModel: BookingViewModel) {
    val state = viewModel.uiState
    val bgGradient = Brush.verticalGradient(listOf(Color(0xFF6366F1), Color(0xFFEC4899)))
    val funMessages = listOf("Noms Confirmed! 😋", "Nom-tastic! ✨", "Cravings: Locked In! 🍕", "Officially Nom-worthy! 🌟")
    val randomSuccess = remember { funMessages.random() }

    Box(Modifier.fillMaxSize().background(bgGradient), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier.padding(24.dp).fillMaxWidth().clip(RoundedCornerShape(32.dp)).background(Color.White).padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Default.CheckCircle, null, Modifier.size(80.dp), tint = Color(0xFF4CAF50))
            Spacer(Modifier.height(16.dp))
            Text(text = randomSuccess, fontSize = 24.sp, fontWeight = FontWeight.Black, color = Color.Black)
            Text("Your request has been processed.", fontSize = 14.sp, color = Color.Gray)

            HorizontalDivider(Modifier.padding(vertical = 24.dp), thickness = 1.dp, color = Color.LightGray)

            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.Start) {
                Text("RESTAURANT", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                Text(state.selectedRestaurant, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)

                Spacer(Modifier.height(16.dp))

                Text("TRANSACTION DETAILS", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                Text(state.lastActionSummary, fontSize = 15.sp, fontWeight = FontWeight.Medium, lineHeight = 20.sp)

                Spacer(Modifier.height(16.dp))

                Text("STATUS / TOTAL", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                Text(state.lastActionPrice, fontSize = 20.sp, fontWeight = FontWeight.Black, color = Color(0xFF6366F1))
            }

            Spacer(Modifier.height(32.dp))

            Button(
                onClick = { navController.navigate("home") { popUpTo("home") { inclusive = true } } },
                modifier = Modifier.fillMaxWidth().height(55.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1))
            ) { Text("Back to Home", fontWeight = FontWeight.Bold) }
        }
    }
}

@Composable
fun MainScreen(navController: NavController, viewModel: BookingViewModel) {
    var searchQuery by remember { mutableStateOf("") }
    val mainGradient = Brush.verticalGradient(listOf(Color(0xFFEDE9FE), Color(0xFFE0E7FF), Color.White))
    LazyColumn(modifier = Modifier.fillMaxSize().background(mainGradient)) {
        item { TopHeader() }
        item { SearchBarStyled(searchQuery, { searchQuery = it }, { navController.navigate("search_main?q=$searchQuery") }) }
        item { PromotionalDeals() }
        item { FoodCategories() }
        item { CityChips() }
        item { Text("Discover Tasty Deals ✨", style = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.Black), modifier = Modifier.padding(16.dp)) }
        items(restaurantList) { RestaurantCard(it, navController, viewModel) }
    }
}

@Composable
fun RestaurantCard(res: Restaurant, navController: NavController, viewModel: BookingViewModel) {
    var expanded by remember { mutableStateOf(false) }
    val buttonGradient = Brush.horizontalGradient(colors = listOf(Color(0xFF6366F1), Color(0xFFEC4899)))

    ElevatedCard(
        modifier = Modifier.padding(16.dp, 8.dp).fillMaxWidth().animateContentSize().clickable { expanded = !expanded },
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = Color.White)
    ) {
        Column {
            Box {
                AsyncImage(res.imageUrl, null, Modifier.height(180.dp).fillMaxWidth(), contentScale = ContentScale.Crop)
                Surface(Modifier.align(Alignment.TopEnd).padding(12.dp), shape = CircleShape, color = Color.White.copy(0.9f)) {
                    Text("⭐ ${res.rating}", Modifier.padding(horizontal = 8.dp, vertical = 4.dp), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
            Column(Modifier.padding(16.dp)) {
                Text(res.name, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                Text("${res.distance} • ${res.category}", color = Color.Gray, fontSize = 12.sp)
                if (expanded) {
                    Text(res.description, modifier = Modifier.padding(vertical = 8.dp), fontSize = 14.sp)
                    Button(
                        onClick = {
                            viewModel.setBookingDetails(res.name, res.imageUrl)
                            navController.navigate("menu_page/${res.name}")
                        },
                        modifier = Modifier.fillMaxWidth().height(50.dp),
                        contentPadding = PaddingValues(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent)
                    ) {
                        Box(modifier = Modifier.fillMaxSize().background(buttonGradient), contentAlignment = Alignment.Center) {
                            Text("Order Now", fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuPage(navController: NavController, resName: String, viewModel: BookingViewModel) {
    val restaurant = restaurantList.find { it.name == resName }
    Scaffold(
        topBar = { CenterAlignedTopAppBar(title = { Text(resName, fontWeight = FontWeight.Black) }, navigationIcon = { IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } }) },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = { navController.navigate("booking_form") }, containerColor = Color(0xFFEC4899), contentColor = Color.White) {
                Icon(Icons.Default.DateRange, null); Text(" Book Table")
            }
        }
    ) { p ->
        LazyColumn(Modifier.padding(p).fillMaxSize()) {
            restaurant?.menuItems?.let { items ->
                items(items) { item ->
                    ListItem(
                        headlineContent = { Text(item.name, fontWeight = FontWeight.Bold, fontSize = 18.sp) },
                        supportingContent = { Text(item.price, color = Color(0xFF6366F1), fontWeight = FontWeight.Black, fontSize = 16.sp) },
                        leadingContent = { AsyncImage(item.image, null, Modifier.size(70.dp).clip(RoundedCornerShape(12.dp)), contentScale = ContentScale.Crop) },
                        trailingContent = {
                            IconButton(onClick = { navController.navigate("delivery_form/${item.name}/${resName}/${item.price}") }, Modifier.background(Color(0xFF6366F1), CircleShape).size(36.dp)) {
                                Icon(Icons.Default.Add, null, tint = Color.White)
                            }
                        }
                    )
                    HorizontalDivider(Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = Color.LightGray)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchResultPage(navController: NavController, initialQuery: String, viewModel: BookingViewModel) {
    var searchQuery by remember { mutableStateOf(initialQuery) }
    val filtered = restaurantList.filter { it.name.contains(searchQuery, true) || it.category.contains(searchQuery, true) }
    Scaffold(topBar = { TopAppBar(title = { Text("Search Results") }, navigationIcon = { IconButton(onClick = { navController.popBackStack() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } }) }) { p ->
        Column(Modifier.padding(p)) {
            SearchBarStyled(searchQuery, { searchQuery = it }, {})
            LazyColumn { items(filtered) { RestaurantCard(it, navController, viewModel) } }
        }
    }
}

@Composable
fun SavedBookingsScreen(navController: NavController, viewModel: BookingViewModel) {
    val state = viewModel.uiState
    val context = LocalContext.current

    var showDeleteDialog by remember { mutableStateOf(false) }
    var itemToDeleteId by remember { mutableStateOf("") }
    var isOrderDelete by remember { mutableStateOf(true) }

    var showPaymentSheet by remember { mutableStateOf(false) }
    var paymentTitle by remember { mutableStateOf("") }
    var paymentSubtitle by remember { mutableStateOf("") }
    var paymentBasePrice by remember { mutableStateOf("") }
    var restaurantCity by remember { mutableStateOf("") }
    var deliveryAddress by remember { mutableStateOf("") }
    var isTableBookingFlow by remember { mutableStateOf(false) }

    var showSuccessDialog by remember { mutableStateOf(false) }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Confirm Cancel") },
            text = { Text("Are you sure you want to cancel this ${if (isOrderDelete) "order" else "booking"}?") },
            confirmButton = {
                TextButton(onClick = {
                    if (isOrderDelete) viewModel.removeOrder(itemToDeleteId) else viewModel.removeBooking(itemToDeleteId)
                    showDeleteDialog = false
                    Toast.makeText(context, "Cancelled successfully", Toast.LENGTH_SHORT).show()
                }) { Text("Yes, Confirm", color = Color.Red) }
            },
            dismissButton = { TextButton(onClick = { showDeleteDialog = false }) { Text("No") } }
        )
    }

    if (showSuccessDialog) {
        AlertDialog(
            onDismissRequest = { showSuccessDialog = false },
            confirmButton = {
                Button(
                    onClick = { showSuccessDialog = false },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)) // Gorgeous Emerald Green
                ) {
                    Text("Awesome!", fontWeight = FontWeight.Bold, color = Color.White)
                }
            },
            title = null,
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Aesthetic Circle Icon Badge
                    Box(
                        modifier = Modifier
                            .size(70.dp)
                            .background(Color(0xDDE6F4EA), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = Color(0xFF10B981),
                            modifier = Modifier.size(45.dp)
                        )
                    }
                    Spacer(Modifier.height(20.dp))
                    Text("Payment Successful!", fontSize = 22.sp, fontWeight = FontWeight.Black, color = Color(0xFF1F2937))
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (isTableBookingFlow) "Your table is fully locked in and reserved. See you there! 🍽️✨" else "Your order has been pushed to the kitchen pipeline. Get ready to feast! 😋🛵",
                        fontSize = 14.sp,
                        color = Color.Gray,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        lineHeight = 20.sp
                    )
                }
            },
            shape = RoundedCornerShape(28.dp),
            containerColor = Color.White
        )
    }

    if (showPaymentSheet) {
        AlertDialog(
            onDismissRequest = { showPaymentSheet = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Payment, contentDescription = null, tint = Color(0xFF6366F1))
                    Spacer(Modifier.width(8.dp))
                    Text("Payment Procedure", fontWeight = FontWeight.Black)
                }
            },
            text = {
                Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    Text("Transaction Context:", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
                    Text(paymentTitle, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Color.Black)
                    Text(paymentSubtitle, fontSize = 14.sp, color = Color.DarkGray, modifier = Modifier.padding(bottom = 12.dp))

                   val rawPriceString = paymentBasePrice.replace("RM", "").trim()
                    val priceVal = rawPriceString.toDoubleOrNull() ?: 0.0

                    val sstPercentage: Double
                    val additionalFee: Double
                    val feeLabel: String
                    val statusTagText: String
                    val statusTagBg: Color
                    val statusTagContent: Color
                    val statusIcon: androidx.compose.ui.graphics.vector.ImageVector

                    if (isTableBookingFlow) {
                       sstPercentage = 5.0 // Standard Restaurant Dine-in Service Tax
                        additionalFee = 3.50 // Fixed Table Reservation/Amenity Fee
                        feeLabel = "Table Reservation Fee"
                        statusTagText = "Dine-In Reservation ($sstPercentage% Service SST)"
                        statusTagBg = Color(0xFFE8F0FE) // Light Aesthetic Blue
                        statusTagContent = Color(0xFF1A73E8)
                        statusIcon = Icons.Default.Restaurant
                    } else {
                        val isNearBy = deliveryAddress.contains(restaurantCity, ignoreCase = true) || restaurantCity.isBlank()
                        sstPercentage = if (isNearBy) 2.0 else 6.0
                        additionalFee = if (isNearBy) 2.00 else 7.00
                        feeLabel = "Delivery Fee"
                        statusTagText = if (isNearBy) "Near Zone Delivery ($sstPercentage% SST)" else "Far Zone Delivery ($sstPercentage% SST)"
                        statusTagBg = if (isNearBy) Color(0xFFE6F4EA) else Color(0xFFFCE8E6)
                        statusTagContent = if (isNearBy) Color(0xFF137333) else Color(0xFFC5221F)
                        statusIcon = if (isNearBy) Icons.Default.DirectionsWalk else Icons.Default.DirectionsCar
                    }

                    val sstTax = priceVal * (sstPercentage / 100.0)
                    val grandTotal = priceVal + sstTax + additionalFee

                    Card(
                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                        colors = CardDefaults.cardColors(containerColor = statusTagBg)
                    ) {
                        Row(Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(statusIcon, null, tint = statusTagContent, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(statusTagText, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = statusTagContent)
                        }
                    }

                    HorizontalDivider(color = Color.LightGray, thickness = 0.5.dp)
                    Spacer(Modifier.height(12.dp))

                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), Arrangement.SpaceBetween) {
                        Text(if(isTableBookingFlow) "Table Deposit Subtotal" else "Food Items Subtotal", color = Color.Gray)
                        Text("RM ${String.format("%.2f", priceVal)}", fontWeight = FontWeight.Medium)
                    }
                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), Arrangement.SpaceBetween) {
                        Text("SST Tax ($sstPercentage%)", color = Color.Gray)
                        Text("RM ${String.format("%.2f", sstTax)}", fontWeight = FontWeight.Medium)
                    }
                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), Arrangement.SpaceBetween) {
                        Text(feeLabel, color = Color.Gray)
                        Text("RM ${String.format("%.2f", additionalFee)}", fontWeight = FontWeight.Medium)
                    }

                    Spacer(Modifier.height(8.dp))
                    HorizontalDivider(color = Color.LightGray, thickness = 1.dp)
                    Spacer(Modifier.height(12.dp))

                    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                        Text("Total Amount Due", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text("RM ${String.format("%.2f", grandTotal)}", fontWeight = FontWeight.Black, color = Color(0xFF6366F1), fontSize = 22.sp)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showPaymentSheet = false
                        showSuccessDialog = true // Pop up our new aesthetic message window!
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1))
                ) {
                    Text("Proceed to Pay", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            },
            dismissButton = {
                TextButton(onClick = { showPaymentSheet = false }, modifier = Modifier.fillMaxWidth()) {
                    Text("Cancel Transaction", color = Color.Gray)
                }
            }
        )
    }

    // Main Layout View Container
    LazyColumn(Modifier.fillMaxSize().padding(16.dp)) {
        item { Text("My Activity History", fontWeight = FontWeight.Black, fontSize = 28.sp) }

        // Section A: Food Orders List
        item { Text("Orders", fontWeight = FontWeight.Bold, color = Color(0xFF6366F1), modifier = Modifier.padding(top = 16.dp), fontSize = 20.sp) }
        items(state.confirmedOrders) { order ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp)
                    .clickable {
                        val matchingRes = restaurantList.find { it.name == order.restaurantName }
                        restaurantCity = matchingRes?.location ?: "Kuala Lumpur"
                        deliveryAddress = order.address

                        isTableBookingFlow = false // Triggers delivery calculation layout
                        paymentTitle = order.foodName
                        paymentSubtitle = "From ${order.restaurantName}\nMerchant: $restaurantCity • Delivery: $deliveryAddress"
                        paymentBasePrice = order.price
                        showPaymentSheet = true
                    },
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(order.foodName, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(order.restaurantName, fontSize = 14.sp, color = Color.Gray)
                        Text("Receiver: ${order.customerName}", fontSize = 15.sp, fontWeight = FontWeight.Medium)
                        Text("Deliver to: ${order.address}", fontSize = 14.sp, color = Color.DarkGray)
                    }
                    Text(order.price, fontWeight = FontWeight.Black, color = Color(0xFF6366F1), fontSize = 18.sp)
                    IconButton(onClick = { itemToDeleteId = order.id; isOrderDelete = true; showDeleteDialog = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Remove", tint = Color.Gray, modifier = Modifier.size(28.dp))
                    }
                }
            }
        }

        // Section B: Table Bookings List
        item { Text("Table Bookings", fontWeight = FontWeight.Bold, color = Color(0xFFEC4899), modifier = Modifier.padding(top = 16.dp), fontSize = 20.sp) }
        items(state.confirmedBookings) { booking ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clickable {
                        isTableBookingFlow = true // Triggers Dine-in Service Charge layout
                        paymentTitle = "Table Reservation: ${booking.restaurantName}"
                        paymentSubtitle = "Reserved for ${booking.customerName}\nSession Timing: ${booking.bookingDate}"
                        paymentBasePrice = "RM 10.00" // Standard local booking security deposit
                        showPaymentSheet = true
                    },
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(booking.restaurantName, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text("Reserved for: ${booking.customerName} on ${booking.bookingDate}", fontSize = 15.sp, color = Color.DarkGray)
                    }
                    IconButton(onClick = { itemToDeleteId = booking.id; isOrderDelete = false; showDeleteDialog = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Remove", tint = Color.Gray, modifier = Modifier.size(28.dp))
                    }
                }
            }
        }
    }
}
@Composable
fun BookingFormScreen(navController: NavController, viewModel: BookingViewModel) {
    val state = viewModel.uiState
    val context = LocalContext.current
    Column(Modifier.fillMaxSize().padding(24.dp)) {
        Text("Booking for: ${state.selectedRestaurant}", fontWeight = FontWeight.Black, fontSize = 22.sp)
        Spacer(Modifier.height(24.dp))
        OutlinedTextField(state.customerName, { viewModel.updateName(it) }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(state.bookingDate, { viewModel.updateDate(it) }, label = { Text("Date & Time (e.g. 24 May, 8PM)") }, modifier = Modifier.fillMaxWidth())
        Button(
            onClick = {
                if (state.customerName.isBlank() || state.bookingDate.isBlank()) {
                    Toast.makeText(context, "Please fill up the information", Toast.LENGTH_SHORT).show()
                } else {
                    viewModel.confirmTableBooking()
                    navController.navigate("summary_screen")
                }
            },
            modifier = Modifier.fillMaxWidth().padding(top = 32.dp).height(55.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEC4899))
        ) { Text("Confirm Table", fontSize = 18.sp, fontWeight = FontWeight.Bold) }
    }
}

@Composable
fun DeliveryFormScreen(navController: NavController, viewModel: BookingViewModel, food: String, res: String, price: String) {
    var n by remember { mutableStateOf("") }
    var a by remember { mutableStateOf("") }
    val context = LocalContext.current
    Column(Modifier.fillMaxSize().padding(24.dp)) {
        Text("Order: $food", fontWeight = FontWeight.Black, fontSize = 22.sp)
        Text("Total: $price", color = Color(0xFF6366F1), fontWeight = FontWeight.Bold, fontSize = 20.sp)
        Spacer(Modifier.height(24.dp))
        OutlinedTextField(n, { n = it }, label = { Text("Receiver Name") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(a, { a = it }, label = { Text("Address") }, modifier = Modifier.fillMaxWidth())
        Button(
            onClick = {
                if (n.isBlank() || a.isBlank()) {
                    Toast.makeText(context, "Please fill up the information", Toast.LENGTH_SHORT).show()
                } else {
                    viewModel.confirmFoodOrder(food, res, n, a, price)
                    navController.navigate("summary_screen")
                }
            },
            modifier = Modifier.fillMaxWidth().padding(top = 32.dp).height(55.dp)
        ) { Text("Place Order", fontSize = 18.sp, fontWeight = FontWeight.Bold) }
    }
}

@Composable
fun TopHeader() {
    Row(Modifier.fillMaxWidth().padding(16.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
        Column {
            Text("LOCATION", fontSize = 10.sp, color = Color.Gray, fontWeight = FontWeight.Bold)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Place, null, tint = Color(0xFF6366F1), modifier = Modifier.size(16.dp))
                Text(" Kuala Lumpur ", fontWeight = FontWeight.Bold)
                Icon(Icons.Default.KeyboardArrowDown, null, Modifier.size(18.dp), tint = Color.Gray)
            }
        }
        Text("NOMNOM 😋", style = TextStyle(brush = Brush.linearGradient(listOf(Color(0xFF6366F1), Color(0xFFEC4899))), fontSize = 28.sp, fontWeight = FontWeight.Black))
    }
}

@Composable
fun SearchBarStyled(query: String, onQueryChange: (String) -> Unit, onSearch: () -> Unit) {
    OutlinedTextField(query, onQueryChange, Modifier.fillMaxWidth().padding(16.dp), shape = RoundedCornerShape(16.dp), leadingIcon = { Icon(Icons.Default.Search, null) }, trailingIcon = { IconButton(onClick = onSearch) { Icon(Icons.AutoMirrored.Filled.ArrowForward, null) } }, placeholder = { Text("Search...") }, colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = Color.White))
}

@Composable
fun FoodCategories() {
    val cats = listOf("🏠" to "All", "🍔" to "Western", "🍣" to "Japanese", "🍕" to "Pizza", "🍛" to "Malay")
    LazyRow(contentPadding = PaddingValues(horizontal = 16.dp)) {
        items(cats) { (emoji, label) ->
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(end = 16.dp, bottom = 8.dp)
            ) {
                Surface(
                    modifier = Modifier.size(60.dp),
                    shape = CircleShape,
                    color = Color.White,
                    shadowElevation = 2.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(emoji, fontSize = 24.sp)
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(label, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color.DarkGray)
            }
        }
    }
}

@Composable
fun PromotionalDeals() {
    val banners = listOf(
        "https://images.unsplash.com/photo-1504674900247-0877df9cc836?w=800" to "UP TO 50% OFF 🍗",
        "https://images.unsplash.com/photo-1555939594-58d7cb561ad1?w=800" to "MIDNIGHT DEALS 🔥"
    )
    LazyRow(contentPadding = PaddingValues(16.dp)) {
        items(banners) { (url, title) ->
            Card(Modifier.width(280.dp).height(150.dp).padding(end = 12.dp), shape = RoundedCornerShape(20.dp)) {
                Box {
                    AsyncImage(url, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                    Text(title, color = Color.White, modifier = Modifier.align(Alignment.Center), fontWeight = FontWeight.Black)
                }
            }
        }
    }
}

@Composable
fun CityChips() {
    val locs = listOf("KL", "Bangi", "Bangsar", "Subang", "Nilai", "Ipoh", "Melaka")
    LazyRow(contentPadding = PaddingValues(16.dp)) {
        items(locs) { city ->
            AssistChip(onClick = {}, label = { Text(city) }, Modifier.padding(end = 8.dp))
        }
    }
}

@Composable
fun BottomNavBar(navController: NavController) {
    val backStack by navController.currentBackStackEntryAsState()
    NavigationBar(containerColor = Color.White) {
        val items = listOf(
            Triple("home", Icons.Default.Home, "Home"),
            Triple("search_main", Icons.Default.Search, "Search"),
            Triple("saved", Icons.Default.Favorite, "Activity"),
            Triple("profile", Icons.Default.Person, "Profile")
        )
        items.forEach { (route, icon, label) ->
            NavigationBarItem(
                selected = backStack?.destination?.route?.startsWith(route) == true,
                onClick = { navController.navigate(route) },
                icon = { Icon(icon, null) },
                label = { Text(label) }
            )
        }
    }
}