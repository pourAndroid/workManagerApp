package com.example.workmanagerapp

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            WorkManagerScreen()
        }
    }
}

@Composable
fun WorkManagerScreen() {
    val context = LocalContext.current
    val workManager = WorkManager.getInstance(context)

    // État pour savoir si on a la permission
    var hasNotificationPermission by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true // Pas besoin de permission explicite avant Android 13
            }
        )
    }

    // Lanceur pour demander la permission
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            hasNotificationPermission = isGranted
            if (isGranted) {
                Toast.makeText(context, "Permission accordée ! Réessayez.", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Permission refusée. Pas de notif.", Toast.LENGTH_SHORT).show()
            }
        }
    )

    fun lancerTache() {
        val workRequest = OneTimeWorkRequestBuilder<MonWorker>().build()
        workManager.enqueue(workRequest)
        Toast.makeText(context, "Tâche lancée en arrière-plan...", Toast.LENGTH_SHORT).show()
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Démonstration WorkManager", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(20.dp))

        Button(onClick = {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !hasNotificationPermission) {
                // Si on est sur Android 13+ et qu'on n'a pas la permission, on la demande
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                // Sinon, on lance direct la tâche
                lancerTache()
            }
        }) {
            Text(text = "Lancer la Tâche (avec Notif)")
        }

        if (!hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Text(
                text = "⚠️ Permission requise pour les notifications",
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}