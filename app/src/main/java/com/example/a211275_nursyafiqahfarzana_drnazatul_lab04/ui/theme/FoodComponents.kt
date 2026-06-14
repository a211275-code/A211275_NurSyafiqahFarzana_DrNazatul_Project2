package com.example.a211275_nursyafiqahfarzana_drnazatul_lab04.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.example.a211275_nursyafiqahfarzana_drnazatul_lab04.data.FoodItem
import com.example.a211275_nursyafiqahfarzana_drnazatul_lab04.ui.theme.*
import androidx.compose.ui.platform.LocalContext // ✅ Make sure this import is added!

@Composable
fun ExpandableFoodCard(
    item: FoodItem,
    isFavourite: Boolean,
    onAddToCart: (FoodItem) -> Unit,
    onToggleFavourite: (FoodItem) -> Unit,
    onExpandCard: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val context = LocalContext.current

    // ✅ HELPER: Looks up drawable resource files dynamically by their text string name
    val drawableId = remember(item.imageName) {
        val resId = context.resources.getIdentifier(
            item.imageName,
            "drawable",
            context.packageName
        )
        // Fallback to default system gallery icon if the image resource isn't found in res/drawable
        if (resId != 0) resId else android.R.drawable.ic_menu_gallery
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clickable { expanded = !expanded
                if (expanded) { onExpandCard() } }
            .animateContentSize(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (expanded) Color(0xFFF4F8FF) else Color.White
        ),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {

                // ✅ UPDATED: Dynamic image box that responds directly to your Firestore text tokens!
                Image(
                    painter = painterResource(id = drawableId),
                    contentDescription = item.name,
                    modifier = Modifier
                        .size(60.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(LightSurface),
                    contentScale = ContentScale.Crop
                )

                Column(modifier = Modifier.padding(start = 12.dp).weight(1f)) {
                    Text(text = item.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(text = "RM ${String.format("%.2f", item.price)}", color = PrimaryBlue, fontWeight = FontWeight.Medium)
                }

                Icon(
                    imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = Color.Gray
                )
            }

            // Technical Step: Render Edamam API details when card drops open
            AnimatedVisibility(visible = expanded) {
                Column {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = Color(0xFFE5E9F0))

                    Text(
                        text = "Origin Country :",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryBlue,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                    Text(
                        text = item.ingredients,
                        fontSize = 12.sp,
                        color = Color.DarkGray,
                        lineHeight = 16.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { onToggleFavourite(item) }) {
                            Icon(
                                imageVector = if (isFavourite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Toggle Favorite",
                                tint = if (isFavourite) Color.Red else Color.Gray
                            )
                        }

                        Button(
                            onClick = { onAddToCart(item) },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Add to Cart", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// Keep your existing CategoryCircle and ReceiptRow components exactly how they are below...
@Composable
fun CategoryCircle(name: String, imageRes: Int) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .clip(CircleShape)
                .border(1.dp, PrimaryBlue, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = null,
                modifier = Modifier.size(40.dp).clip(CircleShape),
                contentScale = ContentScale.Crop
            )
        }
        Text(text = name, fontSize = 12.sp)
    }
}

@Composable
fun ReceiptRow(label: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(text = label, color = Color.Gray, fontSize = 12.sp)
        Text(text = value, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
    }
}