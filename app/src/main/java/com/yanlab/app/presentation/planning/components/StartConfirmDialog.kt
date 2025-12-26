package com.yanlab.app.presentation.planning.components

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * 启动确认对话框
 * 
 * 功能：
 * - 显示计划名称
 * - 确认是否开始专注
 */
@Composable
fun StartConfirmDialog(
    planTitle: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("开始专注")
        },
        text = {
            Text("是否开始「$planTitle」的专注？")
        },
        confirmButton = {
            Button(onClick = onConfirm) {
                Text("开始")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("稍后")
            }
        },
        modifier = modifier
    )
}



