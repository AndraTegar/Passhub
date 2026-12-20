package com.atpro.passhub

import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.fragment.app.FragmentActivity
import com.atpro.passhub.presentation.navigation.AppNavHost
import com.atpro.passhub.security.biometric.BiometricHelper
import com.atpro.passhub.ui.theme.*
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween

class MainActivity : FragmentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val prefs = getSharedPreferences("passhub_settings", Context.MODE_PRIVATE)
        val isBiometricEnabled = prefs.getBoolean("biometric_unlock", false) &&
                BiometricHelper.canAuthenticate(this)

        setContent {
            PasshubTheme {
                var isUnlocked by remember { mutableStateOf(!isBiometricEnabled) }

                Crossfade(
                    targetState = isUnlocked,
                    animationSpec = tween(durationMillis = 350),
                    label = "UnlockTransition"
                ) { unlocked ->
                    if (unlocked) {
                        AppNavHost()
                    } else {
                        BiometricLockScreen(
                            onUnlockRequest = {
                                BiometricHelper.authenticate(
                                    activity = this@MainActivity,
                                    onSuccess = { isUnlocked = true },
                                    onError = { message ->
                                        Toast.makeText(this@MainActivity, message, Toast.LENGTH_SHORT).show()
                                    }
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BiometricLockScreen(
    onUnlockRequest: () -> Unit
) {
    LaunchedEffect(Unit) {
        onUnlockRequest()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CoklatBackground)
            .systemBarsPadding()
            .padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_app_logo),
            contentDescription = "Passhub Logo",
            tint = Color.Unspecified,
            modifier = Modifier.size(96.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Passhub Locked",
            color = PutihPure,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Use fingerprint or screen lock to unlock your password vault.",
            color = PutihPure.copy(alpha = 0.75f),
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.height(36.dp))

        Button(
            onClick = onUnlockRequest,
            colors = ButtonDefaults.buttonColors(containerColor = CoklatGelap),
            shape = RoundedCornerShape(50),
            contentPadding = PaddingValues(horizontal = 28.dp, vertical = 14.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.Fingerprint,
                contentDescription = "Unlock",
                tint = PutihPure,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = "Unlock",
                color = PutihPure,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
