package com.yanlab.app.presentation.planning.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog

/**
 * 新增计划对话框
 * 
 * 功能：
 * - 输入计划名称（必填）
 * - 输入目标时长（必填，分钟）
 * - 输入备注（可选）
 * - 保存/取消按钮
 */
@Composable
fun AddPlanDialog(
    onDismiss: () -> Unit,
    onConfirm: (title: String, targetMinutes: Int, note: String?) -> Unit,
    modifier: Modifier = Modifier
) {
    var title by remember { mutableStateOf("") }
    var targetMinutes by remember { mutableStateOf("60") }
    var note by remember { mutableStateOf("") }
    var titleError by remember { mutableStateOf<String?>(null) }
    var minutesError by remember { mutableStateOf<String?>(null) }
    
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 标题
                Text(
                    text = "新增计划",
                    style = MaterialTheme.typography.headlineSmall
                )
                
                // 计划名称输入
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        titleError = null
                    },
                    label = { Text("计划名称 *") },
                    placeholder = { Text("例如：完成数据结构作业") },
                    isError = titleError != null,
                    supportingText = titleError?.let { { Text(it) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                
                // 目标时长输入
                OutlinedTextField(
                    value = targetMinutes,
                    onValueChange = {
                        if (it.all { char -> char.isDigit() }) {
                            targetMinutes = it
                            minutesError = null
                        }
                    },
                    label = { Text("目标时长（分钟）*") },
                    placeholder = { Text("60") },
                    isError = minutesError != null,
                    supportingText = minutesError?.let { { Text(it) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                
                // 备注输入
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("备注（可选）") },
                    placeholder = { Text("例如：第五章习题") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
                
                // 按钮
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("取消")
                    }
                    
                    Spacer(modifier = Modifier.width(8.dp))
                    
                    Button(
                        onClick = {
                            // 验证
                            var hasError = false
                            
                            if (title.isBlank()) {
                                titleError = "计划名称不能为空"
                                hasError = true
                            }
                            
                            val minutes = targetMinutes.toIntOrNull()
                            if (minutes == null || minutes <= 0) {
                                minutesError = "请输入有效的分钟数（大于0）"
                                hasError = true
                            }
                            
                            if (!hasError) {
                                onConfirm(
                                    title.trim(),
                                    minutes!!,
                                    note.trim().takeIf { it.isNotBlank() }
                                )
                            }
                        }
                    ) {
                        Text("保存")
                    }
                }
            }
        }
    }
}



