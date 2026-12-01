package com.group13.linkap.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.group13.linkap.R
import com.group13.linkap.ui.theme.GreenPrimary
import com.group13.linkap.ui.theme.GreenPrimaryDark
import com.group13.linkap.ui.theme.GreenSecondary
import com.group13.linkap.ui.theme.Inter
import com.group13.linkap.ui.theme.Nunito

@Composable
fun LinKapTopBar(
    isOnline: Boolean = true,
    onNotificationClick: () -> Unit = {}
) {
    // "Lin" switches to the lighter green in dark mode so it stays readable
    val linColor = if (isSystemInDarkTheme()) GreenPrimaryDark else GreenPrimary

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(R.drawable.linkap_logo),
                contentDescription = "LinKap Logo",
                modifier = Modifier.size(40.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            val logoTextStyle = TextStyle(
                fontFamily = Nunito,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 26.sp
            )

            Row {
                Text("Lin", style = logoTextStyle, color = linColor)
                Text("Kap", style = logoTextStyle, color = GreenSecondary)
            }
        }

        // Online / Offline Status Pill / Banner
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier
                .clip(RoundedCornerShape(999.dp))
                .background(
                    if (isOnline) Color(0xFF256B00).copy(alpha = 0.12f)
                    else Color(0xFFC62828).copy(alpha = 0.12f)
                )
                .padding(horizontal = 10.dp, vertical = 5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(if (isOnline) Color(0xFF2E7D32) else Color(0xFFC62828))
            )
            Text(
                text = if (isOnline) "Online" else "Offline",
                fontFamily = Inter,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
                color = if (isOnline) Color(0xFF2E7D32) else Color(0xFFC62828)
            )
        }
    }
}
