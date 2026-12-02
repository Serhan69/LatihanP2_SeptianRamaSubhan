package com.latihan.latihanp2_septianramasubhan.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.latihan.latihanp2_septianramasubhan.domain.CheckoutResult
import com.latihan.latihanp2_septianramasubhan.domain.Product
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CheckoutScreen(
    viewModel: CheckoutViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("LatihanP2 - Checkout System", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF3F51B5), // Indigo
                    titleContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF5F5F5)) // Light Gray background
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Student Identity Card
                item {
                    StudentIdentityCard()
                }

                // 2. Products Header
                item {
                    Text(
                        text = "Daftar Produk",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF303F9F)
                    )
                }

                // 3. Product Items List
                items(uiState.products) { product ->
                    ProductCard(
                        product = product,
                        onIncrement = { viewModel.updateQuantity(product.id, 1) },
                        onDecrement = { viewModel.updateQuantity(product.id, -1) }
                    )
                }

                // 4. Promo Code Section
                item {
                    PromoCodeSection(
                        promoCode = uiState.promoCode,
                        onPromoCodeChanged = viewModel::onPromoCodeChanged,
                        onApply = viewModel::applyPromoCode,
                        statusMessage = uiState.promoStatusMessage
                    )
                }

                // 5. Order Summary Card
                item {
                    OrderSummaryCard(
                        subtotal = uiState.subtotal,
                        discount = uiState.discount,
                        totalPayment = uiState.totalPayment,
                        onCheckoutClick = viewModel::processCheckout
                    )
                }

                item {
                    Spacer(modifier = Modifier.height(32.dp))
                }
            }

            // Checkout Success Result Dialog
            uiState.checkoutResult?.let { result ->
                CheckoutResultDialog(
                    result = result,
                    onDismiss = viewModel::dismissResult
                )
            }

            // Error Snackbar / Dialog
            uiState.errorMessage?.let { errorMsg ->
                AlertDialog(
                    onDismissRequest = viewModel::clearError,
                    title = { Text("Informasi") },
                    text = { Text(errorMsg) },
                    confirmButton = {
                        Button(onClick = viewModel::clearError) {
                            Text("OK")
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun StudentIdentityCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Identitas Mahasiswa",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF3F51B5)
            )
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = Color(0xFFE0E0E0), thickness = 1.dp)
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = "Nama:", color = Color.Gray, fontWeight = FontWeight.Medium)
                Text(text = "Septian Rama Subhan", fontWeight = FontWeight.Bold, color = Color.Black)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = "NIM:", color = Color.Gray, fontWeight = FontWeight.Medium)
                Text(text = "42240222", fontWeight = FontWeight.Bold, color = Color.Black)
            }
        }
    }
}

@Composable
fun ProductCard(
    product: Product,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit
) {
    val rupiahFormat = NumberFormat.getCurrencyInstance(Locale("id", "ID"))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.DarkGray
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = rupiahFormat.format(product.price),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF3F51B5),
                    fontWeight = FontWeight.SemiBold
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onDecrement,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFFE8EAF6))
                ) {
                    Icon(Icons.Default.Remove, contentDescription = "Kurang", tint = Color(0xFF3F51B5))
                }

                Text(
                    text = "${product.quantity}",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.widthIn(min = 24.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )

                IconButton(
                    onClick = onIncrement,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF3F51B5))
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah", tint = Color.White)
                }
            }
        }
    }
}

@Composable
fun PromoCodeSection(
    promoCode: String,
    onPromoCodeChanged: (String) -> Unit,
    onApply: () -> Unit,
    statusMessage: String?
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Kode Promo",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF3F51B5)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = promoCode,
                    onValueChange = onPromoCodeChanged,
                    placeholder = { Text("Contoh: SEPTIAN2024") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp)
                )
                Button(
                    onClick = onApply,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3F51B5)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.height(56.dp)
                ) {
                    Text("Gunakan")
                }
            }
            if (!statusMessage.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                val isSuccess = statusMessage.contains("berhasil")
                Text(
                    text = statusMessage,
                    color = if (isSuccess) Color(0xFF2E7D32) else Color(0xFFC62828),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Tips Promo: Gunakan 'SEPTIAN2024' (20%), 'RAMA10' (10%), atau 'LATIHANP2' (25%)",
                color = Color.Gray,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
fun OrderSummaryCard(
    subtotal: Double,
    discount: Double,
    totalPayment: Double,
    onCheckoutClick: () -> Unit
) {
    val rupiahFormat = NumberFormat.getCurrencyInstance(Locale("id", "ID"))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "Ringkasan Pembayaran",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF3F51B5)
            )
            Spacer(modifier = Modifier.height(12.dp))
            SummaryRow(label = "Subtotal", value = rupiahFormat.format(subtotal))
            Spacer(modifier = Modifier.height(6.dp))
            SummaryRow(label = "Diskon", value = "- " + rupiahFormat.format(discount), isDiscount = true)
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = Color(0xFFE0E0E0))
            Spacer(modifier = Modifier.height(8.dp))
            SummaryRow(label = "Total Pembayaran", value = rupiahFormat.format(totalPayment), isTotal = true)
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onCheckoutClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3F51B5))
            ) {
                Text(
                    text = "Proses Checkout",
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun SummaryRow(label: String, value: String, isDiscount: Boolean = false, isTotal: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = if (isTotal) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            fontWeight = if (isTotal) FontWeight.Bold else FontWeight.Normal,
            color = if (isTotal) Color.Black else Color.Gray
        )
        Text(
            text = value,
            style = if (isTotal) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = if (isDiscount) Color(0xFF2E7D32) else if (isTotal) Color(0xFF3F51B5) else Color.Black
        )
    }
}

@Composable
fun CheckoutResultDialog(
    result: CheckoutResult,
    onDismiss: () -> Unit
) {
    val rupiahFormat = NumberFormat.getCurrencyInstance(Locale("id", "ID"))

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(Icons.Default.CheckCircle, contentDescription = "Success", tint = Color(0xFF2E7D32), modifier = Modifier.size(48.dp))
        },
        title = {
            Text(
                text = "Checkout Berhasil!",
                fontWeight = FontWeight.Bold,
                color = Color(0xFF2E7D32)
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(text = "Terima kasih telah berbelanja, Septian Rama Subhan (42240222).", style = MaterialTheme.typography.bodyMedium)
                HorizontalDivider()
                Text(text = "Rincian Transaksi:", fontWeight = FontWeight.Bold)
                result.items.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "${item.name} x${item.quantity}", style = MaterialTheme.typography.bodySmall)
                        Text(text = rupiahFormat.format(item.price * item.quantity), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    }
                }
                HorizontalDivider()
                SummaryRow(label = "Subtotal", value = rupiahFormat.format(result.subtotal))
                SummaryRow(label = "Diskon (${result.promoCode.ifEmpty { "Tanpa Promo" }})", value = "- " + rupiahFormat.format(result.discount), isDiscount = true)
                SummaryRow(label = "Total Bayar", value = rupiahFormat.format(result.totalPayment), isTotal = true)
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3F51B5)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Tutup")
            }
        }
    )
}
