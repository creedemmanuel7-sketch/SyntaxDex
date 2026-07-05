package studio.credson.syntaxdex.ui.screens.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.google.firebase.auth.FirebaseAuth
import studio.credson.syntaxdex.ui.navigation.Routes

@Composable
fun SettingsScreen(
    navController: NavController
) {
    val currentUser = FirebaseAuth.getInstance().currentUser

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0D0D1A))
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // HEADER
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { navController.navigateUp() }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Retour",
                    tint = Color(0xFFE8E8F0)
                )
            }
            Text(
                text = "Paramètres",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFE8E8F0)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // ── SECTION COMPTE ──
        SectionLabel("Compte")

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A2E).copy(alpha = 0.8f)),
            border = BorderStroke(1.dp, Color(0xFF7B2FBE).copy(alpha = 0.4f)),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = Color(0xFF7B2FBE),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Email", fontSize = 12.sp, color = Color.Gray)
                        Text(
                            text = currentUser?.email ?: "Non connecté",
                            fontSize = 15.sp,
                            color = Color(0xFFE8E8F0)
                        )
                    }
                }

                HorizontalDivider(color = Color.Gray.copy(alpha = 0.2f))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            FirebaseAuth.getInstance().signOut()
                            navController.navigate(Routes.LOGIN) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                        .padding(vertical = 14.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                        contentDescription = null,
                        tint = Color.Red,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = "Se déconnecter",
                        fontSize = 15.sp,
                        color = Color.Red
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // ── SECTION À PROPOS ──
        SectionLabel("À propos")

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A2E).copy(alpha = 0.8f)),
            border = BorderStroke(1.dp, Color(0xFF7B2FBE).copy(alpha = 0.4f)),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                SettingsRow(Icons.Default.Info, "Version", "1.0.0")
                HorizontalDivider(color = Color.Gray.copy(alpha = 0.2f))
                SettingsRow(Icons.Default.Build, "Développeur", "Credson Studio")
                HorizontalDivider(color = Color.Gray.copy(alpha = 0.2f))
                SettingsRow(Icons.Default.Star, "Créatures", "120 dans 4 mondes")
                HorizontalDivider(color = Color.Gray.copy(alpha = 0.2f))
                SettingsRow(Icons.Default.Email, "Contact", "creedemmanuel7@gmail.com")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // ── SECTION DONNÉES ──
        SectionLabel("Données")

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A2E).copy(alpha = 0.8f)),
            border = BorderStroke(1.dp, Color(0xFF7B2FBE).copy(alpha = 0.4f)),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.List, contentDescription = null,
                        tint = Color.Gray, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Données locales (Room)", fontSize = 14.sp, color = Color(0xFFE8E8F0))
                    Spacer(modifier = Modifier.weight(1f))
                    Icon(Icons.Default.CheckCircle, contentDescription = null,
                        tint = Color(0xFF00BFFF), modifier = Modifier.size(18.dp))
                }
                HorizontalDivider(color = Color.Gray.copy(alpha = 0.2f))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 14.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null,
                        tint = Color.Gray, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Synchronisation Firebase", fontSize = 14.sp, color = Color(0xFFE8E8F0))
                    Spacer(modifier = Modifier.weight(1f))
                    Icon(Icons.Default.CheckCircle, contentDescription = null,
                        tint = Color(0xFF00BFFF), modifier = Modifier.size(18.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text.uppercase(),
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF00BFFF),
        modifier = Modifier.padding(start = 4.dp, bottom = 8.dp)
    )
}

@Composable
private fun SettingsRow(icon: ImageVector, label: String, value: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp)
    ) {
        Icon(icon, contentDescription = null,
            tint = Color(0xFF7B2FBE), modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Text(label, color = Color(0xFF9E9E9E), fontSize = 14.sp)
        Spacer(modifier = Modifier.weight(1f))
        Text(value, color = Color(0xFFE8E8F0), fontSize = 14.sp,
            fontWeight = FontWeight.Medium)
    }
}
