package com.tazvira.ai

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import java.util.Locale

class MainActivity : ComponentActivity() {
    private var tts: TextToSpeech? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                tts?.language = Locale("hi", "IN")
            }
        }
        setContent { TazviraHome(onSpeak = { speak(it) }) }
    }

    private fun speak(text: String) {
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "tazvira_reply")
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        tts = null
        super.onDestroy()
    }
}

@Composable
private fun TazviraHome(onSpeak: (String) -> Unit) {
    var heardText by remember { mutableStateOf("नमस्ते! मैं TAZVIRA AI हूँ।") }
    var status by remember { mutableStateOf("मुझसे बात करने के लिए माइक दबाएँ") }

    val speechLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val spoken = result.data
            ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            ?.firstOrNull()
        if (!spoken.isNullOrBlank()) {
            heardText = spoken
            status = "आपने कहा:"
            val reply = "आपने कहा $spoken। अभी मेरा AI इंटरनेट इंजन जोड़ा जाना बाकी है।"
            onSpeak(reply)
        } else {
            status = "आवाज़ समझ नहीं आई। दोबारा कोशिश करें।"
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) launchSpeech(speechLauncher)
        else status = "बात करने के लिए माइक्रोफोन अनुमति दें।"
    }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Color(0xFF080B10),
        surface = Color(0xFF111821),
        primary = Color(0xFF69E0E8)
    )) {
        Box(
            modifier = Modifier.fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xFF111A25), Color(0xFF05070A))))
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("TAZVIRA", color = Color.White, fontSize = 31.sp, fontWeight = FontWeight.Bold, letterSpacing = 5.sp)
                Text("AI ASSISTANT", color = Color(0xFF72DDE5), fontSize = 12.sp, letterSpacing = 4.sp)
                Spacer(Modifier.height(64.dp))
                Box(
                    modifier = Modifier.size(190.dp)
                        .background(
                            Brush.radialGradient(listOf(Color(0xFF285D70), Color(0xFF10212E), Color(0xFF0A1018))),
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text("◉", color = Color(0xFF8CF4F1), fontSize = 76.sp)
                }
                Spacer(Modifier.height(32.dp))
                Text(status, color = Color(0xFF9EADB9), fontSize = 14.sp)
                Spacer(Modifier.height(12.dp))
                Text(heardText, color = Color.White, fontSize = 18.sp)
                Spacer(Modifier.height(32.dp))
                Button(
                    onClick = {
                        status = "सुन रहा हूँ..."
                        // Speech recognition is started only after a clear user action.
                        // Always-on wake-word listening will be implemented separately.
                        val context = androidx.compose.ui.platform.LocalContext.current
                        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                            launchSpeech(speechLauncher)
                        } else {
                            permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1B8792)),
                    shape = RoundedCornerShape(28.dp),
                    modifier = Modifier.height(56.dp).fillMaxWidth()
                ) {
                    Text("🎙  बात करें", fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                }
                Spacer(Modifier.height(18.dp))
                Text("पहला Android prototype • इंटरनेट AI और wake word अगले चरण में", color = Color(0xFF667582), fontSize = 11.sp)
            }
        }
    }
}

private fun launchSpeech(
    launcher: androidx.activity.compose.ManagedActivityResultLauncher<Intent, androidx.activity.result.ActivityResult>
) {
    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, "hi-IN")
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "hi-IN")
        putExtra(RecognizerIntent.EXTRA_PROMPT, "TAZVIRA से बात करें")
    }
    try {
        launcher.launch(intent)
    } catch (_: Exception) {
        // A device without a speech recognition service will show no recognizer.
    }
}
