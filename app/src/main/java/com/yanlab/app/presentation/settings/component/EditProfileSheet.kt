package com.yanlab.app.presentation.settings.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yanlab.app.presentation.settings.EditDialogState
import com.yanlab.app.presentation.settings.EditType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileSheet(
    state: EditDialogState,
    isSaving: Boolean,
    onValueChange: (String) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (state.type == EditType.NICKNAME) "编辑昵称" else "编辑个性签名"
            )
            OutlinedTextField(
                value = state.value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth(),
                supportingText = {
                    Text("${state.value.length}/${state.charLimit}")
                },
                isError = state.errorMessage != null,
                singleLine = state.type == EditType.NICKNAME,
                maxLines = if (state.type == EditType.NICKNAME) 1 else 4
            )
            if (state.errorMessage != null) {
                Text(
                    text = state.errorMessage,
                    color = androidx.compose.material3.MaterialTheme.colorScheme.error,
                    style = androidx.compose.material3.MaterialTheme.typography.bodySmall
                )
            }
            Button(
                onClick = onConfirm,
                enabled = !isSaving,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isSaving) "保存中..." else "保存修改")
            }
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("取消")
            }
        }
    }
}
