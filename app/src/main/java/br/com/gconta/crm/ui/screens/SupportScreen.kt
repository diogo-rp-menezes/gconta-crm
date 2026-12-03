package br.com.gconta.crm.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import br.com.gconta.crm.R
import br.com.gconta.crm.core.AppStrings
import br.com.gconta.crm.data.repository.BotChatMessage
import br.com.gconta.crm.data.repository.ChatSession
import br.com.gconta.crm.ui.components.BentoCard
import br.com.gconta.crm.ui.components.BentoPairRow
import br.com.gconta.crm.ui.components.BentoStatTile
import br.com.gconta.crm.ui.theme.Emerald500
import br.com.gconta.crm.ui.theme.Sky600
import br.com.gconta.crm.ui.viewmodel.AiBotState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupportScreen(
    strings: AppStrings,
    messages: List<BotChatMessage>,
    botState: AiBotState,
    sessions: List<ChatSession>,
    currentSessionId: String?,
    alertBasedPrompts: List<String>,
    onSendPrompt: (String) -> Unit,
    onClearChat: () -> Unit,
    onPostMessage: (String) -> Unit,
    onSelectSession: (String) -> Unit,
    onCreateNewSession: () -> Unit
) {
    val context = LocalContext.current
    var activeTab by remember { mutableIntStateOf(0) }
    var inputText by remember { mutableStateOf("") }
    var expandedFaqId by remember { mutableStateOf<String?>(null) }
    var faqSearch by remember { mutableStateOf("") }
    var selectedFaqCategory by remember { mutableStateOf("ALL") }
    var sessionMenuExpanded by remember { mutableStateOf(false) }

    val currentSessionTitle = remember(sessions, currentSessionId) {
        sessions.firstOrNull { it.id == currentSessionId }?.title ?: DEFAULT_SESSION_TITLE
    }

    val faqCategories = remember(strings.faqEntries) {
        listOf("ALL") + strings.faqEntries.map { it.category }.distinct()
    }
    val filteredFaqs = remember(strings.faqEntries, faqSearch, selectedFaqCategory) {
        val q = faqSearch.trim().lowercase()
        strings.faqEntries.filter { entry ->
            val matchesCat = selectedFaqCategory == "ALL" || entry.category == selectedFaqCategory
            val matchesText = q.isEmpty() ||
                entry.question.lowercase().contains(q) ||
                entry.answer.lowercase().contains(q) ||
                entry.category.lowercase().contains(q)
            matchesCat && matchesText
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        PrimaryTabRow(selectedTabIndex = activeTab) {
            Tab(
                selected = activeTab == 0,
                onClick = { activeTab = 0 },
                text = { Text(strings.aiBotTitle, maxLines = 1) },
                modifier = Modifier.testTag("support_tab_bot")
            )
            Tab(
                selected = activeTab == 1,
                onClick = { activeTab = 1 },
                text = { Text(strings.faqTitle, maxLines = 1) },
                modifier = Modifier.testTag("support_tab_faq")
            )
        }

        if (activeTab == 0) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Bento Bot Header Card
                BentoCard(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_ai_assistant_avatar),
                                contentDescription = strings.aiBotTitle,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(strings.aiBotTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text(strings.aiBotSubtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        if (messages.isNotEmpty()) {
                            IconButton(
                                onClick = onClearChat,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("ai_clear_chat_button")
                            ) {
                                Icon(Icons.Filled.DeleteSweep, contentDescription = strings.clearChatLabel)
                            }
                        }
                    }
                }

                // Session selector + new session
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ExposedDropdownMenuBox(
                        expanded = sessionMenuExpanded,
                        onExpandedChange = { sessionMenuExpanded = it },
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedTextField(
                            value = currentSessionTitle,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(SESSION_LABEL) },
                            leadingIcon = { Icon(Icons.Filled.History, contentDescription = null) },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = sessionMenuExpanded)
                            },
                            singleLine = true,
                            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                                .testTag("ai_session_selector")
                        )

                        ExposedDropdownMenu(
                            expanded = sessionMenuExpanded,
                            onDismissRequest = { sessionMenuExpanded = false }
                        ) {
                            if (sessions.isEmpty()) {
                                DropdownMenuItem(
                                    text = { Text(NO_SESSIONS_LABEL) },
                                    onClick = { sessionMenuExpanded = false }
                                )
                            } else {
                                sessions.forEach { session ->
                                    DropdownMenuItem(
                                        text = {
                                            Column {
                                                Text(
                                                    text = session.title,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "${session.messageCount} msgs • ${formatSessionTimestamp(session.updatedAtMs)}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        },
                                        onClick = {
                                            sessionMenuExpanded = false
                                            onSelectSession(session.id)
                                        },
                                        modifier = Modifier.testTag("ai_session_item_${session.id}")
                                    )
                                }
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = onCreateNewSession,
                        enabled = botState !is AiBotState.Loading && botState !is AiBotState.Streaming,
                        modifier = Modifier.testTag("ai_new_session_button")
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(NEW_SESSION_LABEL)
                    }
                }

                // Quick Prompt Suggestions
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    strings.aiQuickPrompts.forEachIndexed { idx, suggestion ->
                        SuggestionChip(
                            onClick = { onSendPrompt(suggestion) },
                            label = { Text(suggestion, maxLines = 1) },
                            enabled = botState !is AiBotState.Loading && botState !is AiBotState.Streaming,
                            modifier = Modifier.testTag("ai_quick_prompt_$idx")
                        )
                    }
                }

                // Alert-based quick prompts (outlined, error accent)
                if (alertBasedPrompts.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        alertBasedPrompts.forEachIndexed { idx, suggestion ->
                            AssistChip(
                                onClick = { onSendPrompt(suggestion) },
                                label = { Text(suggestion, maxLines = 1) },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.WarningAmber,
                                        contentDescription = null,
                                        modifier = Modifier.size(AssistChipDefaults.IconSize)
                                    )
                                },
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                                colors = AssistChipDefaults.assistChipColors(
                                    labelColor = MaterialTheme.colorScheme.error,
                                    leadingIconContentColor = MaterialTheme.colorScheme.error
                                ),
                                enabled = botState !is AiBotState.Loading && botState !is AiBotState.Streaming,
                                modifier = Modifier.testTag("ai_alert_prompt_$idx")
                            )
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        BotBubble(text = strings.aiWelcomeMsg, isUser = false, onCopy = null)
                    }

                    items(messages, key = { it.id }) { msg ->
                        BotBubble(
                            text = msg.text,
                            isUser = msg.isUser,
                            onCopy = if (!msg.isUser) {
                                {
                                    val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                    cb.setPrimaryClip(ClipData.newPlainText("BotReply", msg.text))
                                    onPostMessage("Copiado!")
                                }
                            } else {
                                null
                            }
                        )
                    }

                    when (botState) {
                        is AiBotState.Loading -> {
                            item {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                    Text("...", style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                        is AiBotState.Streaming -> {
                            item {
                                BotBubble(text = botState.partialText, isUser = false, onCopy = null)
                            }
                        }
                        is AiBotState.Error -> {
                            item {
                                Surface(
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = botState.message,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }
                        AiBotState.Idle -> Unit
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        placeholder = { Text(strings.aiPromptHint) },
                        singleLine = false,
                        maxLines = 3,
                        shape = RoundedCornerShape(18.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ai_chat_input")
                    )
                    Spacer(Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            val text = inputText.trim()
                            if (text.isNotEmpty()) {
                                inputText = ""
                                onSendPrompt(text)
                            }
                        },
                        enabled = inputText.isNotBlank() && botState !is AiBotState.Loading && botState !is AiBotState.Streaming,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("ai_chat_send_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Send",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = faqSearch,
                        onValueChange = { faqSearch = it },
                        placeholder = { Text(strings.faqSearchHint) },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("faq_search_input")
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        faqCategories.forEach { cat ->
                            FilterChip(
                                selected = selectedFaqCategory == cat,
                                onClick = { selectedFaqCategory = cat },
                                label = { Text(if (cat == "ALL") strings.filterAll else cat) }
                            )
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // FAQ Bento KPI Strip
                    item {
                        BentoPairRow { leftMod, rightMod ->
                            BentoStatTile(
                                title = strings.faqTitle,
                                value = filteredFaqs.size.toString(),
                                icon = Icons.Filled.QuestionAnswer,
                                accent = Sky600,
                                modifier = leftMod
                            )
                            BentoStatTile(
                                title = strings.aiBotTitle,
                                value = "24/7",
                                icon = Icons.Filled.AutoAwesome,
                                accent = Emerald500,
                                onClick = { activeTab = 0 },
                                modifier = rightMod
                            )
                        }
                    }

                    items(filteredFaqs, key = { it.id }) { faq ->
                        val expanded = expandedFaqId == faq.id
                        BentoCard(
                            onClick = { expandedFaqId = if (expanded) null else faq.id },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.AutoMirrored.Filled.HelpOutline, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                    Spacer(Modifier.width(10.dp))
                                    Column {
                                        Text(faq.category, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                        Text(faq.question, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                                Icon(
                                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                    contentDescription = null
                                )
                            }

                            AnimatedVisibility(visible = expanded) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = faq.answer,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        AssistChip(
                                            onClick = {
                                                activeTab = 0
                                                onSendPrompt(faq.question)
                                            },
                                            label = { Text(strings.askAiAboutFaq) },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        )
                                        TextButton(
                                            onClick = {
                                                val cb = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                cb.setPrimaryClip(ClipData.newPlainText("FAQ", "${faq.question}\n${faq.answer}"))
                                                onPostMessage("Copiado!")
                                            },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Copiar")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatSessionTimestamp(timestampMs: Long): String {
    if (timestampMs <= 0L) return "—"
    return SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()).format(Date(timestampMs))
}

private const val SESSION_LABEL = "Sessão"
private const val NEW_SESSION_LABEL = "Nova sessão"
private const val NO_SESSIONS_LABEL = "Nenhuma sessão salva"
private const val DEFAULT_SESSION_TITLE = "Sessão sem título"

@Composable
private fun BotBubble(text: String, isUser: Boolean, onCopy: (() -> Unit)?) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        Surface(
            color = if (isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
            contentColor = if (isUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
            shape = RoundedCornerShape(
                topStart = 20.dp,
                topEnd = 20.dp,
                bottomStart = if (isUser) 20.dp else 6.dp,
                bottomEnd = if (isUser) 6.dp else 20.dp
            ),
            tonalElevation = if (isUser) 0.dp else 2.dp,
            modifier = Modifier.fillMaxWidth(0.88f)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(text = text, style = MaterialTheme.typography.bodyMedium)
                if (onCopy != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = onCopy,
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Copiar", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}
