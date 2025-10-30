package com.individual_project2.quizgame

import android.util.Patterns
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.individual_project2.quizgame.saveCredentials
import com.individual_project2.quizgame.verifyCredentials

@Composable
fun RegistrationScreen(navController: NavController){
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var dob by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        OutlinedTextField(
            value = firstName,
            onValueChange = {firstName = it},
            label = {Text("First Name:")}
        )

        OutlinedTextField(
            value = lastName,
            onValueChange = {lastName = it},
            label = {Text("Last Name:")}
        )

        OutlinedTextField(
            value = dob,
            onValueChange = {dob = it},
            label = {Text("Date of Birth (ex: 01/01/2002:")},
            singleLine = true
        )

        OutlinedTextField(
            value = email,
            onValueChange = {email = it},
            label = {Text("Email:")},
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )

        OutlinedTextField(
            value = password,
            onValueChange = {password = it},
            label = {Text("Password:")},
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
        )

        Spacer(modifier = Modifier.height(16.dp))

        if(message.isNotEmpty()){
            val errorColor = Color(0xFFD32F2F)

            Text(text = message,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = errorColor
                )
            )
        }

        Button(onClick = {
            when{
                firstName.length !in 3..30 -> message = "first name must be 3-30 characters"
                lastName.isBlank() -> message = "last name cannot be blank"
                dob.isBlank() -> message = "date of birth is required"
                !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> message =
                    "must input a valid email address"
                password.isBlank() -> message = "password cannot be blank"

                else->{
                    message = ""

                    CoroutineScope(Dispatchers.IO).launch{
                        saveCredentials(context, email, password)
                    }
                    navController.popBackStack()
                }
            }
        }) { Text("Register")}
    }

}