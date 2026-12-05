package com.bondhu.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val BondhuBlue = Color(0xFF1769D2)
private val PaleBlue = Color(0xFFEAF3FF)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { BondhuApp() }
    }
}

@Composable
fun BondhuApp() {
    var page by remember { mutableStateOf("login") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var loggedInName by remember { mutableStateOf("") }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = BondhuBlue,
            secondary = Color(0xFF4B8FE8),
            background = Color(0xFFF7F9FC)
        )
    ) {
        Surface(Modifier.fillMaxSize(), color = Color(0xFFF7F9FC)) {
            when (page) {
                "login" -> AuthScreen(
                    isRegister = false,
                    username = username,
                    password = password,
                    onUsername = { username = it },
                    onPassword = { password = it },
                    onSubmit = {
                        if (username.isNotBlank() && password.length >= 6) {
                            loggedInName = username
                            page = "home"
                        }
                    },
                    onSwitch = { page = "register" }
                )
                "register" -> AuthScreen(
                    isRegister = true,
                    username = username,
                    password = password,
                    onUsername = { username = it },
                    onPassword = { password = it },
                    onSubmit = {
                        if (username.isNotBlank() && password.length >= 6) {
                            loggedInName = username
                            page = "home"
                        }
                    },
                    onSwitch = { page = "login" }
                )
                else -> HomeScreen(
                    username = loggedInName,
                    onLogout = { page = "login"; password = "" }
                )
            }
        }
    }
}

@Composable
fun AuthScreen(
    isRegister: Boolean,
    username: String,
    password: String,
    onUsername: (String) -> Unit,
    onPassword: (String) -> Unit,
    onSubmit: () -> Unit,
    onSwitch: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(horizontal = 26.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            Modifier.size(86.dp).background(BondhuBlue, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Forum, null, tint = Color.White, modifier = Modifier.size(44.dp))
        }
        Spacer(Modifier.height(16.dp))
        Text("বন্ধু", fontSize = 34.sp, fontWeight = FontWeight.Bold, color = BondhuBlue)
        Text("Connect with friends", color = Color.Gray, fontSize = 14.sp)
        Spacer(Modifier.height(34.dp))
        Text(
            if (isRegister) "নতুন অ্যাকাউন্ট তৈরি করো" else "আবার স্বাগতম!",
            fontSize = 22.sp, fontWeight = FontWeight.Bold
        )
        Spacer(Modifier.height(20.dp))
        OutlinedTextField(
            value = username, onValueChange = onUsername,
            label = { Text("Username") }, leadingIcon = { Icon(Icons.Default.Person, null) },
            singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = password, onValueChange = onPassword,
            label = { Text("Password (কমপক্ষে ৬ অক্ষর)") },
            leadingIcon = { Icon(Icons.Default.Lock, null) },
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true, modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = onSubmit,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text(if (isRegister) "অ্যাকাউন্ট তৈরি" else "লগইন", fontSize = 16.sp)
        }
        TextButton(onClick = onSwitch) {
            Text(if (isRegister) "আগে অ্যাকাউন্ট আছে? লগইন" else "নতুন? অ্যাকাউন্ট তৈরি করো")
        }
        Text("এটি প্রাথমিক UI ডেমো — এখনো অনলাইন অ্যাকাউন্ট তৈরি করে না।",
            color = Color.Gray, fontSize = 11.sp)
    }
}

@Composable
fun HomeScreen(username: String, onLogout: () -> Unit) {
    var selected by remember { mutableStateOf(0) }
    val tabs = listOf("চ্যাট", "কল", "স্ট্যাটাস", "প্রোফাইল")

    Scaffold(
        topBar = {
            TopAppBarBondhu(
                title = when (selected) {
                    0 -> "বন্ধু"
                    1 -> "কল"
                    2 -> "স্ট্যাটাস"
                    else -> "প্রোফাইল"
                }
            )
        },
        bottomBar = {
            NavigationBar {
                val icons = listOf(Icons.Default.Chat, Icons.Default.Call, Icons.Default.AutoAwesome, Icons.Default.Person)
                tabs.forEachIndexed { index, label ->
                    NavigationBarItem(
                        selected = selected == index,
                        onClick = { selected = index },
                        icon = { Icon(icons[index], contentDescription = label) },
                        label = { Text(label) }
                    )
                }
            }
        }
    ) { padding ->
        when (selected) {
            0 -> ChatList(Modifier.padding(padding))
            1 -> CallsPage(Modifier.padding(padding))
            2 -> StatusPage(Modifier.padding(padding))
            else -> ProfilePage(username, onLogout, Modifier.padding(padding))
        }
    }
}

@Composable
fun TopAppBarBondhu(title: String) {
    Surface(shadowElevation = 2.dp, color = Color.White) {
        Row(
            Modifier.fillMaxWidth().height(60.dp).padding(horizontal = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(title, fontSize = 23.sp, fontWeight = FontWeight.Bold, color = BondhuBlue)
            Spacer(Modifier.weight(1f))
            IconButton(onClick = {}) { Icon(Icons.Default.Search, "Search") }
            IconButton(onClick = {}) { Icon(Icons.Default.MoreVert, "More") }
        }
    }
}

@Composable
fun ChatList(modifier: Modifier = Modifier) {
    val demo = listOf(
        Triple("রাহিম", "কেমন আছো বন্ধু?", "10:42"),
        Triple("করিম", "একটা ছবি পাঠিয়েছে", "09:18"),
        Triple("সুমাইয়া", "ঠিক আছে, পরে কথা হবে", "গতকাল"),
        Triple("বন্ধুরা", "তুমি গ্রুপে যোগ দিয়েছ", "গতকাল")
    )
    Column(modifier.fillMaxSize()) {
        Text("সাম্প্রতিক কথোপকথন", Modifier.padding(18.dp), color = Color.Gray)
        LazyColumn {
            items(demo) { item ->
                Row(
                    Modifier.fillMaxWidth().clickable { }.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.size(52.dp).background(PaleBlue, CircleShape), contentAlignment = Alignment.Center) {
                        Text(item.first.take(1), color = BondhuBlue, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(13.dp))
                    Column(Modifier.weight(1f)) {
                        Text(item.first, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                        Text(item.second, color = Color.Gray, fontSize = 13.sp)
                    }
                    Text(item.third, color = Color.Gray, fontSize = 11.sp)
                }
                HorizontalDivider(color = Color(0xFFEFF1F5))
            }
        }
    }
}

@Composable
fun CallsPage(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(22.dp)) {
        Text("কল", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        Text("এখানে অডিও ও ভিডিও কলের ইতিহাস দেখা যাবে।", color = Color.Gray)
        Spacer(Modifier.height(24.dp))
        FeatureCard(Icons.Default.Call, "অডিও কল", "শিগগিরই যুক্ত হবে")
        FeatureCard(Icons.Default.Videocam, "ভিডিও কল", "শিগগিরই যুক্ত হবে")
    }
}

@Composable
fun StatusPage(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(22.dp)) {
        Text("স্ট্যাটাস", fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        FeatureCard(Icons.Default.AddCircle, "আমার স্ট্যাটাস", "ছবি বা লেখা শেয়ার করো")
        Text("বন্ধুদের নতুন স্ট্যাটাস এখানে দেখা যাবে।", color = Color.Gray, modifier = Modifier.padding(top = 18.dp))
    }
}

@Composable
fun ProfilePage(username: String, onLogout: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Spacer(Modifier.height(28.dp))
        Box(Modifier.size(90.dp).background(PaleBlue, CircleShape), contentAlignment = Alignment.Center) {
            Icon(Icons.Default.Person, null, tint = BondhuBlue, modifier = Modifier.size(48.dp))
        }
        Spacer(Modifier.height(14.dp))
        Text(username, fontSize = 21.sp, fontWeight = FontWeight.Bold)
        Text("বন্ধু ব্যবহারকারী", color = Color.Gray)
        Spacer(Modifier.height(28.dp))
        OutlinedButton(onClick = onLogout) { Icon(Icons.Default.Logout, null); Spacer(Modifier.width(8.dp)); Text("লগআউট") }
    }
}

@Composable
fun FeatureCard(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String) {
    Card(
        Modifier.fillMaxWidth().padding(vertical = 6.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = BondhuBlue, modifier = Modifier.size(30.dp))
            Spacer(Modifier.width(14.dp))
            Column {
                Text(title, fontWeight = FontWeight.SemiBold)
                Text(subtitle, color = Color.Gray, fontSize = 13.sp)
            }
        }
    }
}
