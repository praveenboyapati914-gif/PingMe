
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
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException

private val RegisterBlue = Color(0xFF2448BE)
private val RegisterPurple = Color(0xFF7937D5)
private val RegisterBackground = Color(0xFFF5F7FF)

@Composable
fun RegisterScreen(
    onRegisterSuccess: () -> Unit = {},
    onLoginClick: () -> Unit = {}
) {

    // Registration form state
    var email by rememberSaveable {
        mutableStateOf("")
    }

    var password by remember {
        mutableStateOf("")
    }

    var confirmPassword by remember {
        mutableStateOf("")
    }

    var showPassword by remember {
        mutableStateOf(false)
    }

    var showConfirmPassword by remember {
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
            .background(RegisterBackground)
            .verticalScroll(rememberScrollState())
    ) {

        // Gradient Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp)
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            RegisterBlue,
                            RegisterPurple,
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

                Spacer(
                    modifier = Modifier.height(10.dp)
                )

                Text(
                    text = "Never Miss a Moment",
                    fontSize = 16.sp,
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
        }

        // Registration Form
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Text(
                text = "Create Account",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = RegisterBlue
            )

            Text(
                text = "Join PingMe and organise your reminders.",
                fontSize = 15.sp,
                color = Color.Gray
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Email Address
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

            // Password Field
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
                    Text("Minimum 6 characters")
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
                            color = RegisterBlue
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password
                ),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            // Confirm Password Field
            OutlinedTextField(
                value = confirmPassword,
                onValueChange = {
                    confirmPassword = it
                    errorMessage = ""
                },
                label = {
                    Text("Confirm Password")
                },
                placeholder = {
                    Text("Re-enter your password")
                },
                singleLine = true,
                enabled = !isLoading,
                visualTransformation = if (showConfirmPassword) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                trailingIcon = {
                    TextButton(
                        onClick = {
                            showConfirmPassword = !showConfirmPassword
                        }
                    ) {
                        Text(
                            text = if (showConfirmPassword) {
                                "Hide"
                            } else {
                                "Show"
                            },
                            color = RegisterBlue
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password
                ),
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            // Validation and Firebase errors
            if (errorMessage.isNotEmpty()) {
                Text(
                    text = errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 13.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Firebase Register Button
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
                                "Please enter a valid email address."
                        }

                        password.isEmpty() -> {
                            errorMessage =
                                "Please enter a password."
                        }

                        password.length < 6 -> {
                            errorMessage =
                                "Password must contain at least 6 characters."
                        }

                        confirmPassword.isEmpty() -> {
                            errorMessage =
                                "Please confirm your password."
                        }

                        password != confirmPassword -> {
                            errorMessage =
                                "Passwords do not match."
                        }

                        else -> {

                            isLoading = true
                            errorMessage = ""

                            // Firebase Authentication
                            val auth = FirebaseAuth.getInstance()

                            auth.createUserWithEmailAndPassword(
                                trimmedEmail,
                                password
                            ).addOnCompleteListener { task ->

                                isLoading = false

                                if (
                                    task.isSuccessful &&
                                    auth.currentUser != null
                                ) {

                                    // Clear passwords
                                    password = ""
                                    confirmPassword = ""

                                    // Open Home Screen
                                    onRegisterSuccess()

                                } else {

                                    errorMessage = when (task.exception) {

                                        is FirebaseAuthUserCollisionException ->
                                            "This email is already registered. Please log in."

                                        is FirebaseAuthWeakPasswordException ->
                                            "Password is too weak. Please choose a stronger password."

                                        is FirebaseNetworkException ->
                                            "Network error. Check your internet connection."

                                        else ->
                                            "Registration failed. Please try again."
                                    }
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
                    containerColor = RegisterBlue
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
                        text = "Create Account",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Login Navigation
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "Already have an account?",
                    color = Color.Gray
                )

                TextButton(
                    onClick = onLoginClick,
                    enabled = !isLoading
                ) {

                    Text(
                        text = "Login",
                        color = RegisterPurple,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

// Jetpack Compose Preview
@Preview(
    name = "PingMe Register Screen",
    showBackground = true,
    showSystemUi = true
)
@Composable
fun RegisterScreenPreview() {

    PingMeTheme {
        RegisterScreen()
    }
}
