package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.RecoveryLog
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.MoodWarningStatus
import com.example.ui.viewmodel.PhysiologicalWarningStatus

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecoveryTrackerScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val logs by viewModel.recoveryLogs.collectAsState()
    val currentProfile by viewModel.profile.collectAsState()
    
    var showForm by remember { mutableStateOf(false) }

    // Vital signs form states
    var systolicInput by remember { mutableStateOf("") }
    var diastolicInput by remember { mutableStateOf("") }
    var tempInput by remember { mutableStateOf("") }
    var pulseInput by remember { mutableStateOf("") }
    var moodScore by remember { mutableStateOf(3) } // 1 to 5
    var painScore by remember { mutableStateOf(1) } // 1 to 5
    
    val breastfeedingOptions = listOf("ปกติ", "ติดขัด/เจ็บหัวนม", "ต้องการผู้เชี่ยวชาญ", "ไม่ได้ป้อนนมแม่")
    var selectedBreastfeeding by remember { mutableStateOf(breastfeedingOptions[0]) }
    var notesInput by remember { mutableStateOf("") }

    val moodAlert = viewModel.getMoodHealthAlert()
    val bodyAlert = viewModel.getPhysiologicalAlert()

    Box(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(modifier = Modifier.fillMaxSize()) {
            
            // Header Hero Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(HealingMint80.copy(alpha = 0.4f), Color.Transparent)
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "ระบบติดตามการฟื้นตัว",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "ความพร้อมของร่างกายคุณแม่หลังคลอด วันที่ ${currentProfile.daysPostpartum}",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                        )
                    }
                    
                    // Trigger add log button
                    FilledTonalButton(
                        onClick = { showForm = !showForm },
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = if (showForm) PastelPeach80 else HealingMint80,
                            contentColor = if (showForm) PastelPeach40 else HealingMint40
                        ),
                        modifier = Modifier.testTag("toggle_log_form_btn")
                    ) {
                        Icon(
                            imageVector = if (showForm) Icons.Default.Close else Icons.Default.Add,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (showForm) "ปิดบันทึก" else "ลงบันทึก")
                    }
                }
            }

            // Warnings Box Area based on clinical conditions
            ClinicalWarningPanel(moodAlert = moodAlert, bodyAlert = bodyAlert)

            // Scrollable Content
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 90.dp)
            ) {
                // Form Section (Animated)
                item {
                    AnimatedVisibility(
                        visible = showForm,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, HealingMint80, RoundedCornerShape(16.dp))
                                .testTag("record_form_card"),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp)
                            ) {
                                Text(
                                    text = "บันทึกข้อมูลสุขภาพวันนี้",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = HealingMint40
                                )
                                Spacer(modifier = Modifier.height(14.dp))

                                // Blood pressure inputs
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    OutlinedTextField(
                                        value = systolicInput,
                                        onValueChange = { systolicInput = it },
                                        label = { Text("ความดันตัวบน (SYS)") },
                                        placeholder = { Text("เช่น 120") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(1f).testTag("sys_input_field"),
                                        singleLine = true
                                    )
                                    OutlinedTextField(
                                        value = diastolicInput,
                                        onValueChange = { diastolicInput = it },
                                        label = { Text("ความดันตัวล่าง (DIA)") },
                                        placeholder = { Text("เช่น 80") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(1f).testTag("dia_input_field"),
                                        singleLine = true
                                    )
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // Temp & Pulse inputs
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    OutlinedTextField(
                                        value = tempInput,
                                        onValueChange = { tempInput = it },
                                        label = { Text("อุณหภูมิกาย (°C)") },
                                        placeholder = { Text("เช่น 36.7") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        modifier = Modifier.weight(1f).testTag("temp_input_field"),
                                        singleLine = true
                                    )
                                    OutlinedTextField(
                                        value = pulseInput,
                                        onValueChange = { pulseInput = it },
                                        label = { Text("ชีพจร (ครั้ง/นาที)") },
                                        placeholder = { Text("เช่น 72") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        modifier = Modifier.weight(1f).testTag("pulse_input_field"),
                                        singleLine = true
                                    )
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                // Mood Slider with emojis for postpartum blues checkup
                                Text(
                                    text = "สภาพอารมณ์จิตใจวันนี้ (ป้องกันซึมเศร้าหลังคลอด):",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val emojis = listOf("😢", "😟", "😐", "🙂", "😊")
                                    val labels = listOf("หม่นหมองมาก", "เครียด/กังวล", "ทรงตัวปกติ", "ยิ้มได้", "มีความสุขมาก")
                                    
                                    Column(modifier = Modifier.weight(1f)) {
                                        Slider(
                                            value = moodScore.toFloat(),
                                            onValueChange = { moodScore = it.toInt() },
                                            valueRange = 1f..5f,
                                            steps = 3,
                                            modifier = Modifier.testTag("mood_slider")
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text("อารมณ์ดิ่ง", fontSize = 10.sp, color = PastelPeach40)
                                            Text("แจ่มใสดี", fontSize = 10.sp, color = HealingMint40)
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(emojis[moodScore - 1], fontSize = 28.sp)
                                        Text(labels[moodScore - 1], fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                // Pain Score Slider for wounds
                                Text(
                                    text = "คะแนนความเจ็บปวดบาดแผลผ่าคลอด/แผลฝีเย็บ:",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Slider(
                                        value = painScore.toFloat(),
                                        onValueChange = { painScore = it.toInt() },
                                        valueRange = 1f..5f,
                                        steps = 3,
                                        modifier = Modifier.weight(1f).testTag("pain_slider")
                                    )
                                    Spacer(modifier = Modifier.width(16.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(CircleShape)
                                            .background(
                                                when (painScore) {
                                                    1 -> HealingMint80
                                                    2, 3 -> PastelBlue80
                                                    else -> PastelPeach80
                                                }
                                            ),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = painScore.toString(),
                                            fontWeight = FontWeight.Bold,
                                            color = when (painScore) {
                                                1 -> HealingMint40
                                                2, 3 -> PastelBlue40
                                                else -> PastelPeach40
                                            }
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                // Breastfeeding status dropdown/selector
                                Text(
                                    text = "สภาวะการให้น้ำนมบุตร:",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    breastfeedingOptions.forEach { option ->
                                        val isSelected = selectedBreastfeeding == option
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(
                                                    if (isSelected) PastelBlue80 
                                                    else MaterialTheme.colorScheme.background
                                                )
                                                .border(
                                                    width = 1.dp,
                                                    color = if (isSelected) PastelBlue40 
                                                            else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                                                    shape = RoundedCornerShape(8.dp)
                                                )
                                                .clickable { selectedBreastfeeding = option }
                                                .padding(vertical = 10.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = option,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) PastelBlue40 else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                // General notes
                                OutlinedTextField(
                                    value = notesInput,
                                    onValueChange = { notesInput = it },
                                    label = { Text("บันทึกอาการทางร่างกาย/อาการอื่นๆ เพิ่มเติม") },
                                    modifier = Modifier.fillMaxWidth().testTag("notes_input_field"),
                                    maxLines = 3
                                )

                                Spacer(modifier = Modifier.height(20.dp))

                                // Save button
                                Button(
                                    onClick = {
                                        val sys = systolicInput.toIntOrNull()
                                        val dia = diastolicInput.toIntOrNull()
                                        val temp = tempInput.toFloatOrNull()
                                        val pulse = pulseInput.toIntOrNull()

                                        viewModel.saveLog(
                                            systolic = sys,
                                            diastolic = dia,
                                            temperature = temp,
                                            pulse = pulse,
                                            moodScore = moodScore,
                                            bodyPainScore = painScore,
                                            breastfeedingStatus = selectedBreastfeeding,
                                            symptomNotes = notesInput
                                        )

                                        // Reset inputs and collapse form
                                        systolicInput = ""
                                        diastolicInput = ""
                                        tempInput = ""
                                        pulseInput = ""
                                        moodScore = 3
                                        painScore = 1
                                        selectedBreastfeeding = breastfeedingOptions[0]
                                        notesInput = ""
                                        showForm = false
                                    },
                                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_log_btn"),
                                    colors = ButtonDefaults.buttonColors(containerColor = HealingMint40)
                                ) {
                                    Text("บันทึกข้อมูลวันนี้แบบปลอดภัย", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                }
                            }
                        }
                    }
                }

                // Health Progress Summary Visualizer
                item {
                    VitalsProgressDonut(logs = logs)
                }

                // Logs History Title
                item {
                    Text(
                        text = "ประวัติบันทึกสุขภาพหลังคลอดของคุณแม่",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                // List of past log items
                if (logs.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(32.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Default.FavoriteBorder,
                                        contentDescription = null,
                                        tint = PastelPeach40.copy(alpha = 0.4f),
                                        modifier = Modifier.size(48.dp)
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = "ยังไม่มีบันทึกสุขภาพวันนี้\nเริ่มลงข้อมูลเพื่อความปลอดภัยและติดตามการฟื้นตัว",
                                        textAlign = TextAlign.Center,
                                        fontSize = 13.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                    )
                                }
                            }
                        }
                    }
                } else {
                    items(logs, key = { it.id }) { log ->
                        LogHistoryCard(log = log, onDelete = { viewModel.deleteLog(log.id) })
                    }
                }
            }
        }
    }
}

// Warning panel matching clinical symptoms
@Composable
fun ClinicalWarningPanel(
    moodAlert: MoodWarningStatus,
    bodyAlert: PhysiologicalWarningStatus
) {
    if (moodAlert == MoodWarningStatus.NORMAL && bodyAlert == PhysiologicalWarningStatus.NORMAL) return

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Mental Warning (Postpartum blues)
        if (moodAlert != MoodWarningStatus.NORMAL) {
            val isSevere = moodAlert == MoodWarningStatus.DEPRESSION_RISK
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSevere) Color(0xFFFEEBEE) else Color(0xFFFFF3E0)
                )
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                    Icon(
                        imageVector = Icons.Default.Favorite,
                        contentDescription = "คำเตือนสุขภาพจิต",
                        tint = if (isSevere) PastelPeach40 else Color(0xFFFFB74D),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = if (isSevere) "แจ้งเตือน: เสี่ยงภาวะซึมเศร้าหลังคลอด (PPD)" else "คำแนะนำ: พบภาวะเครียดกังวล/เหนื่อยล้าอารมณ์ดิ่ง",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (isSevere) Color(0xFFC62828) else Color(0xFFE65100)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (isSevere) "คะแนนอารมณ์เฉลี่ยสามวันหลังลดลงผิดปกติอย่างมาก คุณแม่ไม่ได้อยู่ตัวคนเดียวนะคะ โปรดแจ้งสามี/ญาติ หรือติดต่อสายด่วนกระทรวงสาธารณสุข 1323 หรือพิจารณาพบจิตแพทย์" 
                                   else "ภาวะ Baby Blues เกิดเขึ้นได้บ่อยใน 1-2 สัปดาห์แรก แนะนำให้พักผ่อนนอนหลับร่วมกับการประสานความช่วยเหลือจากผู้ใกล้ชิดเพื่อลดภาระงานเลี้ยงดูทารก",
                            fontSize = 11.sp,
                            color = if (isSevere) Color(0xFFE53935) else Color(0xFFF57C00),
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }

        // Body Warning (Fever or High blood pressure)
        if (bodyAlert != PhysiologicalWarningStatus.NORMAL) {
            val isSevere = bodyAlert == PhysiologicalWarningStatus.CRITICAL_EMERGENCY || 
                           bodyAlert == PhysiologicalWarningStatus.HIGH_BLOOD_PRESSURE
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSevere) Color(0xFFFFF0F2) else Color(0xFFFFF9E6)
                )
            ) {
                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.Top) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "เตือนสัญญาณชีพ",
                        tint = if (isSevere) PastelPeach40 else Color(0xFFFBC02D),
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = when(bodyAlert) {
                                PhysiologicalWarningStatus.CRITICAL_EMERGENCY -> "ฉุกเฉิน: พบไข้ร่วมกับความดันโลหิตสูงหลังคลอด"
                                PhysiologicalWarningStatus.HIGH_BLOOD_PRESSURE -> "ระวัง: ความดันโลหิตสูงอย่างต่อเนื่อง (SYS >= 140)"
                                PhysiologicalWarningStatus.FEVER_DETECTED -> "เฝ้าระวัง: อุณหภูมิกายสูงผิดปกติ (Fever >= 37.5°C)"
                                else -> ""
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = if (isSevere) Color(0xFFC62828) else Color(0xFF7F4E00)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = when(bodyAlert) {
                                PhysiologicalWarningStatus.CRITICAL_EMERGENCY -> "เสี่ยงต่อภาวะครรภ์เป็นพิษระยะหลังคลอดร่วมกับการติดเชื้อเร่งด่วน ห้ามรอสังเกตอาการเด็ดขาด โปรดนำคุณแม่ส่งห้องฉุกเฉินทันทีเพื่อป้องกันภาวะชัก"
                                PhysiologicalWarningStatus.HIGH_BLOOD_PRESSURE -> "ความดันโลหิตสูงหลังคลอดต้องการการตรวจสอบเพื่อคัดกรองภาวะหลอดเลือดสมองโป่งพองหรือภาวะหัวใจเต้นผิดจังหวะ งดอาหารเค็ม ดื่มน้ำอุ่น และรายงานแพทย์โดยตรง"
                                PhysiologicalWarningStatus.FEVER_DETECTED -> "อาจเกิดการอักเสบติดเชื้อในโพรงมดลูก หรือแผลผ่าตัด/แผลฝีเย็บอักเสบ ให้สังเกตน้ำคาวปลาว่ามีกลิ่นเหม็นเน่าหรือออกปนลิ่มเลือดสดหรือไม่ หากไข้ไม่ลดลงใน 24 ชั่วโมงพึงไปแกพบสูตินรีแพทย์"
                                else -> ""
                            },
                            fontSize = 11.sp,
                            color = if (isSevere) Color(0xFFD32F2F) else Color(0xFF9E6500),
                            lineHeight = 16.sp
                        )
                    }
                }
            }
        }
    }
}

// Beautiful Health Recovery Status Gauge Circular Ring
@Composable
fun VitalsProgressDonut(logs: List<RecoveryLog>) {
    val averageProgress = remember(logs) {
        if (logs.isEmpty()) 100 else logs.map { it.recoveryProgress }.average().toInt()
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Circle canvas drawing progress circle
            Box(
                modifier = Modifier.size(90.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 8.dp.toPx()
                    // Background slate gray track
                    drawCircle(
                        color = SafeGreyLight,
                        style = Stroke(width = strokeWidth)
                    )
                    // Active progression path
                    drawArc(
                        color = if (averageProgress >= 80) HealingMint40 else if (averageProgress >= 60) PastelBlue40 else PastelPeach40,
                        startAngle = -90f,
                        sweepAngle = (averageProgress / 100f) * 360f,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                    )
                }
                
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "$averageProgress%",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (averageProgress >= 80) HealingMint40 else if (averageProgress >= 60) PastelBlue40 else PastelPeach40
                    )
                    Text(
                        text = "ดัชนีฟื้นฟู",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }
            }

            Spacer(modifier = Modifier.width(20.dp))

            Column {
                Text(
                    text = if (averageProgress >= 85) "ร่างกายคุณแม่ฟื้นตัวได้ดีเลิศ" 
                           else if (averageProgress >= 65) "การฟื้นฟูอยู่ในเกณฑ์เฉลี่ยปกติ"
                           else "ร่างกายต้องการการเฝ้าระวังดูแลเพิ่มขึ้น",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (averageProgress >= 85) "สัญญาณชีพหลักและสภาวะจิตใจอยู่ในโซนสุขภาพดี ขอให้รักษาสุขภาพ พักผ่อน และให้นมลูกรักอย่างสม่ำเสมอค่ะ" 
                           else if (averageProgress >= 65) "อาจมีความเจ็บปวดบาดแผลหรือความอ่อนล้าเล็กน้อย พยายามนอนหลับช่วงที่ทารกพักผ่อนและดื่มน้ำอุ่นมากๆ เพื่อเสริมสร้างน้ำนม"
                           else "พบค่าความดัน อุณหภูมิ ร่างกายปวดหรืออารมณ์ตกขัดข้องบ่อย โปรดให้คู่ชีวิตช่วยเหลือ และปรึกษาเจ้าหน้าที่สาธารณสุขใกล้ตัว",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    lineHeight = 16.sp
                )
            }
        }
    }
}

// Log history items card
@Composable
fun LogHistoryCard(log: RecoveryLog, onDelete: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("log_history_card_${log.id}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Date & Delete action
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = "วันที่ลงเว็ต",
                        tint = PastelBlue40,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = log.dateString,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = PastelBlue40
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                if (log.recoveryProgress >= 80) HealingMint80
                                else if (log.recoveryProgress >= 60) PastelBlue80
                                else PastelPeach80
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "ดัชนี ${log.recoveryProgress}%",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (log.recoveryProgress >= 80) HealingMint40 else if (log.recoveryProgress >= 60) PastelBlue40 else PastelPeach40
                        )
                    }
                }

                IconButton(
                    onClick = onDelete, 
                    modifier = Modifier.size(32.dp).testTag("delete_log_btn_${log.id}")
                ) {
                    Icon(
                        Icons.Default.Delete, 
                        contentDescription = "ลบ", 
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Vitals row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Blood pressure box
                VitalsDataBadge(
                    icon = Icons.Default.Favorite,
                    title = "ความดัน (BP)",
                    value = if (log.systolic != null && log.diastolic != null) "${log.systolic}/${log.diastolic} mmHg" else "--/--"
                )
                // Temp
                VitalsDataBadge(
                    icon = Icons.Default.Info,
                    title = "ไข้ (Temp)",
                    value = if (log.temperature != null) "${log.temperature} °C" else "-- °C"
                )
                // Pulse
                VitalsDataBadge(
                    icon = Icons.Default.Refresh,
                    title = "ชีพจร (Pulse)",
                    value = if (log.pulse != null) "${log.pulse} bpm" else "-- bpm"
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Mood & pain status
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val moodLabels = listOf("😢 แย่มาก", "😟 เครียด", "😐 ทรงตัว", "🙂 ปลอดโปร่ง", "😊 สุขมาก")
                val painLabels = listOf("ไร้เจ็บ", "ปวดนิดหน่อย", "ปวดปานกลาง", "ปวดมาก", "ระบมสาหัส")
                
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(MaterialTheme.colorScheme.background)
                        .padding(8.dp)
                ) {
                    Column {
                        Text("สภาพจิตใจ", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                        Text(
                            text = if (log.moodScore in 1..5) moodLabels[log.moodScore - 1] else "อื่นๆ",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (log.moodScore <= 2) PastelPeach40 else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(MaterialTheme.colorScheme.background)
                        .padding(8.dp)
                ) {
                    Column {
                        Text("แผลเจ็บระบม", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                        Text(
                            text = if (log.bodyPainScore in 1..5) painLabels[log.bodyPainScore - 1] else "ปกติ",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (log.bodyPainScore >= 4) PastelPeach40 else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1.2f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(PastelBlueLight.copy(alpha = 0.7f))
                        .padding(8.dp)
                ) {
                    Column {
                        Text("การให้น้ำนม", fontSize = 9.sp, color = PastelBlue40)
                        Text(
                            text = log.breastfeedingStatus,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = PastelBlue40,
                            maxLines = 1
                        )
                    }
                }
            }

            if (log.symptomNotes.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.background)
                        .padding(10.dp)
                ) {
                    Text(
                        text = "บันทึกอาการ: ${log.symptomNotes}",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                    )
                }
            }
        }
    }
}

@Composable
fun RowScope.VitalsDataBadge(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    value: String
) {
    Box(
        modifier = Modifier
            .weight(1f)
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.background)
            .padding(8.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(10.dp), tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(4.dp))
                Text(title, fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(value, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}
