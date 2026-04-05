package com.uolimzhanov.takeyourpill.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

@Composable
fun AddMedicineStep2Screen(
    medicineId: Long? = null,
    onSave: () -> Unit = {},
    onBack: () -> Unit = {},
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Text(text = "Добавить препарат — Шаг 2 (stub, id=$medicineId)")
    }
}
