package com.linkly.idlescreen.phone.modules.Offers.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.linkly.idlescreen.phone.app.CenteredQRCode
import com.linkly.idlescreen.phone.app.QRCode

/** Simple offer model for the Offers screen. */
data class OfferUi(
    val title: String,
    val description: String,
    val url: String,
    val qrImage: String
)

@Composable
fun OffersAppUi(offers: List<OfferUi>, onExit: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF394B6A))
            .padding(16.dp)
    ) {
        Column(Modifier.fillMaxSize()) {
            // Header
            Text(
                text = "Offers",
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White
            )
            Spacer(Modifier.height(8.dp))

            if (offers.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No offers available",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    items(offers) { offer ->
                        OfferCard(offer)
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                Button(onClick = onExit) { Text("Close") }
            }
        }
    }
}

@Composable
private fun OfferCard(offer: OfferUi) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF4A5D7D))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = offer.title,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White
            )
            if (offer.description.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = offer.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White
                )
            }
            Spacer(Modifier.height(8.dp))

            // Use shared QRCode composable from RenderHelpers.
            CenteredQRCode(
                url = offer.url,
                size = 160.dp,
                contentDescription = "QR code for ${offer.title}",
            )
        }
    }
}
