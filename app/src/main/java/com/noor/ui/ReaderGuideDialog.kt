package com.noor.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.noor.R
import com.noor.ui.theme.NoorColors

private data class GuideItem(
    val title: String,
    val description: String
)

private val READER_GUIDE_ITEMS = listOf(
    GuideItem(
        title = "تقليب الصفحات",
        description = "مرّر لليمين أو اليسار للانتقال إلى الصفحة التالية أو الرجوع للصفحة السابقة."
    ),
    GuideItem(
        title = "إظهار الأدوات وإخفاؤها",
        description = "اضغط مرة واحدة في منتصف الصفحة لإظهار أو إخفاء الشريطين العلوي والسفلي."
    ),
    GuideItem(
        title = "التكبير والتصغير",
        description = "استخدم أصبعين لتكبير الصفحة أو تصغيرها، أو اضغط مرتين للتكبير السريع والعودة للحجم الطبيعي."
    ),
    GuideItem(
        title = "الانتقال السريع",
        description = "اسحب الشريط السفلي للتنقل السريع بين صفحات المصحف مع عرض نسبة الإنجاز."
    ),
    GuideItem(
        title = "الإشارات المرجعية",
        description = "اضغط على أيقونة النجمة في الشريط العلوي لحفظ الصفحة، ويمكنك الرجوع إليها من تبويب «العلامات» في الشاشة الرئيسية."
    ),
    GuideItem(
        title = "تنبيهات الاهتزاز",
        description = "اهتزاز واحد خفيف عند نهاية الربع، ومرتان عند نهاية الحزب، وثلاث مرات عند نهاية الجزء."
    )
)

@Composable
fun ReaderGuideDialog(onDismiss: () -> Unit) {
    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            shape = RoundedCornerShape(24.dp),
            color = NoorColors.ToolbarDark,
            border = BorderStroke(1.dp, NoorColors.Gold.copy(alpha = 0.28f)),
            tonalElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 22.dp, vertical = 26.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .border(2.dp, NoorColors.Gold.copy(alpha = 0.65f), CircleShape)
                        .padding(3.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_noor_launcher),
                        contentDescription = stringResource(id = R.string.app_name),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "دليل استخدام القارئ",
                    color = NoorColors.TitleDark,
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(18.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(NoorColors.HeaderBgDark)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    READER_GUIDE_ITEMS.forEach { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(NoorColors.Gold.copy(alpha = 0.16f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = NoorColors.Gold,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    color = NoorColors.Gold,
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = item.description,
                                    color = NoorColors.TitleDark,
                                    fontSize = 13.sp,
                                    lineHeight = 19.sp
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NoorColors.Gold,
                        contentColor = Color.Black
                    )
                ) {
                    Text(
                        text = "فهمت",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
