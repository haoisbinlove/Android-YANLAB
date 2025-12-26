package com.yanlab.app.presentation.settings

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.DeleteForever
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LockReset
import androidx.compose.material.icons.outlined.MailOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.yanlab.app.presentation.settings.component.EditProfileSheet
import com.yanlab.app.presentation.settings.component.ProfileCard
import com.yanlab.app.presentation.settings.component.SettingsItem
import com.yanlab.app.presentation.settings.component.SettingsSection
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateToResetPassword: () -> Unit,
    onNavigateToHelp: () -> Unit,
    onLogoutSuccess: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val avatarPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { viewModel.updateAvatar(it.toString()) }
    }

    LaunchedEffect(uiState.uiMessage) {
        uiState.uiMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.consumeMessage()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collectLatest { event ->
            when (event) {
                SettingsEvent.LogoutSuccess,
                SettingsEvent.DataCleared -> onLogoutSuccess()
            }
        }
    }

    fun openFeedbackEmail() {
        val intent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.parse("mailto:support@yanlab.com")
            putExtra(Intent.EXTRA_SUBJECT, "YANLAB 设置反馈")
        }
        runCatching { context.startActivity(intent) }
            .onFailure { viewModel.showComingSoon("未检测到可用的邮件应用") }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "⚙️ 设置中心",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = Color.Transparent,
        contentColor = MaterialTheme.colorScheme.onBackground
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (uiState.isLoadingProfile) {
                    item {
                        LinearProgressIndicator(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        )
                    }
                }
                item {
                    ProfileCard(
                        profile = uiState.profile,
                        onAvatarClick = { avatarPickerLauncher.launch("image/*") },
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }
                item {
                    SettingsSection(title = "📃 主页信息") {
                        SettingsItem(
                            title = "编辑昵称",
                            subtitle = "更新展示昵称",
                            icon = Icons.Outlined.Edit,
                            onClick = { viewModel.openEditDialog(EditType.NICKNAME) }
                        )
                        SettingsItem(
                            title = "编辑签名",
                            subtitle = "记录你的心情和状态",
                            icon = Icons.Outlined.Info,
                            showDivider = false,
                            onClick = { viewModel.openEditDialog(EditType.SIGNATURE) }
                        )
                    }
                }
                item {
                    SettingsSection(title = "😈 账号操作") {
                        SettingsItem(
                            title = "重置密码",
                            subtitle = "跳转安全中心修改密码",
                            icon = Icons.Outlined.LockReset,
                            onClick = onNavigateToResetPassword
                        )
                        SettingsItem(
                            title = "退出登录",
                            subtitle = "清理会话后返回登录页",
                            icon = Icons.AutoMirrored.Outlined.Logout,
                            showDivider = false,
                            onClick = { viewModel.showLogoutDialog() }
                        )
                    }
                }
                item {
                    SettingsSection(title = "👩‍🔧 辅助信息") {
                        SettingsItem(
                            title = "使用帮助",
                            subtitle = "了解常见问题与排障指南",
                            icon = Icons.Outlined.Info,
                            onClick = onNavigateToHelp
                        )
                        SettingsItem(
                            title = "反馈与联系我们",
                            subtitle = "发送邮件给 YanYan 团队",
                            icon = Icons.Outlined.MailOutline,
                            showDivider = false,
                            onClick = { openFeedbackEmail() }
                        )
                    }
                }
                item {
                    SettingsSection(title = "🚫 数据与安全") {
                        SettingsItem(
                            title = "清除所有数据",
                            subtitle = "高危操作，清理本地缓存与设置",
                            icon = Icons.Outlined.DeleteForever,
                            danger = true,
                            showDivider = false,
                            onClick = { viewModel.showDataClearDialog() }
                        )
                    }
                }
            }
        }
    }

    if (uiState.logoutDialogVisible) {
        AlertDialog(
            onDismissRequest = viewModel::dismissLogoutDialog,
            title = { Text("退出登录") },
            text = { Text("确定退出当前账号吗？本地会话将被清理，需要重新登录。") },
            confirmButton = {
                TextButton(
                    onClick = viewModel::confirmLogout,
                    enabled = !uiState.isLoggingOut
                ) {
                    Text(if (uiState.isLoggingOut) "退出中..." else "确认退出")
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissLogoutDialog) {
                    Text("取消")
                }
            }
        )
    }

    if (uiState.clearDataDialogVisible) {
        AlertDialog(
            onDismissRequest = viewModel::dismissDataClearDialog,
            title = { Text("清除所有数据") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("该操作会删除本地数据库、缓存与账号信息，并要求重新登录。")
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = uiState.clearDataChecked,
                            onCheckedChange = viewModel::toggleClearDataConsent
                        )
                        Text("我已了解并确认清除所有数据")
                    }
                    OutlinedTextField(
                        value = uiState.clearDataInput,
                        onValueChange = viewModel::updateClearDataInput,
                        label = { Text("输入账号 ID 后四位确认") },
                        singleLine = true
                    )
                    uiState.clearDataError?.let { error ->
                        Text(
                            text = error,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = viewModel::confirmClearData,
                    enabled = !uiState.isClearingData
                ) {
                    Text(if (uiState.isClearingData) "清理中..." else "确认清理")
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::dismissDataClearDialog) {
                    Text("取消")
                }
            }
        )
    }

    uiState.editDialogState?.let { dialogState ->
        EditProfileSheet(
            state = dialogState,
            isSaving = uiState.isUpdatingProfile,
            onValueChange = viewModel::updateEditValue,
            onDismiss = viewModel::dismissEditDialog,
            onConfirm = viewModel::saveEditValue
        )
    }
}
