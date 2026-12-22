package com.example.slideshow

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.slideshow.ui.theme.SlideshowTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SlideshowTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    SlideshowLayout()
                }
            }
        }
    }
}

// The image and caption at the same position go together
val images = listOf(
    R.drawable.mercury,
    R.drawable.venus,
    R.drawable.earth,
    R.drawable.mars,
    R.drawable.jupiter,
    R.drawable.saturn
)

val captions = listOf(
    R.string.mercury_caption,
    R.string.venus_caption,
    R.string.earth_caption,
    R.string.mars_caption,
    R.string.jupiter_caption,
    R.string.saturn_caption
)

@Composable
fun SlideshowLayout() {
    var current by rememberSaveable { mutableIntStateOf(0) }
    var numberInput by rememberSaveable { mutableStateOf("") }
    var showError by rememberSaveable { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    // People count from 1, but the list starts at 0
    fun goToPicture() {
        val number = numberInput.toIntOrNull()
        if (number != null && number in 1..images.size) {
            current = number - 1
            numberInput = ""
            showError = false
            focusManager.clearFocus()
        } else {
            showError = true
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(images[current]),
            contentDescription = stringResource(captions[current]),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(4f / 3f)
                .clip(RoundedCornerShape(16.dp))
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = stringResource(captions[current]),
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
            minLines = 2
        )
        Text(text = stringResource(R.string.position, current + 1, images.size))
        Spacer(modifier = Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            // Adding images.size keeps the number from going below 0
            Button(
                onClick = { current = (current - 1 + images.size) % images.size },
                modifier = Modifier.weight(1f)
            ) {
                Text(stringResource(R.string.back))
            }
            // % goes back to 0 after the last picture
            Button(
                onClick = { current = (current + 1) % images.size },
                modifier = Modifier.weight(1f)
            ) {
                Text(stringResource(R.string.next))
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = numberInput,
                onValueChange = {
                    numberInput = it
                    showError = false
                },
                label = { Text(stringResource(R.string.picture_number)) },
                isError = showError,
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Go
                ),
                keyboardActions = KeyboardActions(onGo = { goToPicture() }),
                modifier = Modifier.weight(1f)
            )
            Button(onClick = { goToPicture() }) {
                Text(stringResource(R.string.go))
            }
        }
        if (showError) {
            Text(
                text = stringResource(R.string.number_error, images.size),
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SlideshowPreview() {
    SlideshowTheme {
        SlideshowLayout()
    }
}
