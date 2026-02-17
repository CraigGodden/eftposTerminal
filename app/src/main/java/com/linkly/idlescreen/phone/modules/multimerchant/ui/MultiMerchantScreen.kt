package com.linkly.idlescreen.phone.modules.multimerchant.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.linkly.idlescreen.phone.PayApp.TransRec
import com.linkly.idlescreen.phone.app.ThemedText
import com.linkly.idlescreen.phone.app.getDefaultTextStyle
import com.linkly.idlescreen.phone.plugin.BaseModule.Companion.getLanguageString
import com.linkly.idlescreen.phone.plugin.PluginManager


@Composable
fun MultiMerchantScreen(
    modifier: Modifier = Modifier,
    transRec: TransRec,
    onMerchantSelected: (merchantIndex: Int) -> Unit,
    onCancel: () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xAA000000)),
        contentAlignment = Alignment.Center
    ) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF1E1E1E),
                contentColor = Color.White
            ),
            modifier = Modifier
                .padding(24.dp)
                .fillMaxWidth(0.9f)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .padding(24.dp)
                    .fillMaxWidth()
            ) {
                ThemedText(
                    text = "cancel",
                    style = getDefaultTextStyle(),
                    theme = PluginManager.getTheme()!!
                )
                Text(
                //    text = "Select Merchant",
                    text = "cancel",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White
                )
                Spacer(Modifier.height(16.dp))

                // Four merchant buttons. Selecting one ends the screen via onMerchantSelected.
                Button(
                    onClick = { onMerchantSelected(1) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Text("Merchant 1")
                }
                Button(
                    onClick = { onMerchantSelected(2) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Text("Merchant 2")
                }
                Button(
                    onClick = { onMerchantSelected(3) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Text("Merchant 3")
                }
                Button(
                    onClick = { onMerchantSelected(4) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                ) {
                    Text("Merchant 4")
                }

                Spacer(Modifier.height(16.dp))

                OutlinedButton(onClick = { onCancel() }) {
                    Text("Cancel")
                }
            }
        }
    }
}
