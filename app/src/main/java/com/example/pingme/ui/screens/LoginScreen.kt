
package com.example.pingme.ui.screens

import android.util.Patterns
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.pingme.ui.theme.PingMeTheme
import com.google.firebase.auth.FirebaseAuth

private val LoginBlue = Color(0xFF2448BE)
private val LoginPurple = Color(0xFF7937D5)

@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit = {},
    onRegisterClick: () -> Unit = {}
) {

    var email by rememberSaveable {
        mutableStateOf("")
    }

    var password by remember {
        mutableStateOf("")
    }

    var showPassword by remember {
        mutableStateOf(false)
    }

    var isLoading by remember {
        mutableStateOf(false)
    }

    var errorMessage by remember {
        mutableStateOf("")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F7FF))
            .verticalScroll(rememberScrollState())
    ) {

        // Blue and purple gradient header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            LoginBlue,
                            LoginPurple,
                            Color(0xFF00B4D8)
                        )
                    )
                ),
            contentAlignment = Alignment.Center
        ) {

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text(
                    text = "PingMe",
                    fontSize = 46.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = "Never Miss a Moment",
                    fontSize = 16.sp,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
        }

        // Login form
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Text(
                text = "Welcome Back!",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = LoginBlue
            )

            Text(
                text = "Login to manage your reminders.",
                fontSize = 15.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Email field
            OutlinedTextField(
                value = email,
                onValueChange = {
                    email = it
                    errorMessage = ""
                },
                label = {
                    Text("Email Address")
                },
                placeholder = {
                    Text("Enter your email")
                },
                singleLine = true,
                enabled = !isLoading,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email
                ),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            // Password field
            OutlinedTextField(
                value = password,
                onValueChange = {
                    password = it
                    errorMessage = ""
                },
                label = {
                    Text("Password")
                },
                placeholder = {
                    Text("Enter your password")
                },
                singleLine = true,
                enabled = !isLoading,
                visualTransformation = if (showPassword) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                trailingIcon = {
                    TextButton(
                        onClick = {
                            showPassword = !showPassword
                        }
                    ) {
                        Text(
                            text = if (showPassword) {
                                "Hide"
                            } else {
                                "Show"
                            },
                            color = LoginBlue
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password
                ),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            // Error message
            if (errorMessage.isNotEmpty()) {
                Text(
                    text = errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 13.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Firebase Login Button
            Button(
                onClick = {

                    val trimmedEmail = email.trim()

                    when {

                        trimmedEmail.isEmpty() -> {
                            errorMessage =
                                "Please enter your email."
                        }

                        !Patterns.EMAIL_ADDRESS
                            .matcher(trimmedEmail)
                            .matches() -> {
                            errorMessage =
                                "Please enter a valid email."
                        }

                        password.isEmpty() -> {
                            errorMessage =
                                "Please enter your password."
                        }

                        else -> {

                            isLoading = true
                            errorMessage = ""

                            FirebaseAuth.getInstance()
                                .signInWithEmailAndPassword(
                                    trimmedEmail,
                                    password
                                )
                                .addOnCompleteListener { task ->

                                    isLoading = false

                                    if (
                                        task.isSuccessful &&
                                        FirebaseAuth.getInstance()
                                            .currentUser != null
                                    ) {

                                        // Clear password after login
                                        password = ""

                                        // Navigate to Home Screen
                                        onLoginSuccess()

                                    } else {

                                        errorMessage =
                                            "Login failed. Please check your credentials and try again."
                                    }
                                }
                        }
                    }
                },
                enabled = !isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = LoginBlue
                ),
                shape = RoundedCornerShape(14.dp)
            ) {

                if (isLoading) {

                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )

                } else {

                    Text(
                        text = "Login",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Register navigation
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "Don't have an account?",
                    color = Color.Gray
                )

                TextButton(
                    onClick = onRegisterClick,
                    enabled = !isLoading
                ) {

                    Text(
                        text = "Register",
                        color = LoginPurple,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// Jetpack Compose Preview
@Preview(
    name = "PingMe Login Screen",
    showBackground = true,
    showSystemUi = true
)
@Composable
fun LoginScreenPreview() {

    PingMeTheme {
        LoginScreen()
    }
}
