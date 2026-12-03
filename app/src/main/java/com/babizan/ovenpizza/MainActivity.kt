package com.babizan.ovenpizza

import android.content.Context
import android.net.*
import android.net.wifi.WifiNetworkSpecifier
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.*
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

val Orange = Color(0xFFD32F2F)
val Dark = Color(0xFF111111)

data class St(var temp: Double=25.0, var set: Int=180, var remain: Int=0,
var run: Int=0, var lamp: Int=0, var door: Int=0, var done: Int=0, var fault: Int=0)

fun httpGet(base: String, path: String): String? {
    return try {
        val c = URL(base + path).openConnection() as HttpURLConnection
        c.connectTimeout = 4000; c.readTimeout = 4000
        c.inputStream.bufferedReader().readText()
    } catch(e: Exception) { null }
}

fun connectBabizanWifi(ctx: Context) {
    try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val spec = WifiNetworkSpecifier.Builder()
                .setSsid("BABIZAN")
                .setWpa2Passphrase("12345678")
                .build()
            val req = NetworkRequest.Builder()
                .addTransportType(NetworkCapabilities.TRANSPORT_WIFI)
                .setNetworkSpecifier(spec)
                .build()
            val cm = ctx.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            cm.requestNetwork(req, object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(n: Network) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) cm.bindProcessToNetwork(n)
                }
            })
            Toast.makeText(ctx, "در حال اتصال به BABIZAN...", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(ctx, "به وای‌فای BABIZAN با رمز 12345678 وصل شو", Toast.LENGTH_LONG).show()
        }
    } catch(e: Exception) {
        Toast.makeText(ctx, "خطا: ${e.message}", Toast.LENGTH_SHORT).show()
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { BabizanApp(this) }
    }
}

@Composable
fun BabizanApp(ctx: Context) {
    var page by remember { mutableIntStateOf(1) }
    var base by remember { mutableStateOf("http://192.168.4.1") }
    var setT by remember { mutableIntStateOf(180) }
    var setM by remember { mutableIntStateOf(20) }
    var realT by remember { mutableDoubleStateOf(25.0) }
    var remain by remember { mutableIntStateOf(0) }
    var door by remember { mutableStateOf(false) }
    var lamp by remember { mutableStateOf(false) }
    var alarm by remember { mutableStateOf(false) }
    var done by remember { mutableStateOf(false) }
    var conn by remember { mutableStateOf("قطع است") }
    var scope = rememberCoroutineScope()
    var doorSince by remember { mutableLongStateOf(0L) }

    fun poll() {
        scope.launch(Dispatchers.IO) {
            val t = httpGet(base, "/api/status")
            withContext(Dispatchers.Main) {
                if (t == null) { conn = "قطع است - به BABIZAN وصل شو" }
                else {
                    try {
                        val j = JSONObject(t)
                        realT = j.optDouble("temp", 25.0)
                        setT = j.optInt("set", setT)
                        remain = j.optInt("remain", 0)
                        door = j.optInt("door", 0) == 1
                        lamp = j.optInt("lamp", 0) == 1
                        done = j.optInt("done", 0) == 1
                        val fault = j.optInt("fault", 0) == 1
                        if (door) { if (doorSince == 0L) doorSince = System.currentTimeMillis() }
                        else doorSince = 0L
                        val long = door && doorSince != 0L && System.currentTimeMillis() - doorSince > 10000
                        alarm = long || fault
                        conn = "متصل به $base"
                        if (done && page == 3) page = 2
                    } catch(e: Exception) {}
                }
            }
        }
    }
    fun cmd(p: String) {
        scope.launch(Dispatchers.IO) { httpGet(base, p); withContext(Dispatchers.Main) { poll() } }
    }
    fun sendSet() { cmd("/set?temp=$setT&time=$setM") }

    LaunchedEffect(Unit) { while(true) { poll(); delay(2000) } }

    MaterialTheme {
    Column(Modifier.fillMaxSize().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(if (conn.startsWith("متصل")) "● $conn" else "○ $conn", fontSize = 12.sp, color = if (conn.startsWith("متصل")) Color(0xFF2E7D32) else Color.Gray)
        if (done) Card(colors = CardDefaults.cardColors(Color.Red)) { Text("پخت پایان یافت - غذا را بیرون بیاورید", color = Color.White, modifier = Modifier.padding(8.dp)) }

        if (page == 1) {
            Text("CONNECT", fontWeight = FontWeight.Bold, fontSize = 22.sp, letterSpacing = 2.sp)
            Spacer(Modifier.height(6.dp))
            Image(painterResource(R.drawable.oven_off), "oven", Modifier.fillMaxWidth())
            Image(painterResource(R.drawable.logo), "logo", Modifier.width(200.dp).padding(8.dp))
            Spacer(Modifier.height(16.dp))
            Button(onClick = { cmd("/start"); page = 2 }, shape = CircleShape, modifier = Modifier.size(112.dp)) { Text("⏻", fontSize = 40.sp) }
            Text("با زدن پاور جرقه‌زنی شروع می‌شود و به صفحه ۲ می‌روی", fontSize = 11.sp, color = Color.Gray)
            OutlinedTextField(base, { base = it }, label = { Text("IP") }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp), singleLine = true)
            Spacer(Modifier.height(8.dp))
            Button(onClick = { connectBabizanWifi(ctx) }) { Text("اتصال به وای‌فای BABIZAN") }
        }
        if (page == 2) {
            Text("BABIZAN", fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
            Image(painterResource(R.drawable.oven_on), "on", Modifier.fillMaxWidth())
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Card(Modifier.weight(1f)) {
                    Column(Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("TEMPERATURE", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text("$setT °C", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Button(onClick = { setT = maxOf(0, setT-5); sendSet() }, shape = CircleShape) { Text("−") }
                            Button(onClick = { setT = minOf(300, setT+5); sendSet() }, shape = CircleShape) { Text("+") }
                        }
                    }
                }
                Card(Modifier.weight(1f)) {
                    Column(Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("TIME", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text("$setM min", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.White, modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Button(onClick = { setM = maxOf(0, setM-1); sendSet() }, shape = CircleShape) { Text("−") }
                            Button(onClick = { setM = minOf(90, setM+1); sendSet() }, shape = CircleShape) { Text("+") }
                        }
                    }
                }
            }
            Text(if (door) "DOOR OPEN" else "DOOR CLOSE", fontWeight = FontWeight.Bold, fontSize = 19.sp)
            Text(if (lamp) "LAMP ON" else "LAMP OFF", fontWeight = FontWeight.Bold, fontSize = 19.sp)
            Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                RBtn("MUTE") { cmd("/mute?state=off") }
                RBtn("LAMP") { cmd(if (lamp) "/lamp?state=off" else "/lamp?state=on") }
                RBtn("START", red = true) { page = 3 }
                RBtn("BACK") { page = 1 }
            }
            Spacer(Modifier.height(8.dp))
            Button(onClick = { connectBabizanWifi(ctx) }) { Text("اتصال به وای‌فای BABIZAN") }
        }
        if (page == 3) {
            Text("BABIZAN", fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
            Text((if (lamp) "LAMP ON  " else "LAMP OFF  ") + (if (door) "DOOR OPEN" else "DOOR CLOSE"), fontWeight = FontWeight.Bold)
            Text(if (alarm) "ALARM !!!" else "ALARM", color = if (alarm) Color.Red else Color.Gray, fontWeight = FontWeight.Bold, fontSize = 19.sp)
            Card(Modifier.fillMaxWidth().padding(top = 8.dp)) {
                Column(Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("TIME - ${remain/60} MIN : ${String.format("%02d", remain%60)} SEC", fontWeight = FontWeight.Bold)
                    Text("SET $setT°C   REAL ${realT.toInt()}°C", fontWeight = FontWeight.Bold)
                }
            }
            Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                RBtn("STOP") { cmd("/stop"); page = 1 }
                RBtn("POWER") { cmd("/stop"); page = 1 }
                RBtn("BACK") { page = 2 }
            }
        }
    }
    }
}

@Composable
fun RBtn(t: String, red: Boolean = false, onClick: () -> Unit) {
    Button(onClick = onClick, shape = CircleShape,
        colors = if (red) ButtonDefaults.buttonColors(Color.Red) else ButtonDefaults.buttonColors()) {
        Text(t, fontSize = 12.sp)
    }
}
