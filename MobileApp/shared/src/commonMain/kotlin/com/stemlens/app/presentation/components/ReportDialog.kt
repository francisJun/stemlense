package com.stemlens.app.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.stemlens.app.designsystem.components.UserInput
import com.stemlens.app.designsystem.components.modals.AppDialog
import com.stemlens.app.designsystem.components.modals.DialogType
import com.stemlens.app.generated.resources.Res
import com.stemlens.app.generated.resources.ai_content_report_btn_dialog_confirm
import com.stemlens.app.generated.resources.ai_content_report_btn_dialog_dismiss
import com.stemlens.app.generated.resources.ai_content_report_dialog_input_label
import com.stemlens.app.generated.resources.ai_content_report_dialog_message
import com.stemlens.app.generated.resources.ai_content_report_dialog_title
import org.jetbrains.compose.resources.stringResource

@Composable
fun ReportDialog(
    onDismiss: () -> Unit,
    onSubmitReport: (String) -> Unit,
) {
    var reportText by rememberSaveable { mutableStateOf("") }

    AppDialog(
        title = stringResource(Res.string.ai_content_report_dialog_title),
        text = stringResource(Res.string.ai_content_report_dialog_message),
        type = DialogType.ERROR,
        content = {
            UserInput(
                label = stringResource(Res.string.ai_content_report_dialog_input_label),
                value = reportText,
                onValueChange = { reportText = it },
            )
        },
        image = {},
        btnConfirmText = stringResource(Res.string.ai_content_report_btn_dialog_confirm),
        btnDismissText = stringResource(Res.string.ai_content_report_btn_dialog_dismiss),
        onConfirm = { onSubmitReport(reportText) },
        onDismiss = onDismiss,
    )
}
