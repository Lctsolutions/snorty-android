package com.example.snorty

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkshopScreen(
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val repository = remember { KnownSmellRepository(context) }
    var rules by remember { mutableStateOf(repository.getRules()) }

    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Workshop") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add Rule")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Known Smell Rules",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Configure how Snorty recognizes auto-connect networks.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            items(rules, key = { it.id }) { rule ->
                RuleCard(
                    rule = rule,
                    onDelete = {
                        val updated = rules.filterNot { it.id == rule.id }
                        repository.saveRules(updated)
                        rules = updated
                    }
                )
            }
        }

        if (showAddDialog) {
            AddRuleDialog(
                onDismiss = { showAddDialog = false },
                onAdd = { newRule ->
                    val updated = rules + newRule
                    repository.saveRules(updated)
                    rules = updated
                    showAddDialog = false
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RuleCard(rule: KnownSmellRule, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (rule.matchType == MatchType.EXACT) "Exact: ${rule.ssidModifier}" else "Starts with: ${rule.ssidModifier}",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(4.dp))
                val actionText = when (rule.passwordAction) {
                    PasswordAction.STATIC -> "Static Pass: ${rule.staticPassword}"
                    PasswordAction.MAC_SSID_HYBRID -> "MAC Hybrid"
                    PasswordAction.SEQUENCE_123 -> "123 Sequence"
                }
                Text(text = actionText, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddRuleDialog(
    onDismiss: () -> Unit,
    onAdd: (KnownSmellRule) -> Unit
) {
    var ssid by remember { mutableStateOf("") }
    var matchType by remember { mutableStateOf(MatchType.EXACT) }
    var passwordAction by remember { mutableStateOf(PasswordAction.STATIC) }
    var staticPassword by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Rule") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = ssid,
                    onValueChange = { ssid = it },
                    label = { Text("SSID Pattern") },
                    singleLine = true
                )
                
                Text("Match Type", style = MaterialTheme.typography.bodySmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = matchType == MatchType.EXACT, onClick = { matchType = MatchType.EXACT }, label = { Text("Exact") })
                    FilterChip(selected = matchType == MatchType.STARTS_WITH, onClick = { matchType = MatchType.STARTS_WITH }, label = { Text("Starts") })
                }

                Text("Password Action", style = MaterialTheme.typography.bodySmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = passwordAction == PasswordAction.STATIC, onClick = { passwordAction = PasswordAction.STATIC }, label = { Text("Static") })
                    FilterChip(selected = passwordAction == PasswordAction.MAC_SSID_HYBRID, onClick = { passwordAction = PasswordAction.MAC_SSID_HYBRID }, label = { Text("MAC") })
                    FilterChip(selected = passwordAction == PasswordAction.SEQUENCE_123, onClick = { passwordAction = PasswordAction.SEQUENCE_123 }, label = { Text("123") })
                }

                if (passwordAction == PasswordAction.STATIC) {
                    OutlinedTextField(
                        value = staticPassword,
                        onValueChange = { staticPassword = it },
                        label = { Text("Static Password") },
                        singleLine = true
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (ssid.isNotBlank()) {
                        onAdd(KnownSmellRule(
                            matchType = matchType,
                            ssidModifier = ssid.trim(),
                            passwordAction = passwordAction,
                            staticPassword = staticPassword.trim()
                        ))
                    }
                }
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
