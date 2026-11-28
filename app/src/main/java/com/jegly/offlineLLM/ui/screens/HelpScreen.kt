package com.jegly.offlineLLM.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpScreen(
    onNavigateBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("المساعدة") },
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
            HelpSection(
                title = "الحصول على نموذج",
                content = "يحتاج Vanta AI إلى ملف نموذج بصيغة GGUF للعمل. اتبع الخطوات التالية:\n\n" +
                    "1. افتح موقع huggingface.co على هاتفك أو حاسوبك.\n" +
                    "2. ابحث عن نموذج مناسب، مثل Qwen أو Gemma بصيغة GGUF.\n" +
                    "3. اختر ملفاً ينتهي بالامتداد .gguf، ويفضّل Q4_K_M لتحقيق توازن جيد بين الجودة والسرعة.\n" +
                    "4. نزّل الملف إلى جهازك.\n" +
                    "5. افتح Vanta AI ثم انتقل إلى الإعدادات واختر استيراد نموذج GGUF.\n" +
                    "6. حدّد الملف الذي نزّلته."
            )

            HelpSection(
                title = "النماذج الموصى بها",
                content = "للأجهزة ذات ذاكرة 4GB:\n" +
                    "• Gemma 3 270M (نحو 300MB) — سريع للمهام البسيطة.\n" +
                    "• Qwen3.5 0.8B (نحو 530MB) — توازن جيد.\n\n" +
                    "للأجهزة ذات ذاكرة 6–8GB:\n" +
                    "• Gemma 3 1B (نحو 750MB) — خيار مناسب.\n" +
                    "• Qwen3.5 4B (نحو 2.5GB) — جودة أعلى مع استهلاك أكبر للذاكرة.\n\n" +
                    "للأجهزة ذات ذاكرة 12GB أو أكثر: يمكن تجربة نماذج أكبر وفقاً لقدرات الجهاز."
            )

            HelpSection(
                title = "اختيار مستوى التكميم",
                content = "تتوفر نماذج GGUF بمستويات تكميم مختلفة:\n\n" +
                    "• Q4_K_M — توازن جيد بين الجودة والسرعة.\n" +
                    "• Q5_K_M — جودة أعلى قليلاً مع استهلاك ووقت أكبر.\n" +
                    "• Q8_0 — جودة قريبة من الأصلية ويحتاج إلى ذاكرة أكبر.\n" +
                    "• Q2_K — حجم أصغر مقابل جودة أقل."
            )

            HelpSection(
                title = "نصائح لتحسين الأداء",
                content = "• أغلق التطبيقات الأخرى لتوفير الذاكرة قبل بدء المحادثة.\n" +
                    "• استخدم حجم سياق أصغر، مثل 2048، إذا كانت الذاكرة محدودة.\n" +
                    "• درجة حرارة منخفضة (0.3–0.5) تعطي إجابات أكثر تركيزاً.\n" +
                    "• درجة حرارة مرتفعة (0.8–1.0) تعطي إجابات أكثر تنوعاً.\n" +
                    "• إذا كانت الاستجابة بطيئة، جرّب نموذجاً أصغر."
            )

            HelpSection(
                title = "الخصوصية والاتصال",
                content = "تعمل معالجة النموذج محلياً على جهازك. لا يتم إرسال محادثاتك إلى خادم عند استخدام النموذج المحلي. وعند طلب البحث صراحةً بكتابة (ابحث عن)، يتصل التطبيق بالإنترنت لجلب نتائج البحث فقط."
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun HelpSection(title: String, content: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = content,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
