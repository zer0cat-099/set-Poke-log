package com.example.setpokelog.ui.main

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun LogListScreen() {
    Text(
        text = "나의 셋로그",
        modifier = Modifier.padding(20.dp),
        style = MaterialTheme.typography.titleLarge
    )
}
