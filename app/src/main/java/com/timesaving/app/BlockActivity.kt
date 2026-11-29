package com.timesaving.app

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class BlockActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val strict = intent.getBooleanExtra("strict", false)
        setContent {
            MaterialTheme {
                Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.surface) {
                    Column(Modifier.fillMaxSize().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Text("TIME IS UP", fontSize = 30.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(16.dp))
                        Text("Save your time. Focus on your goals.", fontSize = 20.sp)
                        Spacer(Modifier.height(12.dp))
                        Text("You've reached the daily limit for this app.")
                        Spacer(Modifier.height(28.dp))
                        Button(onClick = { finish() }) { Text(if (strict) "Back to focus" else "I understand") }
                    }
                }
            }
        }
    }
}
