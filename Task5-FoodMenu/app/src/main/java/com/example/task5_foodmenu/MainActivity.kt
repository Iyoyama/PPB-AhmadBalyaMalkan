package com.example.task5_foodmenu

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val LightBlue = Color(0xFFE3F2FD)
val DeepSkyBlue = Color(0xFF00BFFF)
val LightGray = Color(0xFF888888)

data class Food(
    val name: String,
    val description: String,
    val price: String,
    val imageRes: Int
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color.White
                ) {
                    FoodMenuScreen()
                }
            }
        }
    }
}

@Composable
fun FoodMenuHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 40.dp),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = {}
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Search"
            )
        }

        IconButton(
            onClick = {}
        ) {
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = "More"
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(
                start = 20.dp,
                end = 20.dp,
                top = 16.dp,
                bottom = 8.dp
            )
    ) {
        Text(
            text = "Food Menu",
            fontSize = 52.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            color = DeepSkyBlue,
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    top = 16.dp,
                    bottom = 3.dp
                )
        )
        Text(
            text = "Add your favorite menu to cart!",
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    bottom = 25.dp
                )
        )
    }
}

@Composable
fun FoodItemCard(food: Food) {
    var quantity by remember {
        mutableIntStateOf(0)
    }

    val context = LocalContext.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = 20.dp,
                end = 20.dp
            ),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = LightBlue
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = food.imageRes),
                contentDescription = food.name,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Crop
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 12.dp)
            ) {
                Text(
                    text = food.name,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                Text(
                    text = food.description,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(
                horizontalAlignment = Alignment.End
            ) {
                Text(
                    text = food.price,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold
                )

                Button(
                    onClick = {
                        quantity++
                        Toast.makeText(
                            context,
                            "${food.name} added to cart!",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DeepSkyBlue,
                        contentColor = Color.White
                    )
                ) {
                    Text(
                        text = if (quantity == 0) {
                            "Add"
                        } else {
                            "Added: $quantity"
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun FooterItem(
    text: String,
    icon: ImageVector,
    selected: Boolean = false
) {
    val itemColor = if (selected) {
        DeepSkyBlue
    } else {
        LightGray
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = text,
            tint = itemColor
        )

        Text(
            text = text,
            fontSize = 11.sp,
            color = itemColor
        )
    }
}

@Composable
fun FoodMenuFooter() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(
                top = 8.dp,
                bottom = 50.dp
            ),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        FooterItem(
            text = "Home",
            icon = Icons.Default.Home,
            selected = true
        )
    }
}

@Composable
fun FoodMenuScreen() {
    val foodList = listOf(
        Food(
            name = "Sushi Roll",
            description = "Salmon, egg, and cucumber",
            price = "$4.5",
            imageRes = R.drawable.salmonsushinew
        ),
        Food(
            name = "Pepperoni Pizza",
            description = "Tasty pepperoni pizza",
            price = "$8",
            imageRes = R.drawable.pepperonipizza
        ),
        Food(
            name = "Mac n Cheese",
            description = "Cheesy and tasty",
            price = "$5.5",
            imageRes = R.drawable.macncheeseyum
        ),
        Food(
            name = "Tenderloin Steak",
            description = "With mashed potato",
            price = "$9.5",
            imageRes = R.drawable.tenderloin
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        FoodMenuHeader()

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(
                    start = 20.dp,
                    end = 20.dp
                ),
            verticalArrangement = Arrangement.spacedBy(15.dp)
        ) {
            items(foodList) { food ->
                FoodItemCard(
                    food = food
                )
            }
        }

        FoodMenuFooter()
    }
}

@Preview(
    showBackground = true,
    showSystemUi = true,
    device = "id:pixel_6"
)
@Composable
fun FoodMenuPreview() {
    MaterialTheme {
        FoodMenuScreen()
    }
}
