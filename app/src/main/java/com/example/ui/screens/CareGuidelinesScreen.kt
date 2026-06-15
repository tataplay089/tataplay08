package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

data class GuidelineItem(
    val id: String,
    val symptom: String,
    val riskLevel: String, // "CRITICAL", "WARNING", "ADVICE"
    val description: String,
    val steps: List<String>,
    val professionalAdvice: String,
    val timelinePriority: String // "24 HOURS", "1 WEEK", "1 MONTH"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CareGuidelinesScreen(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var expandedGuidelineId by remember { mutableStateOf<String?>(null) }
    var selectedFilterLevel by remember { mutableStateOf("ALL") }

    val guidelines = listOf(
        GuidelineItem(
            id = "g_hemorrhage",
            symptom = "เลือดออกชุ่มแผ่นอนามัยใน 1 ชั่วโมง (ตกเลือดหลังคลอด)",
            riskLevel = "CRITICAL",
            timelinePriority = "24 HOURS (วิกฤตที่สุด)",
            description = "การเสียเลือดเฉียบพลันหลังคลอด (Postpartum Hemorrhage) อาจเป็นอันตรายรุนแรงถึงแก่ชีวิตได้ หากพบในสัปดาห์แรกห้ามรอสังเกตอาการเด็ดขาด",
            steps = listOf(
                "1. ให้นอนราบ หนุนสะโพกให้สูงขึ้นเล็กน้อยเพื่อประคองระดับการดันเลือดเลี้ยงสมอง",
                "2. คลึงมดลูกเบาๆ ผ่านหน้าท้องส่วนล่างเพื่อให้มดลูกหดรัดตัวบีบปิดหลอดเลือดที่เปิดอยู่",
                "3. แปะแผ่นอนามัยแผ่นใหม่เพื่อจับเวลาประเมินปริมาณ และห้ามใช้ผ้าก๊อซอุดช่องคลอดเด็ดขาด",
                "4. ให้ญาติรีบโทรเรียกรถพยาบาลฉุกเฉินความช่วยเหลือด่วน"
            ),
            professionalAdvice = "แนะนำเรียกรถพยาบาลฉุกเฉิน 1669 ทันที หลีกเลี่ยงภาวะช็อกจากสภาวะเสียเลือดเร็ว"
        ),
        GuidelineItem(
            id = "g_preeclampsia",
            symptom = "ปวดศีรษะรุนแรง ตาพร่ามัว จุกแน่นใต้ลิ้นปี่ (ความดันเป็นพิษ)",
            riskLevel = "CRITICAL",
            timelinePriority = "1 WEEK",
            description = "ภาวะครรภ์เป็นพิษระยะหลังคลอด (Postpartum Preeclampsia) สามารถเกิดขึ้นได้จนถึงสัปดาห์ที่ 6 หลังการคลอดบุตร",
            steps = listOf(
                "1. อยู่ในความสงบ นอนพักลดการกระตุ้นของแสงและเสียงป้องกันสิ่งเร้าอาการชัก",
                "2. ตรวจสอบเครื่องวัดความดันที่บ้าน (หากความดัน SYS เกิน 140 mmHg ถือเป็นสัญญาณอันตราย)",
                "3. ห้ามซื้อยาพาราเซตามอลหรือยาแก้อาการปวดอื่นๆ ทานแก้ปวดศีรษะเองโดยไม่วัดความดันก่อน"
            ),
            professionalAdvice = "หากพบอาการปวดศีรษะตาพร่ามัวร่วมกับความดันตัวบน (SYS) เกิน 150/100 mmHg ต้องไปห้องฉุกเฉินทันทีเพื่อป้องกันภาวะชักและสมองขาดเลือด"
        ),
        GuidelineItem(
            id = "g_uterine_infection",
            symptom = "ไข้สูง หนาวสั่น น้ำคาวปลามีกลิ่นเหม็นเน่าชัดเจน (โพรงมดลูกอักเสบ)",
            riskLevel = "CRITICAL",
            timelinePriority = "1 WEEK",
            description = "อาการติดเชื้อในอุ้งเชิงกรานหรือเยื่อบุโพรงมดลูกอักเสบ มักเกิดจากแบคทีเรียแทรกแซงแผลรอยต่อในมดลูก",
            steps = listOf(
                "1. วัดอุณหภูมิกายด้วยเทอร์โมมิเตอร์ทางรักแร้หรือปากทุก 4 ชั่วโมง",
                "2. ตรวจสอบปริมาณ สี และกลิ่นของน้ำคาวปลาที่แผ่นอนามัย",
                "3. ดื่มน้ำอุ่นในปริมาณมาก และไม่สวนล้างช่องคลอดใดๆ ทั้งสิ้น"
            ),
            professionalAdvice = "ควรเข้าพบสูตินรีแพทย์ประจำโรงพยาบาลคลอดเพื่อทำการอัลตราซาวด์โพรงมดลูก และอาจจำเป็นต้องรับประทานยาปฏิชีวนะตามแพทย์สั่งจำเพาะ"
        ),
        GuidelineItem(
            id = "g_wound_dehiscence",
            symptom = "แผลผ่าตัด/แผลฝีเย็บ บวม แดงร้อน มีหนองไหล หรือรอยเย็บแยกออก",
            riskLevel = "WARNING",
            timelinePriority = "1 WEEK",
            description = "การแยกตัวหรือการติดเชื้อของแผลเย็บภายนอก ทำให้เกิดแผลเปิดและกล้ามเนื้อสมานช้าลง",
            steps = listOf(
                "1. ซับแผลให้แห้งด้วยผ้าก๊อซฆ่าเชื้อหลังชำระล้างน้ำสะอาด ห้ามใช้แอลกอฮอล์ราดบนหน้าแผลผิวหนังสดโดยตรง",
                "2. พยายามสวมเสื้อผ้าและกางเกงที่หลวมใส่สบายห่างเหินความอับชื้น",
                "3. หากรู้สึกปวดตึงแผลมาก ให้ประคบเย็นชั่วคราวและหลีกเลี่ยงการเคลื่อนไหวฉีกตัวก้าวกว้าง"
            ),
            professionalAdvice = "ให้เข้าคลินิกผ่าตัดหรือแผนกผู้ป่วยนอกเพื่อรับการประเมินลักษณะด้ายร้อยแผล ห้ามดึงปลายด้ายเย็บหลุดออกด้วยตนเองเด็ดขาด"
        ),
        GuidelineItem(
            id = "g_mastitis",
            symptom = "เต้านมบวมแดง จุดร้อนจัด เป็นก้อนหน่วง แข็ง มีไข้หนาวสั่น (เต้านมอักเสบ)",
            riskLevel = "WARNING",
            timelinePriority = "1 MONTH",
            description = "ภาวะท่อน้ำนมอุดตันเฉียบพลันจนนำไปสู่ภาวะเต้านมอักเสบติดเชื้อแบคทีเรีย (Mastitis)",
            steps = listOf(
                "1. คลึงนวดเต้าอุ่นบ่อยๆ และพยายามให้ลูกรักเข้าดูดเต้าประคบเร่งระบายน้ำนมแม้จะรู้สึกเจ็บปวด",
                "2. ใช้ท่าป้อนนมที่คางเด็กสัมผัสขนานกับจุดที่เป็นก้อนอุดตันเพื่อระบายข้อขัดข้องได้ไวที่สุด",
                "3. ทานยาลดไข้/แก้ปวดพาราเซตามอลประคับประคอง"
            ),
            professionalAdvice = "หากแผลแดงบวมลุกลาม ผิวเต้าแววตึง และไข้ไม่ลดลงใน 24 ชั่วโมง ควรรีบไปโรงพยาบาลเพื่อตรวจรักษาอย่างทันท่วงที แพทย์อาจพิจารณายาแคปซูลแก้อักเสบที่ปลอดภัยระหว่างให้นมบุตร"
        ),
        GuidelineItem(
            id = "g_postpartum_blues",
            symptom = "ร้องไห้หนัก คิดฟุ้งซ่าน รู้สึกผิด อ่อนล้าจนไม่อยากสัมผัสลูกรัก (หม่นหมองในหนึ่งเดือน)",
            riskLevel = "ADVICE",
            timelinePriority = "1 MONTH",
            description = "การฟื้นตัวระดับสภาวะจิตหลังคลอด มีความสำคัญเท่าเทียมกับสุขภาพกายภายนอก",
            steps = listOf(
                "1. ยอมรับว่าอาการแปรปรวนนี้เกิดขึ้นจากฮอร์โมนที่ดิ่งลงอย่างรวดเร็วหลังการคลอด คุณแม่ไม่ได้ทำหน้าที่บกพร่องแต่อย่างใด",
                "2. พูดคุยระบายความในใจกับสามี ครอบครัว หรือเพื่อนสนิทที่คุณแม่ไว้ใจ",
                "3. จัดเวลาปลีกตัวหลับนอนพักผ่อนอย่างน้อย 2-3 ชั่วโมงติดต่อกัน และส่งมอบภาระการประคองให้ญาติชั่วคราว"
            ),
            professionalAdvice = "หากสภาพสังคมบีบคั้น หรืออารมณ์ดิ่งหม่นหมองนานกระวนกระวายใจเกิน 2 สัปดาห์ แนะนำโทรปรึกษาผู้เชี่ยวชาญกรมสุขภาพจิต โทร 1323 ตลอด 24 ชั่วโมง"
        )
    )

    val filteredGuidelines = remember(selectedFilterLevel) {
        if (selectedFilterLevel == "ALL") guidelines 
        else guidelines.filter { it.riskLevel == selectedFilterLevel }
    }

    Box(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(modifier = Modifier.fillMaxSize()) {
            
            // Header Hero Area with deep coral/peach visual comfort
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(PastelPeach80.copy(alpha = 0.4f), Color.Transparent)
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Column {
                    Text(
                        text = "คู่มือประเมินและปฐมพยาบาลแรกเห็น",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "แผนรับมือทันท่วงทีเมื่อพบลักษณะทางคลิกนิกที่ผิดปกติของตนเอง",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                    )
                }
            }

            // Quick Call Alert Banner (MANDATORY standard triage)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
                    .clickable {
                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:1669"))
                        context.startActivity(intent)
                    }
                    .testTag("emergency_call_card"),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = PastelPeach40)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Call, contentDescription = "โทรฉุกเฉิน", tint = Color.White)
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "สายด่วนเจ็บป่วยฉุกเฉินระดับประเทศ (สพฉ.)",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "โทร 1669 ตลอด 24 ชั่วโมง เมื่อมีอาการวิกฤตเฉียบพลัน",
                            color = Color.White.copy(alpha = 0.85f),
                            fontSize = 11.sp
                        )
                    }
                    Icon(Icons.Default.KeyboardArrowRight, contentDescription = null, tint = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Filtering selection bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val levels = listOf("ALL", "CRITICAL", "WARNING", "ADVICE")
                val levelLabels = listOf("อาการทั้งหมด", "ขั้นวิกฤต (สีแดง)", "ขั้นเฝ้าระวัง (สีส้ม)", "แนะนำทั่วไป")
                
                levels.forEachIndexed { index, level ->
                    val isSelected = selectedFilterLevel == level
                    val color = when (level) {
                        "CRITICAL" -> PastelPeach40
                        "WARNING" -> Color(0xFFF57C00)
                        "ADVICE" -> HealingMint40
                        else -> MaterialTheme.colorScheme.primary
                    }
                    
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(
                                if (isSelected) color.copy(alpha = 0.15f) 
                                else MaterialTheme.colorScheme.surface
                            )
                            .border(
                                width = 1.dp,
                                color = if (isSelected) color else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(8.dp)
                            )
                            .clickable { selectedFilterLevel = level }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = levelLabels[index],
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) color else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Guidelines items scroll listing
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 90.dp)
            ) {
                items(filteredGuidelines, key = { it.id }) { item ->
                    val isExpanded = expandedGuidelineId == item.id
                    GuidelineRowItem(
                        item = item,
                        isExpanded = isExpanded,
                        onClick = {
                            expandedGuidelineId = if (isExpanded) null else item.id
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun GuidelineRowItem(
    item: GuidelineItem,
    isExpanded: Boolean,
    onClick: () -> Unit
) {
    val borderColor = when (item.riskLevel) {
        "CRITICAL" -> PastelPeach40
        "WARNING" -> Color(0xFFFFB74D)
        else -> HealingMint40
    }
    
    val tagLabel = when (item.riskLevel) {
        "CRITICAL" -> "อันตรายสูงสุด (Critical Red)"
        "WARNING" -> "เฝ้าระวังตัว (Warning Orange)"
        else -> "คำแนะนำ (Standard Yellow)"
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("guideline_card_${item.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header summary row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(borderColor)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = tagLabel,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = borderColor
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(PastelBlueLight)
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "ระยะ ${item.timelinePriority}",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = PastelBlue40
                        )
                    }
                }

                Icon(
                    imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Symptom Name
            Text(
                text = item.symptom,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Sub text
            Text(
                text = item.description,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                lineHeight = 18.sp
            )

            // Expanded Steps detailing
            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(modifier = Modifier.fillMaxWidth().testTag("guideline_expanded_content_${item.id}")) {
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Text(
                        text = "ขั้นตอนการปฐมพยาบาลเบื้องต้น (First Aid Flow):",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    item.steps.forEach { step ->
                        Text(
                            text = step,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                            lineHeight = 20.sp,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Pro Tip Box for clinical action
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(borderColor.copy(alpha = 0.1f))
                            .border(1.dp, borderColor.copy(alpha = 0.3f), RoundedCornerShape(8.dp))
                            .padding(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = borderColor,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "คำแนะนำโดยสูตินรีแพทย์ผู้เชี่ยวชาญ:",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = borderColor
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = item.professionalAdvice,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "ข้อมูลอ้างอิงจากคู่มือ: มาตรฐานกระทรวงสาธารณสุข ร่วมกับราชวิทยาลัยสูตินรีแพทย์แห่งประเทศไทย",
                        fontSize = 9.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                    )
                }
            }
        }
    }
}
