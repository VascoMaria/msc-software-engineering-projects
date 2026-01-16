package com.example.diceroller

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.diceroller.navigation.Screens


@Composable
fun BusinessCard(navController: NavController, modifier: Modifier = Modifier) {

    var name ="Vasco Miguel Raimão Maria"
    var phone = "961656071"
    var social = "@vascolas18"
    var mail = "fc56374@alunos.fc.ul.pt"

    Column(
        modifier = Modifier
            .fillMaxHeight()
            .fillMaxWidth()
            .background(color = Color.DarkGray),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        val image = painterResource(id = R.drawable.sigma_logo)
        Image(painter = image, contentDescription = null, modifier = Modifier
            .height(300.dp)
            .width(300.dp)
            .padding(top = 100.dp)
        )
        Text(text = name, color = Color.White, fontSize = 24.sp)
        Text(text = "petfunplace", color = Color(0xFF3ddc84), fontSize = 18.sp)
        Spacer(modifier = Modifier.height(360.dp))

        Button(
            onClick = { navController.navigate(Screens.Roll.route)},
        ) {
            Text(text = (stringResource(R.string.back)), fontSize = 24.sp)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 600.dp)
            .padding(bottom = 70.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 40.dp),
        ) {
            val icon = painterResource(id = R.drawable.phone)
            Icon(
                painter = icon,
                contentDescription = null,
                modifier = Modifier.padding(start = 60.dp, top = 1.dp),
                tint = Color(0xFF3ddc84)
            )
            Text(text = phone, modifier = Modifier.padding(start = 25.dp), color = Color.White, fontSize = 18.sp)
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 40.dp),
        ) {
            val icon2 = painterResource(id = R.drawable.email)
            Icon(
                painter = icon2,
                contentDescription = null,
                modifier = Modifier.padding(start = 60.dp, top = 1.dp),
                tint = Color(0xFF3ddc84)
            )
            Text(text = mail, modifier = Modifier.padding(start = 25.dp), color = Color.White, fontSize = 18.sp)
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 40.dp),
        ) {
            val icon3 = painterResource(id = R.drawable.social)
            Icon(
                painter = icon3,
                contentDescription = null,
                modifier = Modifier.padding(start = 60.dp, top = 1.dp),
                tint = Color(0xFF3ddc84)
            )
            Text(text = social, modifier = Modifier.padding(start = 25.dp), color = Color.White, fontSize = 18.sp)
        }
    }
}



