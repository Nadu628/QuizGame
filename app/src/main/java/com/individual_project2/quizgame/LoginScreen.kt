package com.individual_project2.quizgame

import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.compose.material3.Text
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.individual_project2.quizgame.saveCredentials
import com.individual_project2.quizgame.verifyCredentials

@Composable
fun LoginScreen(navController: NavController){
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    val context = LocalContext.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ){
        Column(modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally){
            OutlinedTextField(value=email, onValueChange = {email=it},label={Text("Email:")} )
            OutlinedTextField(value=password, onValueChange = {password=it},label={Text("Password:")},
                visualTransformation = PasswordVisualTransformation())

            if(message.isNotEmpty()){
                val isError: Boolean = message == "invalid credentials"
                val errorColor = Color(0xFFD32F2F)
                val successColor = Color(0xFF388E3C)

                Text(text = message,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = if (isError) errorColor else successColor
                    )
                )
            }

            Row(modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp),
                horizontalArrangement = Arrangement.Center

            ){
                Button(onClick = {
                    CoroutineScope(Dispatchers.IO).launch{
                        val isValid = verifyCredentials(context, email, password)
                        withContext(Dispatchers.Main){
                            if(isValid){
                                message = "login successful"
                                navController.navigate("quiz_rules")
                            }else{
                                message = "invalid credentials"
                            }
                        }
                    }
                }
                ) {
                    Text("Login")
                }

                Spacer(modifier = Modifier.width(16.dp))

                Button(onClick = {
                    navController.navigate("registration_screen")
                }){
                    Text("Register")
                }
            }

        }
    }

}