package com.example.loginapp.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.AddAlert
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.loginapp.model.UserRole
import com.example.loginapp.ui.components.GuardianLogo
import com.example.loginapp.ui.utils.WindowSizeClass
import com.example.loginapp.ui.utils.rememberWindowSizeClass
import com.example.loginapp.viewmodel.LoginViewModel
import kotlinx.coroutines.launch
import java.util.UUID

private enum class DashboardTab(val label: String, val icon: ImageVector) {
    INICIO("Inicio", Icons.Default.Home),
    CAMARAS("Cámaras", Icons.Default.Videocam),
    BITACORA("Bitácora", Icons.Default.Checklist),
    ALERTAS("Alertas", Icons.Default.Notifications),
    PERFIL("Perfil", Icons.Default.Person)
}

private enum class AlertSeverity(val label: String, val color: Color) {
    ALTA("Alta", Color(0xFFDC2626)),
    MEDIA("Media", Color(0xFFD97706)),
    BAJA("Baja", Color(0xFF0D9488))
}

private data class StatItem(
    val label: String,
    val value: String,
    val icon: ImageVector,
    val color: Color,
    val targetTab: DashboardTab
)

private data class QuickAction(
    val title: String,
    val icon: ImageVector,
    val color: Color
)

private data class AlertItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String,
    val severity: AlertSeverity,
    val time: String,
    val location: String
)

private data class CheckpointItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val zone: String,
    val timeWindow: String,
    val completed: Boolean = false
)

private data class RoleConfig(
    val title: String,
    val shortTitle: String,
    val greeting: String,
    val accent: Color,
    val stats: List<StatItem>,
    val quickActions: List<QuickAction>,
    val alerts: List<AlertItem>,
    val checkpoints: List<CheckpointItem>
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoleDashboardScreen(
    role: UserRole,
    viewModel: LoginViewModel
) {
    val uiState by viewModel.uiState.collectAsState()
    val windowSizeClass = rememberWindowSizeClass()
    var selectedTab by rememberSaveable { mutableStateOf(DashboardTab.INICIO) }
    val config = remember(role) { roleConfig(role) }

    // Estados dinámicos para que las acciones tengan efecto real en toda la sesión
    val alertsList = remember(role) { mutableStateListOf(*config.alerts.toTypedArray()) }
    val checkpointsList = remember(role) { mutableStateListOf(*config.checkpoints.toTypedArray()) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    var showNewAlertDialog by remember { mutableStateOf(false) }
    var activeActionDialog by remember { mutableStateOf<QuickAction?>(null) }
    var selectedAlertDetail by remember { mutableStateOf<AlertItem?>(null) }

    val showMessage: (String) -> Unit = { msg ->
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    val fallback = fallbackUser(role)
    val displayName = uiState.currentUser?.name?.takeIf { it.isNotBlank() } ?: fallback.first
    val email = uiState.currentUser?.email?.takeIf { it.isNotBlank() } ?: fallback.second

    val handleQuickAction: (QuickAction) -> Unit = { action ->
        when (action.title) {
            "Reportar alerta" -> showNewAlertDialog = true
            "Revisar alertas" -> selectedTab = DashboardTab.ALERTAS
            "Mis tareas", "Monitorear turnos" -> selectedTab = DashboardTab.BITACORA
            else -> activeActionDialog = action
        }
    }

    if (windowSizeClass == WindowSizeClass.COMPACT) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                DashboardTopBar(
                    config = config,
                    pendingAlertsCount = alertsList.size,
                    onAlertsClick = { selectedTab = DashboardTab.ALERTAS }
                )
            },
            bottomBar = {
                DashboardBottomBar(
                    selectedTab = selectedTab,
                    accent = config.accent,
                    onTabSelected = { selectedTab = it }
                )
            }
        ) { padding ->
            DashboardContent(
                modifier = Modifier.padding(padding),
                tab = selectedTab,
                config = config,
                displayName = displayName,
                email = email,
                alerts = alertsList,
                checkpoints = checkpointsList,
                onNavigateTab = { selectedTab = it },
                onQuickActionClick = handleQuickAction,
                onAlertClick = { selectedAlertDetail = it },
                onOpenNewAlert = { showNewAlertDialog = true },
                onToggleCheckpoint = { item ->
                    val idx = checkpointsList.indexOfFirst { it.id == item.id }
                    if (idx != -1) {
                        val updated = item.copy(completed = !item.completed)
                        checkpointsList[idx] = updated
                        showMessage(
                            if (updated.completed) "Punto '${updated.title}' completado"
                            else "Punto '${updated.title}' marcado pendiente"
                        )
                    }
                },
                onAddCheckpoint = { title, zone ->
                    checkpointsList.add(
                        0,
                        CheckpointItem(title = title, zone = zone, timeWindow = "Ahora")
                    )
                    showMessage("Nuevo registro agregado a la bitácora")
                },
                onShowMessage = showMessage,
                onLogout = viewModel::logout
            )
        }
    } else {
        Row(modifier = Modifier.fillMaxSize()) {
            NavigationRail(
                containerColor = MaterialTheme.colorScheme.surface,
                header = {
                    Box(modifier = Modifier.padding(vertical = 20.dp)) {
                        GuardianLogo(size = 44.dp)
                    }
                }
            ) {
                Spacer(modifier = Modifier.weight(1f))
                DashboardTab.entries.forEach { tab ->
                    NavigationRailItem(
                        selected = selectedTab == tab,
                        onClick = { selectedTab = tab },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) },
                        colors = NavigationRailItemDefaults.colors(
                            selectedIconColor = config.accent,
                            selectedTextColor = config.accent,
                            indicatorColor = config.accent.copy(alpha = 0.12f)
                        )
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                containerColor = MaterialTheme.colorScheme.background,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    DashboardTopBar(
                        config = config,
                        pendingAlertsCount = alertsList.size,
                        onAlertsClick = { selectedTab = DashboardTab.ALERTAS }
                    )
                }
            ) { padding ->
                DashboardContent(
                    modifier = Modifier.padding(padding),
                    tab = selectedTab,
                    config = config,
                    displayName = displayName,
                    email = email,
                    alerts = alertsList,
                    checkpoints = checkpointsList,
                    onNavigateTab = { selectedTab = it },
                    onQuickActionClick = handleQuickAction,
                    onAlertClick = { selectedAlertDetail = it },
                    onOpenNewAlert = { showNewAlertDialog = true },
                    onToggleCheckpoint = { item ->
                        val idx = checkpointsList.indexOfFirst { it.id == item.id }
                        if (idx != -1) {
                            val updated = item.copy(completed = !item.completed)
                            checkpointsList[idx] = updated
                            showMessage(
                                if (updated.completed) "Punto '${updated.title}' completado"
                                else "Punto '${updated.title}' marcado pendiente"
                            )
                        }
                    },
                    onAddCheckpoint = { title, zone ->
                        checkpointsList.add(
                            0,
                            CheckpointItem(title = title, zone = zone, timeWindow = "Ahora")
                        )
                        showMessage("Nuevo registro agregado a la bitácora")
                    },
                    onShowMessage = showMessage,
                    onLogout = viewModel::logout
                )
            }
        }
    }

    // Diálogo para reportar una nueva alerta
    if (showNewAlertDialog) {
        NewAlertDialog(
            accent = config.accent,
            onDismiss = { showNewAlertDialog = false },
            onConfirm = { title, desc, location, severity ->
                alertsList.add(
                    0,
                    AlertItem(
                        title = title,
                        description = desc,
                        severity = severity,
                        time = "Justo ahora",
                        location = location
                    )
                )
                showNewAlertDialog = false
                showMessage("Alerta reportada correctamente")
            }
        )
    }

    // Diálogo de detalle y resolución de alerta
    selectedAlertDetail?.let { alert ->
        AlertDialog(
            onDismissRequest = { selectedAlertDetail = null },
            title = { Text(alert.title, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Severidad: ${alert.severity.label}", color = alert.severity.color, fontWeight = FontWeight.SemiBold)
                    Text("Ubicación: ${alert.location}")
                    Text("Registrado: ${alert.time}")
                    HorizontalDivider()
                    Text(alert.description)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        alertsList.removeAll { it.id == alert.id }
                        selectedAlertDetail = null
                        showMessage("Alerta marcada como resuelta")
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = config.accent)
                ) {
                    Text("Marcar resuelta")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedAlertDetail = null }) {
                    Text("Cerrar")
                }
            }
        )
    }

    // Diálogo funcional para acciones rápidas generales
    activeActionDialog?.let { action ->
        QuickActionDialog(
            action = action,
            accent = config.accent,
            onDismiss = { activeActionDialog = null },
            onComplete = { feedback ->
                activeActionDialog = null
                showMessage(feedback)
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DashboardTopBar(
    config: RoleConfig,
    pendingAlertsCount: Int,
    onAlertsClick: () -> Unit
) {
    TopAppBar(
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                GuardianLogo(size = 36.dp)
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Modo Guardián",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = config.shortTitle,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        },
        actions = {
            Surface(
                color = config.accent.copy(alpha = 0.12f),
                shape = RoundedCornerShape(50)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(config.accent)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = config.shortTitle,
                        color = config.accent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Spacer(modifier = Modifier.width(4.dp))
            IconButton(onClick = onAlertsClick) {
                Box {
                    Icon(
                        imageVector = Icons.Default.Notifications,
                        contentDescription = "Ver alertas"
                    )
                    if (pendingAlertsCount > 0) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFDC2626))
                                .align(Alignment.TopEnd)
                        )
                    }
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    )
}

@Composable
private fun DashboardBottomBar(
    selectedTab: DashboardTab,
    accent: Color,
    onTabSelected: (DashboardTab) -> Unit
) {
    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
        DashboardTab.entries.forEach { tab ->
            NavigationBarItem(
                selected = selectedTab == tab,
                onClick = { onTabSelected(tab) },
                icon = { Icon(tab.icon, contentDescription = tab.label) },
                label = { Text(tab.label, fontSize = 10.sp, maxLines = 1) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = accent,
                    selectedTextColor = accent,
                    indicatorColor = accent.copy(alpha = 0.12f)
                )
            )
        }
    }
}

@Composable
private fun DashboardContent(
    modifier: Modifier,
    tab: DashboardTab,
    config: RoleConfig,
    displayName: String,
    email: String,
    alerts: List<AlertItem>,
    checkpoints: List<CheckpointItem>,
    onNavigateTab: (DashboardTab) -> Unit,
    onQuickActionClick: (QuickAction) -> Unit,
    onAlertClick: (AlertItem) -> Unit,
    onOpenNewAlert: () -> Unit,
    onToggleCheckpoint: (CheckpointItem) -> Unit,
    onAddCheckpoint: (String, String) -> Unit,
    onShowMessage: (String) -> Unit,
    onLogout: () -> Unit
) {
    when (tab) {
        DashboardTab.INICIO -> InicioTab(
            modifier = modifier,
            config = config,
            displayName = displayName,
            email = email,
            alerts = alerts,
            onStatClick = { onNavigateTab(it.targetTab) },
            onQuickActionClick = onQuickActionClick,
            onAlertClick = onAlertClick
        )

        DashboardTab.CAMARAS -> CamarasTab(
            modifier = modifier,
            accent = config.accent
        )

        DashboardTab.BITACORA -> BitacoraTab(
            modifier = modifier,
            config = config,
            checkpoints = checkpoints,
            onToggleCheckpoint = onToggleCheckpoint,
            onAddCheckpoint = onAddCheckpoint
        )

        DashboardTab.ALERTAS -> AlertasTab(
            modifier = modifier,
            config = config,
            alerts = alerts,
            onAlertClick = onAlertClick,
            onNewAlertClick = onOpenNewAlert
        )

        DashboardTab.PERFIL -> PerfilTab(
            modifier = modifier,
            config = config,
            displayName = displayName,
            email = email,
            onShowMessage = onShowMessage,
            onLogout = onLogout
        )
    }
}

@Composable
private fun InicioTab(
    modifier: Modifier,
    config: RoleConfig,
    displayName: String,
    email: String,
    alerts: List<AlertItem>,
    onStatClick: (StatItem) -> Unit,
    onQuickActionClick: (QuickAction) -> Unit,
    onAlertClick: (AlertItem) -> Unit
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            HeroCard(
                config = config,
                displayName = displayName,
                email = email
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                config.stats.forEach { stat ->
                    val dynamicValue = if (stat.targetTab == DashboardTab.ALERTAS) {
                        alerts.size.toString()
                    } else {
                        stat.value
                    }
                    StatCard(
                        stat = stat.copy(value = dynamicValue),
                        accent = config.accent,
                        onClick = { onStatClick(stat) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item {
            SectionHeader(
                title = "Acciones rápidas",
                subtitle = "Toca una opción para ejecutarla"
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                config.quickActions.chunked(2).forEach { rowItems ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        rowItems.forEach { action ->
                            QuickActionCard(
                                action = action,
                                onClick = { onQuickActionClick(action) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (rowItems.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        item {
            SectionHeader(
                title = "Actividad reciente",
                subtitle = "Toca una alerta para ver detalles o resolverla"
            )
        }

        items(alerts.take(3), key = { it.id }) { alert ->
            AlertCard(alert = alert, onClick = { onAlertClick(alert) })
        }
    }
}
@Composable
private fun HeroCard(
    config: RoleConfig,
    displayName: String,
    email: String
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(config.accent, config.accent.copy(alpha = 0.72f))
                    )
                )
                .padding(24.dp)
        ) {
            Column {
                Text(
                    text = config.greeting,
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = displayName,
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Email,
                        contentDescription = null,
                        tint = Color.White.copy(alpha = 0.82f),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = email,
                        color = Color.White.copy(alpha = 0.82f),
                        fontSize = 12.sp
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Surface(
                    color = Color.White.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = config.shortTitle,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun StatCard(
    stat: StatItem,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = stat.icon,
                    contentDescription = null,
                    tint = stat.color,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stat.value,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = stat.label,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2
            )
        }
    }
}

@Composable
private fun QuickActionCard(
    action: QuickAction,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(92.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(action.color.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = action.icon,
                    contentDescription = null,
                    tint = action.color,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = action.title,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun BitacoraTab(
    modifier: Modifier,
    config: RoleConfig,
    checkpoints: List<CheckpointItem>,
    onToggleCheckpoint: (CheckpointItem) -> Unit,
    onAddCheckpoint: (String, String) -> Unit
) {
    var showAddDialog by remember { mutableStateOf(false) }
    val completedCount = checkpoints.count { it.completed }
    val progress = if (checkpoints.isEmpty()) 0f else completedCount.toFloat() / checkpoints.size

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Bitácora y rondas",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Marca los puntos verificados durante el turno.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = { showAddDialog = true },
                    colors = ButtonDefaults.buttonColors(containerColor = config.accent),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("+ Punto", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Progreso del turno", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = "$completedCount / ${checkpoints.size}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = config.accent
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(CircleShape),
                        color = config.accent,
                        trackColor = config.accent.copy(alpha = 0.15f)
                    )
                }
            }
        }

        items(checkpoints, key = { it.id }) { item ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onToggleCheckpoint(item) },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (item.completed) {
                        config.accent.copy(alpha = 0.06f)
                    } else {
                        MaterialTheme.colorScheme.surface
                    }
                ),
                border = BorderStroke(
                    1.dp,
                    if (item.completed) config.accent.copy(alpha = 0.4f)
                    else MaterialTheme.colorScheme.outlineVariant
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (item.completed) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                        contentDescription = null,
                        tint = if (item.completed) config.accent else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.title,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            textDecoration = if (item.completed) TextDecoration.LineThrough else TextDecoration.None,
                            color = if (item.completed) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${item.zone} • ${item.timeWindow}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        var title by remember { mutableStateOf("") }
        var zone by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Nuevo punto de control", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Actividad o punto") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = zone,
                        onValueChange = { zone = it },
                        label = { Text("Ubicación / Zona") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (title.isNotBlank()) {
                            onAddCheckpoint(title.trim(), zone.ifBlank { "General" }.trim())
                            showAddDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = config.accent)
                ) {
                    Text("Agregar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("Cancelar") }
            }
        )
    }
}

@Composable
private fun AlertasTab(
    modifier: Modifier,
    config: RoleConfig,
    alerts: List<AlertItem>,
    onAlertClick: (AlertItem) -> Unit,
    onNewAlertClick: () -> Unit
) {
    var filter by rememberSaveable { mutableStateOf<AlertSeverity?>(null) }
    val filteredAlerts = alerts.filter { alert ->
        filter == null || alert.severity == filter
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Centro de alertas",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Toca una alerta para gestionarla o reporta una nueva.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = onNewAlertClick,
                    colors = ButtonDefaults.buttonColors(containerColor = config.accent),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("+ Reportar", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        item {
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = filter == null,
                    onClick = { filter = null },
                    label = { Text("Todas (${alerts.size})") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = config.accent.copy(alpha = 0.12f),
                        selectedLabelColor = config.accent
                    )
                )
                AlertSeverity.entries.forEach { severity ->
                    FilterChip(
                        selected = filter == severity,
                        onClick = { filter = severity },
                        label = { Text(severity.label) },
                        leadingIcon = {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(severity.color)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = severity.color.copy(alpha = 0.12f),
                            selectedLabelColor = severity.color,
                            selectedLeadingIconColor = severity.color
                        )
                    )
                }
            }
        }

        if (filteredAlerts.isEmpty()) {
            item {
                EmptyAlerts()
            }
        } else {
            items(filteredAlerts, key = { it.id }) { alert ->
                AlertCard(alert = alert, onClick = { onAlertClick(alert) })
            }
        }
    }
}

@Composable
private fun EmptyAlerts() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(48.dp)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "No hay alertas pendientes",
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = "Todo está bajo control.",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun AlertCard(
    alert: AlertItem,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(alert.severity.color)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    color = alert.severity.color.copy(alpha = 0.12f),
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = alert.severity.label,
                        color = alert.severity.color,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = alert.time,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = alert.title,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = alert.description,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 18.sp
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.LocationOn,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = alert.location,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun PerfilTab(
    modifier: Modifier,
    config: RoleConfig,
    displayName: String,
    email: String,
    onShowMessage: (String) -> Unit,
    onLogout: () -> Unit
) {
    var notificationsEnabled by rememberSaveable { mutableStateOf(true) }
    var weeklySummaryEnabled by rememberSaveable { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(config.accent, config.accent.copy(alpha = 0.7f))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initials(displayName),
                            color = Color.White,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = displayName,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = email,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        color = config.accent.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = config.shortTitle,
                            color = config.accent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }

        item {
            SectionHeader(title = "Información de la cuenta")
        }

        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column {
                    ProfileInfoRow(
                        icon = Icons.Default.Email,
                        label = "Correo",
                        value = email
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    ProfileInfoRow(
                        icon = Icons.Default.Badge,
                        label = "Rol",
                        value = config.shortTitle
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    ProfileInfoRow(
                        icon = Icons.Default.CheckCircle,
                        label = "Estado",
                        value = "Cuenta verificada"
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    ProfileInfoRow(
                        icon = Icons.Default.CalendarToday,
                        label = "Miembro desde",
                        value = "Noviembre 2026"
                    )
                }
            }
        }

        item {
            SectionHeader(title = "Preferencias")
        }

        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column {
                    PreferenceRow(
                        title = "Notificaciones push",
                        subtitle = "Recibe alertas críticas al instante",
                        checked = notificationsEnabled,
                        onCheckedChange = {
                            notificationsEnabled = it
                            onShowMessage(
                                if (it) "Notificaciones push activadas"
                                else "Notificaciones push desactivadas"
                            )
                        }
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    PreferenceRow(
                        title = "Resumen semanal",
                        subtitle = "Recibe un correo con el resumen de actividad",
                        checked = weeklySummaryEnabled,
                        onCheckedChange = {
                            weeklySummaryEnabled = it
                            onShowMessage(
                                if (it) "Resumen semanal activado"
                                else "Resumen semanal desactivado"
                            )
                        }
                    )
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.4f)
                )
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Cerrar sesión",
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun NewAlertDialog(
    accent: Color,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, AlertSeverity) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var selectedSeverity by remember { mutableStateOf(AlertSeverity.MEDIA) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Reportar nueva alerta", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Título de la alerta") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Descripción") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Ubicación") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AlertSeverity.entries.forEach { sev ->
                        FilterChip(
                            selected = selectedSeverity == sev,
                            onClick = { selectedSeverity = sev },
                            label = { Text(sev.label) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank()) {
                        onConfirm(
                            title.trim(),
                            description.ifBlank { "Sin descripción adicional." }.trim(),
                            location.ifBlank { "Sede principal" }.trim(),
                            selectedSeverity
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = accent)
            ) {
                Text("Publicar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@Composable
private fun QuickActionDialog(
    action: QuickAction,
    accent: Color,
    onDismiss: () -> Unit,
    onComplete: (String) -> Unit
) {
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(action.title, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Ejecuta una acción rápida para '${action.title}' y deja registro en el turno.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Nota o detalle (opcional)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onComplete("Acción '${action.title}' ejecutada correctamente")
                },
                colors = ButtonDefaults.buttonColors(containerColor = accent)
            ) {
                Text("Confirmar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@Composable
private fun ProfileInfoRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = label,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun PreferenceRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

@Composable
private fun SectionHeader(
    title: String,
    subtitle: String? = null
) {
    Column {
        Text(
            text = title,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        if (subtitle != null) {
            Text(
                text = subtitle,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun initials(name: String): String {
    val parts = name.trim().split(" ").filter { it.isNotBlank() }
    return when {
        parts.isEmpty() -> "MG"
        parts.size == 1 -> parts[0].take(2).uppercase()
        else -> "${parts[0].first()}${parts[1].first()}".uppercase()
    }
}

private fun fallbackUser(role: UserRole): Pair<String, String> = when (role) {
    UserRole.ADMIN -> "Administrador" to "admin@guardian.test"
    UserRole.SUPERVISOR -> "Supervisor" to "supervisor@guardian.test"
    UserRole.OPERADOR -> "Operador" to "operador@guardian.test"
}

private fun roleConfig(role: UserRole): RoleConfig = when (role) {
    UserRole.ADMIN -> RoleConfig(
        title = "Administración",
        shortTitle = "Administrador",
        greeting = "Bienvenido de nuevo",
        accent = Color(0xFF4F46E5),
        stats = listOf(
            StatItem("Usuarios activos", "128", Icons.Default.Groups, Color(0xFF4F46E5), DashboardTab.PERFIL),
            StatItem("Alertas hoy", "12", Icons.Default.NotificationsActive, Color(0xFFDC2626), DashboardTab.ALERTAS),
            StatItem("Bitácora", "34", Icons.Default.Assessment, Color(0xFF0D9488), DashboardTab.BITACORA)
        ),
        quickActions = listOf(
            QuickAction("Gestionar usuarios", Icons.Default.ManageAccounts, Color(0xFF4F46E5)),
            QuickAction("Ver reportes", Icons.Default.Assessment, Color(0xFF0D9488)),
            QuickAction("Configurar alertas", Icons.Default.Settings, Color(0xFFD97706)),
            QuickAction("Auditoría", Icons.Default.Security, Color(0xFF7C3AED))
        ),
        alerts = listOf(
            AlertItem(
                title = "Acceso no autorizado",
                description = "Se detectó un intento de acceso desde un dispositivo desconocido.",
                severity = AlertSeverity.ALTA,
                time = "Hace 8 min",
                location = "Sede central"
            ),
            AlertItem(
                title = "Nuevo usuario registrado",
                description = "María López se unió al equipo como operadora.",
                severity = AlertSeverity.MEDIA,
                time = "Hace 32 min",
                location = "Plataforma"
            ),
            AlertItem(
                title = "Respaldo completado",
                description = "La copia de seguridad diaria se completó correctamente.",
                severity = AlertSeverity.BAJA,
                time = "Hace 1 h",
                location = "Servidor principal"
            )
        ),
        checkpoints = listOf(
            CheckpointItem(title = "Revisión de permisos de acceso", zone = "Panel Central", timeWindow = "08:00 AM", completed = true),
            CheckpointItem(title = "Auditoría de cámaras perimetrales", zone = "Sede Central", timeWindow = "10:30 AM"),
            CheckpointItem(title = "Validación de respaldo en la nube", zone = "Servidores", timeWindow = "02:00 PM")
        )
    )

    UserRole.SUPERVISOR -> RoleConfig(
        title = "Supervisión",
        shortTitle = "Supervisor",
        greeting = "Buen turno",
        accent = Color(0xFF0D9488),
        stats = listOf(
            StatItem("Operadores", "24", Icons.Default.Groups, Color(0xFF0D9488), DashboardTab.PERFIL),
            StatItem("Alertas activas", "8", Icons.Default.NotificationsActive, Color(0xFFD97706), DashboardTab.ALERTAS),
            StatItem("Turnos cubiertos", "96%", Icons.Default.EventAvailable, Color(0xFF4F46E5), DashboardTab.BITACORA)
        ),
        quickActions = listOf(
            QuickAction("Monitorear turnos", Icons.Default.Visibility, Color(0xFF0D9488)),
            QuickAction("Asignar tareas", Icons.AutoMirrored.Filled.Assignment, Color(0xFF4F46E5)),
            QuickAction("Revisar alertas", Icons.Default.NotificationsActive, Color(0xFFD97706)),
            QuickAction("Reporte diario", Icons.Default.Description, Color(0xFF7C3AED))
        ),
        alerts = listOf(
            AlertItem(
                title = "Retraso en turno",
                description = "El operador del turno noche ingresó 15 minutos tarde.",
                severity = AlertSeverity.MEDIA,
                time = "Hace 12 min",
                location = "Acceso principal"
            ),
            AlertItem(
                title = "Operador sin conexión",
                description = "No se detecta actividad del operador en la ronda asignada.",
                severity = AlertSeverity.ALTA,
                time = "Hace 25 min",
                location = "Zona norte"
            ),
            AlertItem(
                title = "Checklist completado",
                description = "La ronda de supervisión finalizó sin novedades.",
                severity = AlertSeverity.BAJA,
                time = "Hace 50 min",
                location = "Zona sur"
            )
        ),
        checkpoints = listOf(
            CheckpointItem(title = "Supervisión relevo turno mañana", zone = "Acceso Principal", timeWindow = "07:30 AM", completed = true),
            CheckpointItem(title = "Inspección de puestos de guardia", zone = "Zona Norte", timeWindow = "11:00 AM"),
            CheckpointItem(title = "Cierre de novedades del día", zone = "Sala de Control", timeWindow = "05:00 PM")
        )
    )

    UserRole.OPERADOR -> RoleConfig(
        title = "Operación",
        shortTitle = "Operador",
        greeting = "Hola de nuevo",
        accent = Color(0xFFD97706),
        stats = listOf(
            StatItem("Alertas asignadas", "5", Icons.Default.NotificationsActive, Color(0xFFD97706), DashboardTab.ALERTAS),
            StatItem("Puntos de ronda", "3", Icons.Default.Checklist, Color(0xFF4F46E5), DashboardTab.BITACORA),
            StatItem("Estado del turno", "Activo", Icons.Default.Work, Color(0xFF0D9488), DashboardTab.PERFIL)
        ),
        quickActions = listOf(
            QuickAction("Reportar alerta", Icons.Default.AddAlert, Color(0xFFDC2626)),
            QuickAction("Mis tareas", Icons.Default.Checklist, Color(0xFF4F46E5)),
            QuickAction("Historial", Icons.Default.History, Color(0xFF0D9488)),
            QuickAction("Contactar supervisor", Icons.Default.SupportAgent, Color(0xFFD97706))
        ),
        alerts = listOf(
            AlertItem(
                title = "Puerta norte abierta",
                description = "Se detectó la puerta norte abierta fuera del horario permitido.",
                severity = AlertSeverity.ALTA,
                time = "Hace 5 min",
                location = "Zona norte"
            ),
            AlertItem(
                title = "Ronda de vigilancia",
                description = "Recuerda completar la ronda de la zona sur.",
                severity = AlertSeverity.MEDIA,
                time = "Hace 20 min",
                location = "Zona sur"
            ),
            AlertItem(
                title = "Equipo revisado",
                description = "El checklist de equipos se completó correctamente.",
                severity = AlertSeverity.BAJA,
                time = "Hace 1 h",
                location = "Bodega"
            )
        ),
        checkpoints = listOf(
            CheckpointItem(title = "Verificación de cerraduras perimetrales", zone = "Zona Norte", timeWindow = "08:15 AM", completed = true),
            CheckpointItem(title = "Ronda de vigilancia en bodega", zone = "Bodega Central", timeWindow = "12:00 PM"),
            CheckpointItem(title = "Revisión de sensores y radios", zone = "Caseta Sur", timeWindow = "03:30 PM")
        )
    )
}