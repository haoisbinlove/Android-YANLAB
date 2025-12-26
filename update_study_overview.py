from pathlib import Path
path = Path('app/src/main/java/com/yanlab/app/presentation/study/StudyScreen.kt')
text = path.read_text(encoding='utf-8')
old_block = """    Scaffold(\n        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),\n        topBar = {\n            TopAppBar(\n                title = { Text(\"馃尭 瀛︿範鏃跺厜\") },\n                scrollBehavior = scrollBehavior, \n                colors = TopAppBarDefaults.topAppBarColors(\n                    containerColor = MaterialTheme.colorScheme.surface,\n                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer\n                )\n            )\n        },\n        snackbarHost = { SnackbarHost(snackbarHostState) }\n    ) { padding ->"""
new_block = """    Scaffold(\n        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),\n        topBar = {\n            TopAppBar(\n                title = { Text(\"馃尭 瀛︿範鏃跺厜\") },\n                scrollBehavior = scrollBehavior,\n                colors = TopAppBarDefaults.topAppBarColors(\n                    containerColor = Color.Transparent,\n                    scrolledContainerColor = Color.Transparent,\n                    titleContentColor = MaterialTheme.colorScheme.onSurface\n                )\n            )\n        },\n        snackbarHost = { SnackbarHost(snackbarHostState) },\n        containerColor = Color.Transparent,\n        contentColor = MaterialTheme.colorScheme.onBackground\n    ) { padding ->"""
if old_block not in text:
    raise SystemExit('old block not found')
text = text.replace(old_block, new_block)
path.write_text(text, encoding='utf-8')
