package studio.credson.syntaxdex.ui.screens.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import studio.credson.syntaxdex.ui.navigation.Routes
import kotlinx.coroutines.launch

@Composable
fun RegisterScreen(
    navController: NavController,
    viewModel: AuthViewModel = hiltViewModel()
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }

    val authState by viewModel.authState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        viewModel.resetState()
    }

    LaunchedEffect(authState) {
        when (authState) {
            is AuthState.Success -> {
                navController.navigate(Routes.HOME) {
                    popUpTo(Routes.REGISTER) { inclusive = true }
                    popUpTo(Routes.LOGIN) { inclusive = true }
                }
            }
            is AuthState.Error -> {
                scope.launch {
                    snackbarHostState.showSnackbar((authState as AuthState.Error).message)
                }
            }
            else -> {}
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = Color(0xFF0D0D1A)
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(Color(0xFF0D0D1A))
                .padding(horizontal = 32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Créer un compte",
                fontSize = 48.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF7B2FBE)
            )
            Text(
                text = "Rejoins SyntaxDex",
                fontSize = 14.sp,
                color = Color(0xFF00BFFF)
            )
            
            Spacer(modifier = Modifier.height(32.dp))

            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1A1A2E)),
                border = BorderStroke(1.dp, Color(0xFF7B2FBE).copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email", color = Color(0xFFE8E8F0)) },
                        colors = OutlinedTextFieldDefaults.colors(
                            cursorColor = Color(0xFF00BFFF),
                            focusedBorderColor = Color(0xFF7B2FBE),
                            focusedTextColor = Color(0xFFE8E8F0),
                            unfocusedTextColor = Color(0xFFE8E8F0)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Mot de passe", color = Color(0xFFE8E8F0)) },
                        visualTransformation = PasswordVisualTransformation(),
                        colors = OutlinedTextFieldDefaults.colors(
                            cursorColor = Color(0xFF00BFFF),
                            focusedBorderColor = Color(0xFF7B2FBE),
                            focusedTextColor = Color(0xFFE8E8F0),
                            unfocusedTextColor = Color(0xFFE8E8F0)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it },
                        label = { Text("Confirmer mot de passe", color = Color(0xFFE8E8F0)) },
                        visualTransformation = PasswordVisualTransformation(),
                        colors = OutlinedTextFieldDefaults.colors(
                            cursorColor = Color(0xFF00BFFF),
                            focusedBorderColor = Color(0xFF7B2FBE),
                            focusedTextColor = Color(0xFFE8E8F0),
                            unfocusedTextColor = Color(0xFFE8E8F0)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(24.dp))

                    if (authState is AuthState.Loading) {
                        CircularProgressIndicator(color = Color(0xFF00BFFF))
                    } else {
                        Button(
                            onClick = {
                                if (password != confirmPassword) {
                                    scope.launch { snackbarHostState.showSnackbar("Les mots de passe ne correspondent pas") }
                                } else {
                                    viewModel.register(email, password)
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7B2FBE))
                        ) {
                            Text("S'inscrire", color = Color.White)
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    TextButton(onClick = { navController.navigateUp() }) {
                        Text("Déjà un compte ? Se connecter", color = Color(0xFFE8E8F0))
                    }
                }
            }
        }
    }
}
