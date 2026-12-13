package me.weishu.kernelsu.ui.screen.settings

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.core.content.FileProvider
import com.itos.coui.dialog.CouiDialogAction
import com.itos.coui.dialog.Dialog
import com.itos.coui.menu.rememberCouiWindowBackdrop
import me.weishu.kernelsu.ui.component.coui.couiWindowMaterial
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import me.weishu.kernelsu.BuildConfig
import me.weishu.kernelsu.R
import me.weishu.kernelsu.ui.component.dialog.rememberLoadingDialog
import me.weishu.kernelsu.ui.util.getBugreportFile
import java.io.File
import java.io.IOException
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@Composable
internal fun SendLogDialogCoui(show: Boolean, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val loading = rememberLoadingDialog()
    val logSaved = stringResource(R.string.log_saved)
    val sendLog = stringResource(R.string.send_log)
    val saveLog = stringResource(R.string.save_log)

    fun withReport(action: suspend (File) -> Unit) {
        scope.launch {
            try {
                loading.withLoading {
                    val report = withContext(Dispatchers.IO) { getBugreportFile(context) }
                    action(report)
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                Toast.makeText(context, error.localizedMessage ?: error.javaClass.simpleName, Toast.LENGTH_LONG).show()
            }
        }
    }

    val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/gzip")) { uri ->
        if (uri != null) withReport { report ->
            withContext(Dispatchers.IO) {
                val stream = context.contentResolver.openOutputStream(uri) ?: throw IOException(saveLog)
                stream.use { output -> report.inputStream().use { it.copyTo(output) } }
            }
            Toast.makeText(context, logSaved, Toast.LENGTH_SHORT).show()
        }
    }
    Dialog(
        backdrop = rememberCouiWindowBackdrop(),
        material = couiWindowMaterial(),
        visible = show,
        title = sendLog,
        onDismissRequest = onDismiss,
        confirmAction = CouiDialogAction(sendLog, onClick = {
            onDismiss()
            withReport { report ->
                val uri = FileProvider.getUriForFile(context, "${BuildConfig.APPLICATION_ID}.fileprovider", report)
                val share = Intent(Intent.ACTION_SEND).apply {
                    putExtra(Intent.EXTRA_STREAM, uri)
                    setDataAndType(uri, "application/gzip")
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
                context.startActivity(Intent.createChooser(share, sendLog))
            }
        }),
        neutralAction = CouiDialogAction(saveLog, onClick = {
            onDismiss()
            val timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd_HH_mm"))
            export.launch("KernelSU_bugreport_${timestamp}.tar.gz")
        }),
        dismissAction = CouiDialogAction(stringResource(android.R.string.cancel), onDismiss),
    )
}
