package com.jegly.offlineLLM.ui.screens

import androidx.compose.material3.ExposedDropdownMenu
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.jegly.offlineLLM.ai.SystemPrompts
import com.jegly.offlineLLM.ui.theme.AppFont
import com.jegly.offlineLLM.ui.theme.CatppuccinAccent
import com.jegly.offlineLLM.ui.theme.CatppuccinFlavor
import com.jegly.offlineLLM.ui.theme.DraculaAccent
import com.jegly.offlineLLM.ui.theme.PtyxisPalette
import com.jegly.offlineLLM.ui.theme.ThemeMode
import com.jegly.offlineLLM.ui.theme.accentColors
import com.jegly.offlineLLM.ui.theme.catppuccinAccentColor
import com.jegly.offlineLLM.ui.theme.catppuccinFlavorFromKey
import com.jegly.offlineLLM.ui.theme.draculaAccentColor
import com.jegly.offlineLLM.utils.FileUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onNavigateBack: () -> Unit,
    onNavigateToAbout: () -> Unit = {},
    onNavigateToHelp: () -> Unit = {},
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    val importModelLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> uri?.let { viewModel.importModel(it) } }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> uri?.let { viewModel.exportChats(it) } }

    val importChatsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> uri?.let { viewModel.importChats(it) } }

    var showClearDialog by remember { mutableStateOf(false) }
    var clearConfirmText by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("الإعدادات") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "رجوع")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // === THEME ===
            SectionHeader("المظهر")
            ThemeMode.entries.forEach { mode ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .selectable(
                            selected = uiState.themeMode == mode.name,
                            onClick = { viewModel.setTheme(mode) },
                            role = Role.RadioButton,
                        ),
                    colors = CardDefaults.cardColors(
                        containerColor = if (uiState.themeMode == mode.name)
                            MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceVariant,
                    ),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = uiState.themeMode == mode.name, onClick = null)
                        Text(mode.label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(start = 12.dp))
                    }
                }
            }

            // === ACCENT COLOUR ===
            SectionHeader("لون التمييز")
            when (uiState.themeMode) {
                ThemeMode.CATPPUCCIN.name -> {
                    val selectedFlavor = catppuccinFlavorFromKey(uiState.catppuccinFlavor)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        CatppuccinFlavor.entries.forEach { flavor ->
                            Button(
                                onClick = { viewModel.setCatppuccinFlavor(flavor.key) },
                                colors = if (selectedFlavor == flavor) ButtonDefaults.buttonColors() else ButtonDefaults.outlinedButtonColors(),
                                modifier = Modifier.weight(1f),
                            ) { Text(flavor.displayName) }
                        }
                    }
                    val catScrollState = rememberScrollState()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(catScrollState)
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        CatppuccinAccent.entries.forEach { accent ->
                            val isمحدد = uiState.catppuccinAccent == accent.key
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(catppuccinAccentColor(selectedFlavor, accent))
                                    .then(if (isمحدد) Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape) else Modifier)
                                    .clickable { viewModel.setCatppuccinAccent(accent.key) },
                                contentAlignment = Alignment.Center,
                            ) {
                                if (isمحدد) {
                                    Icon(Icons.Filled.Check, contentDescription = "محدد", tint = Color.Black.copy(alpha = 0.6f), modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                    MonochromeAccentsToggle(uiState.monochromeAccents) { viewModel.setMonochromeAccents(it) }
                }
                ThemeMode.DRACULA.name -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        DraculaAccent.entries.forEach { accent ->
                            val isمحدد = uiState.draculaAccent == accent.key
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(draculaAccentColor(dark = true, accent = accent))
                                    .then(if (isمحدد) Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape) else Modifier)
                                    .clickable { viewModel.setDraculaAccent(accent.key) },
                                contentAlignment = Alignment.Center,
                            ) {
                                if (isمحدد) {
                                    Icon(Icons.Filled.Check, contentDescription = "محدد", tint = Color.Black.copy(alpha = 0.6f), modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                    MonochromeAccentsToggle(uiState.monochromeAccents) { viewModel.setMonochromeAccents(it) }
                }
                ThemeMode.PTYXIS.name -> {
                    val ptyxisScrollState = rememberScrollState()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(ptyxisScrollState)
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        PtyxisPalette.entries.forEach { palette ->
                            val isمحدد = uiState.ptyxisPalette == palette.key
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(Color(palette.primaryC))
                                    .then(if (isمحدد) Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape) else Modifier)
                                    .clickable { viewModel.setPtyxisPalette(palette.key) },
                                contentAlignment = Alignment.Center,
                            ) {
                                if (isمحدد) {
                                    Icon(Icons.Filled.Check, contentDescription = "محدد", tint = Color.Black.copy(alpha = 0.6f), modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                    Text(
                        PtyxisPalette.entries.find { it.key == uiState.ptyxisPalette }?.displayName ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                else -> {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        accentColors.forEach { accent ->
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(accent.seed)
                                    .then(if (uiState.accentColor == accent.key) Modifier.border(3.dp, MaterialTheme.colorScheme.onSurface, CircleShape) else Modifier)
                                    .clickable { viewModel.setAccentColor(accent.key) },
                                contentAlignment = Alignment.Center,
                            ) {
                                if (uiState.accentColor == accent.key) {
                                    Icon(Icons.Filled.Check, contentDescription = "محدد", tint = Color.White, modifier = Modifier.size(20.dp))
                                }
                            }
                        }
                    }
                }
            }

            HorizontalDivider()

            // === FONT ===
            SectionHeader("الخط")
            val fontScrollState = rememberScrollState()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(fontScrollState),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                AppFont.entries.forEach { font ->
                    Button(
                        onClick = { viewModel.setAppFont(font.key) },
                        colors = if (uiState.appFont == font.key) ButtonDefaults.buttonColors() else ButtonDefaults.outlinedButtonColors(),
                    ) { Text(font.displayName) }
                }
            }
            var fontScaleValue by remember { mutableFloatStateOf(uiState.fontScale) }
            ParamSlider(
                label = "حجم النص: ${(fontScaleValue * 100).toInt()}%",
                description = "يغيّر حجم النص في التطبيق. 100٪ هو الحجم الافتراضي.",
                value = fontScaleValue,
                onValueChange = { fontScaleValue = it },
                onValueChangeFinished = { viewModel.setFontScale(fontScaleValue) },
                valueRange = 0.85f..1.3f,
                steps = 8,
            )

            HorizontalDivider()

            // === MODEL ===
            SectionHeader("النموذج")
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    if (uiState.activeModel != null) {
                        Text("النموذج النشط: ${uiState.activeModel!!.name}", style = MaterialTheme.typography.titleSmall)
                        Text("الحجم: ${FileUtils.formatFileSize(uiState.activeModel!!.sizeBytes)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        Text("لم يتم اختيار نموذج", style = MaterialTheme.typography.titleSmall)
                    }
                }
            }
            uiState.models.forEach { model ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (model.id == uiState.activeModel?.id) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                    ),
                ) {
                    Row(modifier = Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(model.name, style = MaterialTheme.typography.bodyLarge)
                            Text("${FileUtils.formatFileSize(model.sizeBytes)} | السياق: ${model.contextSize}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Row {
                            if (model.id != uiState.activeModel?.id) {
                                TextButton(onClick = { viewModel.selectModel(model.id) }) { Text("استخدام") }
                            }
                            if (!model.isBundled) {
                                IconButton(onClick = { viewModel.deleteModel(model.id) }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "حذف")
                                }
                            }
                        }
                    }
                }
            }
            Button(onClick = { importModelLauncher.launch(arrayOf("*/*")) }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.FileOpen, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
                Text("استيراد نموذج GGUF")
            }

            HorizontalDivider()

            // === PERFORMANCE ===
            SectionHeader("الأداء")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("تسريع GPU (Vulkan)")
                    Text(
                        if (uiState.gpuDeviceName.isNotEmpty()) "GPU: ${uiState.gpuDeviceName}"
                        else "No compatible GPU detected",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(checked = uiState.useGpu, onCheckedChange = { viewModel.setUseGpu(it) })
            }
            if (uiState.useGpu) {
                var gpuLayersValue by remember { mutableFloatStateOf(uiState.gpuLayers.toFloat()) }
                ParamSlider(
                    label = "طبقات GPU: ${gpuLayersValue.toInt()}" + if (gpuLayersValue.toInt() >= 99) " (الكل)" else "",
                    description = "عدد طبقات النموذج التي تُعالَج بواسطة GPU. القيمة 99 تعني جميع الطبقات. قلّلها إذا فشل التحميل أو نفدت الذاكرة.",
                    value = gpuLayersValue,
                    onValueChange = { gpuLayersValue = it },
                    onValueChangeFinished = { viewModel.setGpuLayers(gpuLayersValue.toInt()) },
                    valueRange = 1f..99f,
                    steps = 97,
                )
            }
            val maxThreads = remember { Runtime.getRuntime().availableProcessors() }
            var threadsValue by remember { mutableFloatStateOf(uiState.numThreads.toFloat()) }
            ParamSlider(
                label = "خيوط المعالجة: ${threadsValue.toInt()}",
                description = "عدد خيوط المعالجة المستخدمة لتشغيل النموذج. زيادتها تحسّن السرعة إلى حد معين، وقد تؤدي الزيادة المفرطة إلى ارتفاع الحرارة.",
                value = threadsValue,
                onValueChange = { threadsValue = it },
                onValueChangeFinished = { viewModel.setNumThreads(threadsValue.toInt()) },
                valueRange = 1f..maxThreads.toFloat(),
                steps = (maxThreads - 2).coerceAtLeast(0),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("تحميل النموذج عبر الذاكرة الافتراضية")
                    Text("تحميل أجزاء النموذج عند الحاجة لتقليل استهلاك الذاكرة (موصى به)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = uiState.useMmap, onCheckedChange = { viewModel.setUseMmap(it) })
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("تثبيت النموذج في الذاكرة")
                    Text("يمنع نقل النموذج خارج الذاكرة؛ وقد لا يتوفر على بعض الأجهزة", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = uiState.useMlock, onCheckedChange = { viewModel.setUseMlock(it) })
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("ذاكرة KV مضغوطة (تجريبية)")
                    Text("تقلل استهلاك الذاكرة للمحادثات الطويلة إلى النصف. عطّلها إذا تعذر تحميل النموذج.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = uiState.kvCacheQ8, onCheckedChange = { viewModel.setKvCacheQ8(it) })
            }
            Text(
                "Changes apply the next time a model is loaded.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            // Which ggml backend plugin actually won the runtime scoring on this
            // device. Seven CPU variants ship in the APK and only one is chosen;
            // without this there is no way to tell a phone running the fast
            // dotprod/i8mm kernels from one that fell back to the armv8.0
            // baseline, which is several times slower on quantized models.
            // Selectable so it can be pasted into a bug report.
            if (uiState.backendInfo.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text("محرك التشغيل النشط", style = MaterialTheme.typography.bodyMedium)
                SelectionContainer {
                    Text(
                        uiState.backendInfo.trim(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    "Include this when reporting slow performance. DOTPROD and MATMUL_INT8 " +
                        "mean the fast quantized-matmul kernels are in use.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            HorizontalDivider()

            // === SAMPLING PARAMETERS ===
            SectionHeader("معايير التوليد")

            // Temperature
            var tempValue by remember { mutableFloatStateOf(uiState.temperature) }
            ParamSlider(
                label = "درجة الحرارة: ${String.format("%.2f", tempValue)}",
                description = "يتحكم في عشوائية الرد. القيم المنخفضة تعطي إجابات أكثر تركيزاً وثباتاً، والمرتفعة تزيد التنوع والإبداع.",
                value = tempValue,
                onValueChange = { tempValue = it },
                onValueChangeFinished = { viewModel.setTemperature(tempValue) },
                valueRange = 0.1f..2.0f,
                steps = 38,
            )

            // Top-P (nucleus sampling)
            var topPValue by remember { mutableFloatStateOf(uiState.topP) }
            ParamSlider(
                label = "Top-P: ${String.format("%.2f", topPValue)}",
                description = "طريقة أخذ عينات تعتمد على الاحتمال التراكمي للرموز. القيم المنخفضة تجعل الاختيار أكثر تركيزاً.",
                value = topPValue,
                onValueChange = { topPValue = it },
                onValueChangeFinished = { viewModel.setTopP(topPValue) },
                valueRange = 0.1f..1.0f,
                steps = 18,
            )

            // Top-K
            var topKValue by remember { mutableIntStateOf(uiState.topK) }
            ParamSlider(
                label = "Top-K: $topKValue",
                description = "يحصر الاختيار في أكثر K رموز احتمالاً. القيم المنخفضة تزيد التركيز، والقيمة 0 تعطل هذا القيد.",
                value = topKValue.toFloat(),
                onValueChange = { topKValue = it.toInt() },
                onValueChangeFinished = { viewModel.setTopK(topKValue) },
                valueRange = 0f..100f,
                steps = 20,
            )

            // Min-P
            var minPValue by remember { mutableFloatStateOf(uiState.minP) }
            ParamSlider(
                label = "Min-P: ${String.format("%.2f", minPValue)}",
                description = "يستبعد الرموز التي يقل احتمالها عن هذه النسبة مقارنة بأعلى رمز احتمالاً. وهو بديل تكيفي عن Top-K.",
                value = minPValue,
                onValueChange = { minPValue = it },
                onValueChangeFinished = { viewModel.setMinP(minPValue) },
                valueRange = 0.0f..0.5f,
                steps = 10,
            )

            // Repeat Penalty
            var repeatValue by remember { mutableFloatStateOf(uiState.repeatPenalty) }
            ParamSlider(
                label = "معامل منع التكرار: ${String.format("%.2f", repeatValue)}",
                description = "يقلل تكرار الرموز. القيمة 1.0 تعني عدم تطبيق عقوبة، والقيم الأعلى تقلل التكرار.",
                value = repeatValue,
                onValueChange = { repeatValue = it },
                onValueChangeFinished = { viewModel.setRepeatPenalty(repeatValue) },
                valueRange = 1.0f..2.0f,
                steps = 20,
            )

            // Max tokens
            Text("الحد الأقصى للرموز: ${uiState.maxTokens}", style = MaterialTheme.typography.bodyMedium)
            Text("أقصى عدد من الرموز التي يمكن للنموذج إنشاؤها في كل رد.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(256, 512, 1024, 2048).forEach { value ->
                    Button(
                        onClick = { viewModel.setMaxTokens(value) },
                        colors = if (uiState.maxTokens == value) ButtonDefaults.buttonColors() else ButtonDefaults.outlinedButtonColors(),
                        modifier = Modifier.weight(1f),
                    ) { Text("$value") }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(3000, 3500, 4000).forEach { value ->
                    Button(
                        onClick = { viewModel.setMaxTokens(value) },
                        colors = if (uiState.maxTokens == value) ButtonDefaults.buttonColors() else ButtonDefaults.outlinedButtonColors(),
                        modifier = Modifier.weight(1f),
                    ) { Text("$value") }
                }
            }

            // Context size slider
            var ctxValue by remember { mutableFloatStateOf(uiState.contextSize.toFloat()) }
            ParamSlider(
                label = "حجم السياق: ${ctxValue.toInt()}",
                description = "عدد رموز سجل المحادثة التي يستطيع النموذج الرجوع إليها. زيادته تحافظ على سياق أطول لكنها تستهلك ذاكرة أكبر.",
                value = ctxValue,
                onValueChange = { ctxValue = it },
                onValueChangeFinished = { viewModel.setContextSize(ctxValue.toInt()) },
                valueRange = 512f..16384f,
                steps = 31,
            )

            HorizontalDivider()

            // === THINKING TOGGLE ===
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("إخفاء وسوم التفكير")
                    Text("إخفاء مقاطع <think> من مخرجات النموذج", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = uiState.disableThinking, onCheckedChange = { viewModel.setDisableThinking(it) })
            }

            HorizontalDivider()

            // === SYSTEM PROMPT ===
            SectionHeader("تعليمات النظام")
            var promptExpanded by remember { mutableStateOf(false) }
            var customPrompt by rememberSaveable { mutableStateOf(uiState.customSystemPrompt) }
            ExposedDropdownMenuBox(expanded = promptExpanded, onExpandedChange = { promptExpanded = it }) {
                OutlinedTextField(
                    value = SystemPrompts.getLabel(uiState.systemPromptKey),
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = promptExpanded) },
                    modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                )
                ExposedDropdownMenu(expanded = promptExpanded, onDismissRequest = { promptExpanded = false }) {
                    SystemPrompts.options.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option.label) },
                            onClick = { viewModel.setSystemPrompt(option.key); promptExpanded = false }
                        )
                    }
                }
            }
            if (uiState.systemPromptKey == "translator") {
                var fromExpanded by remember { mutableStateOf(false) }
                var toExpanded by remember { mutableStateOf(false) }
                val fromLabel = SystemPrompts.languages.find { it.code == uiState.translatorFrom }?.label ?: "English"
                val toLabel = SystemPrompts.languages.find { it.code == uiState.translatorTo }?.label ?: "Spanish"
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ExposedDropdownMenuBox(
                        expanded = fromExpanded,
                        onExpandedChange = { fromExpanded = it },
                        modifier = Modifier.weight(1f),
                    ) {
                        OutlinedTextField(
                            value = fromLabel,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("من") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = fromExpanded) },
                            modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                        )
                        ExposedDropdownMenu(expanded = fromExpanded, onDismissRequest = { fromExpanded = false }) {
                            SystemPrompts.languages.forEach { lang ->
                                DropdownMenuItem(
                                    text = { Text(lang.label) },
                                    onClick = { viewModel.setTranslatorFrom(lang.code); fromExpanded = false },
                                )
                            }
                        }
                    }
                    ExposedDropdownMenuBox(
                        expanded = toExpanded,
                        onExpandedChange = { toExpanded = it },
                        modifier = Modifier.weight(1f),
                    ) {
                        OutlinedTextField(
                            value = toLabel,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("إلى") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = toExpanded) },
                            modifier = Modifier.fillMaxWidth().menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
                        )
                        ExposedDropdownMenu(expanded = toExpanded, onDismissRequest = { toExpanded = false }) {
                            SystemPrompts.languages.forEach { lang ->
                                DropdownMenuItem(
                                    text = { Text(lang.label) },
                                    onClick = { viewModel.setTranslatorTo(lang.code); toExpanded = false },
                                )
                            }
                        }
                    }
                }
            }
            if (uiState.systemPromptKey == "custom") {
                OutlinedTextField(value = customPrompt, onValueChange = { customPrompt = it; viewModel.setCustomSystemPrompt(it) }, label = { Text("تعليمات نظام مخصصة") }, modifier = Modifier.fillMaxWidth(), minLines = 3, maxLines = 6)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("تلميحات معادلات LaTeX")
                    Text("اطلب من النموذج استخدام صيغة \$...\$ لكتابة المعادلات الرياضية", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(checked = uiState.mathLatexHints, onCheckedChange = { viewModel.setMathLatexHints(it) })
            }

            HorizontalDivider()

            // === SECURITY ===
            SectionHeader("الأمان")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("قفل المقاييس الحيوية")
                Switch(
                    checked = uiState.biometricLock,
                    onCheckedChange = { viewModel.setBiometricLock(it) }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("القفل التلقائي عند مغادرة التطبيق")
                Switch(
                    checked = uiState.biometricLock && uiState.autoLockOnBackground,
                    enabled = uiState.biometricLock,
                    onCheckedChange = { viewModel.setAutoLockOnBackground(it) }
                )
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("الحماية من لقطات الشاشة")
                Switch(
                    checked = uiState.screenshotProtectionEnabled,
                    onCheckedChange = { viewModel.setScreenshotProtectionEnabled(it) }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("الحماية من النقرات المخادعة")
                Switch(
                    checked = uiState.tapjackingProtectionEnabled,
                    onCheckedChange = { viewModel.setTapjackingProtectionEnabled(it) }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("حماية البيانات في خدمات إمكانية الوصول")
                Switch(
                    checked = uiState.sensitiveDataAccessibilityEnabled,
                    onCheckedChange = { viewModel.setSensitiveDataAccessibilityEnabled(it) }
                )
            }
            Text(
                "Applies on Android 16+ to mark chat content as sensitive for accessibility.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("الواجهة الخلفية للتخزين الآمن")
                Text(uiState.secureStorageBackend)
            }

            // === DATA ===
            SectionHeader("إدارة البيانات")
            Button(onClick = { exportLauncher.launch("offlinellm_export.json") }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.Upload, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
                Text("تصدير المحادثات بصيغة JSON")
            }
            Button(onClick = { importChatsLauncher.launch(arrayOf("application/json")) }, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
                Text("استيراد المحادثات من JSON")
            }
            Button(onClick = { showClearDialog = true }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) {
                Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
                Text("حذف جميع المحادثات")
            }

            HorizontalDivider()

            // === ABOUT & HELP ===
            Button(onClick = onNavigateToHelp, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors()) {
                Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
                Text("المساعدة ودليل النماذج")
            }
            Button(onClick = onNavigateToAbout, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.outlinedButtonColors()) {
                Icon(Icons.Filled.Info, contentDescription = null, modifier = Modifier.padding(end = 8.dp))
                Text("حول التطبيق Vanta AI")
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    // Model import loading dialog
    if (uiState.isImportingModel) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text("استيراد النموذج") },
            text = {
                Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    CircularProgressIndicator(modifier = Modifier.size(48.dp))
                    Text("جارٍ نسخ ملف النموذج والتحقق منه…\nقد تستغرق العملية بعض الوقت للملفات الكبيرة.", style = MaterialTheme.typography.bodyMedium)
                }
            },
            confirmButton = {},
        )
    }

    // Clear all dialog
    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false; clearConfirmText = "" },
            title = { Text("حذف جميع المحادثات") },
            text = {
                Column {
                    Text("سيؤدي هذا إلى حذف جميع المحادثات والرسائل نهائياً، ولا يمكن التراجع عن ذلك.")
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("اكتب DELETE للتأكيد:")
                    OutlinedTextField(value = clearConfirmText, onValueChange = { clearConfirmText = it }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = { viewModel.clearAllChats(); showClearDialog = false; clearConfirmText = "" }, enabled = clearConfirmText == "DELETE") {
                    Text("تأكيد", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false; clearConfirmText = "" }) { Text("إلغاء") }
            }
        )
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(text = title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
}

@Composable
private fun MonochromeAccentsToggle(checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text("ألوان أحادية")
            Text("استخدم لوناً واحداً للعناصر الأساسية والثانوية والثالثية", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun ParamSlider(
    label: String,
    description: String,
    value: Float,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
    valueRange: ClosedFloatingPointRange<Float>,
    steps: Int,
) {
    Column {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Slider(
            value = value,
            onValueChange = onValueChange,
            onValueChangeFinished = onValueChangeFinished,
            valueRange = valueRange,
            steps = steps,
        )
    }
}
