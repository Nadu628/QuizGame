package com.individual_project2.quizgame

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.datastore.preferences.core.Preferences
import kotlinx.coroutines.flow.first


//val Context.dataStore by preferencesDataStore(name = "user_credentials")

val EMAIL_KEY = stringPreferencesKey("user_email")
val PASSWORD_KEY = stringPreferencesKey("user_password")

suspend fun saveCredentials(context: Context, email: String, password: String){
    context.dataStore.edit { prefs->
        prefs[EMAIL_KEY] = email
        prefs[PASSWORD_KEY] = password
    }
}

suspend fun verifyCredentials(context: Context, email: String, password: String): Boolean{
    val prefs = context.dataStore.data.first()
    val savedEmail = prefs[EMAIL_KEY]
    val savedPassword = prefs[PASSWORD_KEY]
    return email == savedEmail && password == savedPassword
}