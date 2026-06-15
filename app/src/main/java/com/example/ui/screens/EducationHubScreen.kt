package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.content.KnowledgeItem
import com.example.data.content.PostpartumContent
import com.example.ui.theme.*
import com.example.ui.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EducationHubScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val searchQuery by viewModel.searchQuery.collectAsState()
    val favorites by viewModel.favorites.collectAsState()
    
    var selectedTabPhase by remember { mutableStateOf("ALL") } // "ALL", "24HOURS", "1WEEK", "1MONTH"
    var selectedTagFilter by remember { mutableStateOf("ทั้งหมด") }
    
    val selectedItemId by viewModel.selectedItemId.collectAsState()
    val activeVideoId by viewModel.activeVideoId.collectAsState()

    // Filter items systematically
    val filteredItems = remember(searchQuery, selectedTabPhase, selectedTagFilter) {
        PostpartumContent.items.filter { item ->
            val matchesSearch = item.title.contains(searchQuery, ignoreCase = true) || 
                                item.summary.contains(searchQuery, ignoreCase = true) ||
                                item.categoryTag.contains(searchQuery, ignoreCase = true)
            
            val matchesPhase = if (selectedTabPhase == "ALL") true else item.clinicalPhase == selectedTabPhase
            val matchesTag = if (selectedTagFilter == "ทั้งหมด") true else item.categoryTag == selectedTagFilter
            
            matchesSearch && matchesPhase && matchesTag
        }
    }

    val tags = listOf("ทั้งหมด", "การดูแลบาดแผล", "การให้นมบุตร", "โภชนาการ", "การดูแลทารก", "สุขภาพจิตใจ")

    Box(modifier = modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        Column(modifier = Modifier.fillMaxSize()) {
            
            // Header Hero Design with calming soft blue brush
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(PastelBlue80.copy(alpha = 0.5f), Color.Transparent)
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 16.dp)
            ) {
                Column {
                    Text(
                        text = "คลังความรู้แม่พร้อม",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "คู่มือดูแลตนเองและลูกรัก อิงตามมาตรฐานสาธารณสุขและกุมารเวชศาสตร์",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                    )
                }
            }

            // High Precision Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.setSearchQuery(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("education_search_input"),
                placeholder = { Text("ค้นหาชื่อบทความ คู่มือ หรือแท็ก...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "ค้นหา") },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { viewModel.setSearchQuery("") }) {
                            Icon(Icons.Default.Close, contentDescription = "ล้าง")
                        }
                    }
                },
                shape = RoundedCornerShape(24.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                ),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Clinical Timeline Switcher TabRow
            val tabPhases = listOf("ALL", "24HOURS", "1WEEK", "1MONTH")
            val tabLabels = listOf("ทั้งหมด", "24 ชม. แรก", "สัปดาห์ที่ 1", "เดือนที่ 1")
            
            val activeIndex = tabPhases.indexOf(selectedTabPhase)
            
            PrimaryTabRow(
                selectedTabIndex = if (activeIndex >= 0) activeIndex else 0,
                modifier = Modifier.fillMaxWidth(),
                containerColor = Color.Transparent,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                tabLabels.forEachIndexed { index, label ->
                    Tab(
                        selected = selectedTabPhase == tabPhases[index],
                        onClick = { selectedTabPhase = tabPhases[index] },
                        text = { 
                            Text(
                                text = label, 
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            ) 
                        },
                        modifier = Modifier.testTag("timeline_tab_${tabPhases[index].lowercase()}")
                    )
                }
            }

            // Tags horizontal flow filter
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(tags) { tag ->
                    val isSelected = selectedTagFilter == tag
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.primary 
                                else MaterialTheme.colorScheme.surface
                            )
                            .border(
                                width = 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(16.dp)
                            )
                            .clickable { selectedTagFilter = tag }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = tag,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary 
                                    else MaterialTheme.colorScheme.onSurface,
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }

            // Results List
            if (filteredItems.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize().weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.Info,
                            contentDescription = "ไม่พบผลลัพธ์",
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "ไม่พบข้อมูลที่ค้นหาในหมวดหมู่นี้",
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                            fontSize = 15.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(filteredItems, key = { it.id }) { item ->
                        val isBookmarked = favorites.any { it.articleId == item.id }
                        KnowledgeCard(
                            item = item,
                            isBookmarked = isBookmarked,
                            onBookmarkToggle = { viewModel.toggleFavorite(item.id) },
                            onClick = { viewModel.selectItem(item.id) }
                        )
                    }
                }
            }
        }

        // Expanded Knowledge Entry Modal Dialog
        selectedItemId?.let { id ->
            val item = PostpartumContent.items.firstOrNull { it.id == id }
            if (item != null) {
                ArticleDetailModal(
                    item = item,
                    isBookmarked = favorites.any { it.articleId == item.id },
                    onBookmarkToggle = { viewModel.toggleFavorite(item.id) },
                    onClose = { viewModel.selectItem(null) },
                    onPlayVideo = { viewModel.playVideo(item.id) }
                )
            }
        }

        // Active Video Overlay Screen
        activeVideoId?.let { id ->
            val item = PostpartumContent.items.firstOrNull { it.id == id }
            if (item != null) {
                VideoPlayerOverlay(
                    item = item,
                    onClose = { viewModel.playVideo(null) }
                )
            }
        }
    }
}

@Composable
fun KnowledgeCard(
    item: KnowledgeItem,
    isBookmarked: Boolean,
    onBookmarkToggle: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("knowledge_card_${item.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header Category & Bookmark
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Phase and tag badges
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(PastelBlueLight)
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = item.clinicalPhaseLabel,
                            color = PastelBlue40,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                if (item.type == "VIDEO") PastelPeach80.copy(alpha = 0.4f)
                                else HealingMint80.copy(alpha = 0.4f)
                            )
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (item.type == "VIDEO") Icons.Default.PlayArrow else Icons.Default.List,
                                contentDescription = null,
                                modifier = Modifier.size(10.dp),
                                tint = if (item.type == "VIDEO") PastelPeach40 else HealingMint40
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = item.categoryTag,
                                color = if (item.type == "VIDEO") PastelPeach40 else HealingMint40,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Bookmark icon button
                IconButton(
                    onClick = onBookmarkToggle,
                    modifier = Modifier.size(36.dp).testTag("bookmark_btn_${item.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "บุ๊กมาร์ก",
                        tint = if (isBookmarked) PastelPeach40 else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Title
            Text(
                text = item.title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Summary description
            Text(
                text = item.summary,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Footer timing and Action
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.durationText,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (item.type == "VIDEO") "เปิดดูคลิปวีดีโอ" else "อ่านบทความ",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowRight,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

// Fullscreen Modal styled for gorgeous Article delivery and health guidelines
@Composable
fun ArticleDetailModal(
    item: KnowledgeItem,
    isBookmarked: Boolean,
    onBookmarkToggle: () -> Unit,
    onClose: () -> Unit,
    onPlayVideo: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.5f))
            .padding(top = 40.dp)
            .testTag("article_detail_modal"),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Modal Handle / Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose, modifier = Modifier.testTag("close_article_btn")) {
                    Icon(Icons.Default.Close, contentDescription = "ปิด")
                }

                Text(
                    text = if (item.type == "VIDEO") "สื่อวิดีโอเพื่อแม่รัก" else "ความรู้สุขภาพ",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )

                IconButton(onClick = onBookmarkToggle) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "บุ๊กมาร์ก",
                        tint = if (isBookmarked) PastelPeach40 else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f)
                    )
                }
            }

            Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.1f))

            // Body content of the knowledge article
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(1f)
                    .padding(horizontal = 20.dp)
            ) {
                item {
                    Spacer(modifier = Modifier.height(16.dp))

                    // Tags & Labels
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(PastelBlueLight)
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = item.clinicalPhaseLabel,
                                color = PastelBlue40,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .background(HealingMint80.copy(alpha = 0.4f))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = item.categoryTag,
                                color = HealingMint40,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Title
                    Text(
                        text = item.title,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        lineHeight = 28.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Video Play Button Box if it's video type
                    if (item.type == "VIDEO") {
                        PlayVideoPreviewBox(item = item, onClick = onPlayVideo)
                        Spacer(modifier = Modifier.height(20.dp))
                    }

                    // Content details
                    Text(
                        text = item.content,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f),
                        lineHeight = 24.sp
                    )

                    Spacer(modifier = Modifier.height(30.dp))

                    // Clinical Source Box (MANDATORY REQUIREMENT in user guide)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(PastelBlueLight.copy(alpha = 0.5f))
                            .border(1.dp, PastelBlue80.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                            .padding(16.dp)
                    ) {
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = "กองการแพทย์",
                                tint = PastelBlue40,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "ตรวจสอบทางคลิกนิกและการรับรองวิชาการ",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PastelBlue40
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = item.medicalSource,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                    lineHeight = 16.sp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(40.dp))
                }
            }

            // Bottom Fixed Action (Dismiss button)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                Button(
                    onClick = onClose,
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text("รับทราบคู่มือดูแลสุขภาพนี้", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// Video preview player visualizer block
@Composable
fun PlayVideoPreviewBox(item: KnowledgeItem, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp)
            .clip(RoundedCornerShape(16.dp))
            .border(2.dp, PastelPeach80, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("play_video_preview_box_${item.id}"),
        contentAlignment = Alignment.Center
    ) {
        // Simulated video thumbnail colors depending on placeholder ID
        val gradient = remember(item.id) {
            when (item.videoPlaceholderId) {
                1 -> Brush.linearGradient(colors = listOf(Color(0xFFE0F7FA), Color(0xFF80DEEA)))
                2 -> Brush.linearGradient(colors = listOf(Color(0xFFFFF3E0), Color(0xFFFFCC80)))
                else -> Brush.linearGradient(colors = listOf(Color(0xFFE8F5E9), Color(0xFFA5D6A7)))
            }
        }

        Box(modifier = Modifier.fillMaxSize().background(gradient))

        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(16.dp)) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .padding(4.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "เล่นวิดีโอ",
                    tint = PastelPeach40,
                    modifier = Modifier.size(36.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "แตะเพื่อเปิดคลิปวิดีโอแนะนำสั้นควิ่น",
                fontWeight = FontWeight.Bold,
                color = CharcoalSlate,
                fontSize = 12.sp
            )
            Text(
                text = item.durationText,
                color = CharcoalSlate.copy(alpha = 0.6f),
                fontSize = 11.sp
            )
        }
    }
}

// Gorgeous High fidelity Simulated Video Player view
@Composable
fun VideoPlayerOverlay(
    item: KnowledgeItem,
    onClose: () -> Unit
) {
    var isPlaying by remember { mutableStateOf(true) }
    var mockProgress by remember { mutableStateOf(0.4f) }

    // Increment progress simulated
    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            while (mockProgress < 1f) {
                kotlinx.coroutines.delay(500)
                mockProgress += 0.01f
                if (mockProgress >= 1f) {
                    mockProgress = 0f
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .testTag("video_player_overlay"),
        contentAlignment = Alignment.Center
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose, modifier = Modifier.background(Color.White.copy(alpha = 0.2f), CircleShape)) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "กลับ", tint = Color.White)
                }
                Text(
                    text = "วิดีโอสอนทักษะคุณแม่ป้ายแดง",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
                Box(modifier = Modifier.size(40.dp)) // Equalizer placeholder
            }

            // Simulated Video Display Area (Draw animated heart rhythm, baby shape or clinical visual beats)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color(0xFF0F1B22)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                    // Pulsing Ring represent active coaching video
                    Box(
                        modifier = Modifier
                            .size(120.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(PastelPeach40.copy(alpha = 0.4f), Color.Transparent)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (item.categoryTag == "การให้นมบุตร") Icons.Default.Favorite 
                                          else if (item.categoryTag == "โภชนาการ") Icons.Default.Star
                                          else Icons.Default.Info,
                            contentDescription = null,
                            tint = PastelPeach80,
                            modifier = Modifier.size(48.dp)
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = item.title,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "มาตรฐานสาธารณสุข: ${item.medicalSource}",
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 12.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
                
                // Play indicator inside screen
                if (!isPlaying) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.5f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = "หยุด", tint = Color.White, modifier = Modifier.size(48.dp))
                    }
                }
            }

            // Player Controls HUD Bar
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF16252E))
                    .padding(20.dp)
            ) {
                // Timeline Slider progress
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("01:24", color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
                    Slider(
                        value = mockProgress,
                        onValueChange = { mockProgress = it },
                        modifier = Modifier.weight(1f),
                        colors = SliderDefaults.colors(
                            activeTrackColor = PastelPeach40,
                            inactiveTrackColor = Color.White.copy(alpha = 0.2f),
                            thumbColor = PastelPeach40
                        )
                    )
                    Text("03:15", color = Color.White.copy(alpha = 0.6f), fontSize = 11.sp)
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Play buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { mockProgress = 0f }) {
                        Icon(Icons.Default.Refresh, contentDescription = "เริ่มใหม่", tint = Color.White, modifier = Modifier.size(24.dp))
                    }
                    Spacer(modifier = Modifier.width(24.dp))
                    IconButton(
                        onClick = { isPlaying = !isPlaying },
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(PastelPeach40)
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Default.Close else Icons.Default.PlayArrow,
                            contentDescription = if (isPlaying) "หยุด" else "เล่น",
                            tint = Color.White,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(24.dp))
                    IconButton(onClick = onClose) {
                        Icon(Icons.Default.Check, contentDescription = "ปุ่มเรียนรู้เสร็จ", tint = Color.White, modifier = Modifier.size(24.dp))
                    }
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "รับชมเพื่อพัฒนาทักษะการสัมผัสและการดูแลมารดา",
                    color = Color.White.copy(alpha = 0.4f),
                    fontSize = 10.sp,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }
    }
}
