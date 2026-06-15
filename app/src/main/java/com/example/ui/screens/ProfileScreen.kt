package com.example.ui.screens

import android.app.DatePickerDialog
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
import com.example.data.content.KnowledgeItem
import com.example.data.content.PostpartumContent
import com.example.data.model.FavoriteKnowledge
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val currentProfile by viewModel.profile.collectAsState()
    val favorites by viewModel.favorites.collectAsState()
    val logs by viewModel.recoveryLogs.collectAsState()

    var isEditing by remember { mutableStateOf(false) }
    var motherNameInput by remember { mutableStateOf(currentProfile.motherName) }
    var babyNameInput by remember { mutableStateOf(currentProfile.babyName) }
    var birthDateInput by remember { mutableStateOf(currentProfile.birthDateString) }

    // Synchronize inputs on profile shift
    LaunchedEffect(currentProfile) {
        motherNameInput = currentProfile.motherName
        babyNameInput = currentProfile.babyName
        birthDateInput = currentProfile.birthDateString
    }

    Box(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(modifier = Modifier.fillMaxSize()) {
            
            // Header Hero with calming blue gradient
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(PastelBlue80.copy(alpha = 0.5f), Color.Transparent)
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 24.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Profile avatar placeholder with initial
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(PastelPeach80),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (currentProfile.motherName.isNotEmpty()) currentProfile.motherName.take(1) else "ม",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = PastelPeach40
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = currentProfile.motherName,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "คุณแม่ของ: ${currentProfile.babyName}",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 90.dp)
            ) {
                // Settings & edit card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth().testTag("profile_settings_card"),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "ข้อมูลส่วนบุคคล",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )

                                TextButton(
                                    onClick = { 
                                        if (isEditing) {
                                            // Handle Saving
                                            viewModel.saveUserProfile(
                                                motherName = motherNameInput,
                                                babyName = babyNameInput,
                                                birthDateString = birthDateInput
                                            )
                                        }
                                        isEditing = !isEditing
                                    },
                                    modifier = Modifier.testTag("edit_profile_btn")
                                ) {
                                    Icon(
                                        imageVector = if (isEditing) Icons.Default.Check else Icons.Default.Edit,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (isEditing) "บันทึกข้อมูล" else "แก้ไขข้อมูล")
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            if (isEditing) {
                                OutlinedTextField(
                                    value = motherNameInput,
                                    onValueChange = { motherNameInput = it },
                                    label = { Text("ชื่อคุณแม่") },
                                    modifier = Modifier.fillMaxWidth().testTag("mother_name_field"),
                                    singleLine = true
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                OutlinedTextField(
                                    value = babyNameInput,
                                    onValueChange = { babyNameInput = it },
                                    label = { Text("ชื่อลูกรัก") },
                                    modifier = Modifier.fillMaxWidth().testTag("baby_name_field"),
                                    singleLine = true
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                
                                // Beautiful DatePickerDialog launcher item
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(4.dp))
                                        .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), RoundedCornerShape(4.dp))
                                        .clickable {
                                            val calendar = Calendar.getInstance()
                                            val dateSetListener = DatePickerDialog.OnDateSetListener { _, year, month, dayOfMonth ->
                                                val cal = Calendar.getInstance()
                                                cal.set(Calendar.YEAR, year)
                                                cal.set(Calendar.MONTH, month)
                                                cal.set(Calendar.DAY_OF_MONTH, dayOfMonth)
                                                birthDateInput = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.time)
                                            }
                                            DatePickerDialog(
                                                context,
                                                dateSetListener,
                                                calendar.get(Calendar.YEAR),
                                                calendar.get(Calendar.MONTH),
                                                calendar.get(Calendar.DAY_OF_MONTH)
                                            ).show()
                                        }
                                        .padding(horizontal = 12.dp, vertical = 16.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text("วันที่คลอดบุตร / วันเกิดลูกรัก", fontSize = 11.sp, color = MaterialTheme.colorScheme.primary)
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = if (birthDateInput.isEmpty()) "แตะเพื่อเลือกวันที่คลอด" else birthDateInput,
                                                fontSize = 15.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                        Icon(Icons.Default.DateRange, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            } else {
                                ProfileDataItem(title = "ชื่อคุณแม่", value = currentProfile.motherName)
                                ProfileDataItem(title = "ชื่อน้องลูกรัก", value = currentProfile.babyName)
                                ProfileDataItem(
                                    title = "วันที่ผ่าคลอด / คลอดธรรมชาติ", 
                                    value = if (currentProfile.birthDateString.isEmpty()) "ไม่ได้บันทึก" else currentProfile.birthDateString
                                )
                                ProfileDataItem(
                                    title = "ระยะเวลาหลังคลอด (Days Postpartum)", 
                                    value = "${currentProfile.daysPostpartum} วัน (แนะนำแผนดูแลขนาน: ${viewModel.getSuggestedPhaseLabel()})"
                                )
                            }
                        }
                    }
                }

                // General Statistical summary index card
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "สรุปข้อมูลสุขภาพ",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MiniStatsBadge(title = "ลงบันทึกแล้ว", value = "${logs.size} ทริป", icon = Icons.Default.Check, modifier = Modifier.weight(1f))
                                val avgMood = if (logs.isNotEmpty()) logs.map { it.moodScore }.average() else 0.0
                                MiniStatsBadge(
                                    title = "สภาพอารมณ์เฉลี่ย", 
                                    value = if (logs.isNotEmpty()) String.format("%.1f/5", avgMood) else "ไม่มีข้อมูล", 
                                    icon = Icons.Default.Favorite, 
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // Title for Favorites Bookmarks Group
                item {
                    Text(
                        text = "บทความและวิดีโอที่คุณแม่บันทึกไว้ (${favorites.size})",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }

                // Render favorites
                if (favorites.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "คุณแม่ยังไม่มีบทความหรือคลิปที่ชื่นชอบ\nแตะรูปดาวในหมวดความรู้เพื่อบันทึกเก็บไว้ที่นี่",
                                    textAlign = TextAlign.Center,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                )
                            }
                        }
                    }
                } else {
                    items(favorites, key = { it.articleId }) { fav ->
                        val item = PostpartumContent.items.firstOrNull { it.id == fav.articleId }
                        if (item != null) {
                            FavoriteArticleItem(
                                item = item,
                                onClick = { viewModel.selectItem(item.id) },
                                onDelete = { viewModel.toggleFavorite(item.id) }
                            )
                        }
                    }
                }
                
                // Medical disclaimer footer for authority app validation
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(16.dp)
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Info, contentDescription = null, tint = PastelPeach40, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("คำแนะนำข้อกำหนดทางการแพทย์", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PastelPeach40)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "ข้อมูลและการวิเคราะห์สัญญาณชีพเบื้องต้นในแอปพลิเคชัน 'แม่พร้อม' นี้ถูกรวบรวมเพื่อส่งเสริมสุขภาวะการดูแลตนเองเชิงป้องกันของสตรีหลังคลอดเท่านั้น และไม่สามารถใช้ทดแทนการวินิจฉัยทางการแพทย์โดยตรง หากคุณแม่มีอาการผิดปกติรุนแรงกรุณาพบสูตินรีแพทย์ หรือเดินทางไปยังโรงพยาบาลใกล้อุ้งมือของท่านทันที",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                                lineHeight = 14.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfileDataItem(title: String, value: String) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
        Text(
            text = title,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(6.dp))
        Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.05f))
    }
}

@Composable
fun RowScope.MiniStatsBadge(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.background)
            .padding(14.dp)
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(6.dp))
                Text(title, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

@Composable
fun FavoriteArticleItem(
    item: KnowledgeItem,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("favorite_item_${item.id}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(PastelBlueLight)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(text = item.categoryTag, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = PastelBlue40)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = item.title,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
            }
            
            IconButton(onClick = onDelete, modifier = Modifier.testTag("delete_favorite_btn_${item.id}")) {
                Icon(Icons.Default.Delete, contentDescription = "นำออก", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}
