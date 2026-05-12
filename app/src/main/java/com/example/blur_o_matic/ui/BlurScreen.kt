package com.example.blur_o_matic.ui

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.work.WorkInfo
import com.example.blur_o_matic.KEY_IMAGE_URI
import com.example.blur_o_matic.R
import com.example.blur_o_matic.data.BlurAmount

@Composable
fun BlurScreen(
    modifier: Modifier = Modifier,
    blurViewModel: BlurViewModel = viewModel(factory = BlurViewModel.Factory)
) {
    val uiState by blurViewModel.uiState.collectAsState()
    val workInfo by blurViewModel.outputWorkInfo.collectAsState(initial = null)
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(R.drawable.cupcake),
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Select Blur Amount",
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.align(Alignment.Start)
        )
        BlurAmountOptions(
            selectedAmount = uiState.blurAmount,
            onAmountSelected = { blurViewModel.updateBlurAmount(it) },
            enabled = workInfo?.state != WorkInfo.State.RUNNING
        )
        Spacer(modifier = Modifier.weight(1f))
        
        if (workInfo?.state == WorkInfo.State.RUNNING) {
            CircularProgressIndicator(modifier = Modifier.padding(bottom = 16.dp))
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            val isRunning = workInfo?.state == WorkInfo.State.RUNNING
            val isFinished = workInfo?.state == WorkInfo.State.SUCCEEDED
            
            if (isRunning) {
                Button(
                    onClick = { blurViewModel.cancelWork() },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Cancel")
                }
            } else {
                Button(
                    onClick = { blurViewModel.applyBlur(uiState.blurAmount.blurLevel) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Start")
                }
            }

            if (isFinished) {
                val outputUri = workInfo?.outputData?.getString(KEY_IMAGE_URI)
                if (!outputUri.isNullOrEmpty()) {
                    OutlinedButton(
                        onClick = { showBlurredImage(context, outputUri) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("See File")
                    }
                }
            }
        }
    }
}

private fun showBlurredImage(context: Context, imageUri: String) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(imageUri))
    intent.flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
    if (intent.resolveActivity(context.packageManager) != null) {
        context.startActivity(intent)
    }
}

@Composable
fun BlurAmountOptions(
    selectedAmount: BlurAmount,
    onAmountSelected: (BlurAmount) -> Unit,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.selectableGroup()) {
        BlurAmount.values().forEach { amount ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = (amount == selectedAmount),
                        onClick = { if (enabled) onAmountSelected(amount) },
                        role = Role.RadioButton,
                        enabled = enabled
                    )
                    .padding(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = (amount == selectedAmount),
                    onClick = null,
                    enabled = enabled
                )
                Text(
                    text = when (amount) {
                        BlurAmount.Low -> "A little blurred"
                        BlurAmount.Medium -> "More blurred"
                        BlurAmount.High -> "The most blurred"
                    },
                    modifier = Modifier.padding(start = 16.dp),
                    color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f)
                )
            }
        }
    }
}
