package com.example.tallerwhatsapp

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

data class Country(val name: String, val code: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WhatsAppScreen()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WhatsAppScreen() {

    val countries = listOf(
        Country("Panamá", "507"),
        Country("México", "52"),
        Country("Colombia", "57"),
        Country("Estados Unidos", "1"),
        Country("España", "34"),
        Country("Argentina", "54"),
        Country("Chile", "56"),
        Country("Perú", "51"),
        Country("Costa Rica", "506"),
        Country("Brasil", "55"),
        Country("Ecuador", "593"),
        Country("Guatemala", "502"),
        Country("Honduras", "504"),
        Country("El Salvador", "503"),
        Country("República Dominicana", "1")
    )

    var expanded by remember { mutableStateOf(false) }
    var selectedCountry by remember { mutableStateOf(countries[0]) }

    var phoneNumber by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }

    val maxChars = 100
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {

        Text("Selecciona país")

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded }
        ) {
            OutlinedTextField(
                value = "${selectedCountry.name} (+${selectedCountry.code})",
                onValueChange = {},
                readOnly = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor()
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                countries.forEach { country ->
                    DropdownMenuItem(
                        text = { Text("${country.name} (+${country.code})") },
                        onClick = {
                            selectedCountry = country
                            expanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("Número")

        OutlinedTextField(
            value = phoneNumber,
            onValueChange = { phoneNumber = it.filter { c -> c.isDigit() } },
            leadingIcon = { Text("+${selectedCountry.code}") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text("Mensaje")

        OutlinedTextField(
            value = message,
            onValueChange = {
                if (it.length <= maxChars) message = it
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
        )

        Text("${message.length} / $maxChars")

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {

                if (phoneNumber.isEmpty() || message.isEmpty()) {
                    Toast.makeText(context, "Completa todos los campos", Toast.LENGTH_SHORT).show()
                    return@Button
                }

                val fullNumber = "${selectedCountry.code}$phoneNumber"
                val url = "https://wa.me/$fullNumber?text=${Uri.encode(message)}"

                val intent = Intent(Intent.ACTION_VIEW).apply {
                    data = Uri.parse(url)
                    setPackage("com.whatsapp")
                }

                try {
                    context.startActivity(intent)
                } catch (e: Exception) {
                    Toast.makeText(context, "WhatsApp no está instalado", Toast.LENGTH_SHORT).show()
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Enviar por WhatsApp")
        }
    }
}
