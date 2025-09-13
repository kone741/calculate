// MainActivity.kt
package com.example.calculate

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import java.util.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CalculateTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    TipCalculatorScreen()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TipCalculatorScreen() {
    var billAmount by remember { mutableStateOf("") }
    var tipPercentage by remember { mutableStateOf("15") }
    var numberOfPeople by remember { mutableStateOf("1") }

    // Calculs
    val bill = billAmount.toDoubleOrNull() ?: 0.0
    val tipPercent = tipPercentage.toDoubleOrNull() ?: 0.0
    val people = numberOfPeople.toIntOrNull() ?: 1

    val tipAmount = bill * (tipPercent / 100)
    val totalAmount = bill + tipAmount
    val amountPerPerson = if (people > 0) totalAmount / people else 0.0

    val currencyFormatter = NumberFormat.getCurrencyInstance(Locale.getDefault())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Titre de l'application
        Text(
            text = "Calculate",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = "Calculateur de Pourboire",
            fontSize = 18.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Montant de la facture
        OutlinedTextField(
            value = billAmount,
            onValueChange = { billAmount = it },
            label = { Text("Montant de la facture") },
            leadingIcon = { Text("€", fontWeight = FontWeight.Bold) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )

        // Pourcentage de pourboire
        OutlinedTextField(
            value = tipPercentage,
            onValueChange = { tipPercentage = it },
            label = { Text("Pourcentage de pourboire") },
            trailingIcon = { Text("%", fontWeight = FontWeight.Bold) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        // Boutons de pourcentage prédéfinis
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("10", "15", "18", "20").forEach { percentage ->
                OutlinedButton(
                    onClick = { tipPercentage = percentage },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (tipPercentage == percentage)
                            MaterialTheme.colorScheme.primaryContainer
                        else
                            Color.Transparent
                    )
                ) {
                    Text("$percentage%")
                }
            }
        }

        // Nombre de personnes
        OutlinedTextField(
            value = numberOfPeople,
            onValueChange = { numberOfPeople = it },
            label = { Text("Nombre de personnes") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Résultats
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Résultats",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )

                ResultRow(
                    label = "Montant de la facture:",
                    value = currencyFormatter.format(bill)
                )

                ResultRow(
                    label = "Pourboire ($tipPercent%):",
                    value = currencyFormatter.format(tipAmount)
                )

                Divider(color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.3f))

                ResultRow(
                    label = "Total:",
                    value = currencyFormatter.format(totalAmount),
                    isTotal = true
                )

                if (people > 1) {
                    ResultRow(
                        label = "Par personne:",
                        value = currencyFormatter.format(amountPerPerson),
                        isHighlighted = true
                    )
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Bouton pour réinitialiser
        Button(
            onClick = {
                billAmount = ""
                tipPercentage = "15"
                numberOfPeople = "1"
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary
            )
        ) {
            Text(
                text = "Réinitialiser",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun ResultRow(
    label: String,
    value: String,
    isTotal: Boolean = false,
    isHighlighted: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            fontSize = if (isTotal || isHighlighted) 18.sp else 16.sp,
            fontWeight = if (isTotal || isHighlighted) FontWeight.Bold else FontWeight.Normal,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
        Text(
            text = value,
            fontSize = if (isTotal || isHighlighted) 18.sp else 16.sp,
            fontWeight = if (isTotal || isHighlighted) FontWeight.Bold else FontWeight.Normal,
            color = if (isHighlighted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@Composable
fun CalculateTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Color(0xFF1976D2),
            primaryContainer = Color(0xFFE3F2FD),
            secondary = Color(0xFF03DAC6),
            background = Color(0xFFFAFAFA),
            surface = Color.White
        ),
        content = content
    )
}

@Preview(showBackground = true)
@Composable
fun TipCalculatorPreview() {
    CalculateTheme {
        TipCalculatorScreen()
    }
}