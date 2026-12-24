package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.PermMedia
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Login
import androidx.compose.material.icons.rounded.Logout
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Newspaper
import androidx.compose.material.icons.rounded.PermMedia
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.MediaSubTab
import com.example.model.PublicTab
import com.example.model.UserRole
import com.example.ui.components.CampaignTopBar
import com.example.ui.components.TricolorAccentStrip
import com.example.ui.modals.JoinMembershipModal
import com.example.ui.modals.LoginModal
import com.example.ui.screens.dashboard.AdminDashboardScreen
import com.example.ui.screens.dashboard.BoothPresidentDashboardScreen
import com.example.ui.screens.dashboard.MemberDashboardScreen
import com.example.ui.screens.publicsite.AboutScreen
import com.example.ui.screens.publicsite.ContactScreen
import com.example.ui.screens.publicsite.EventsScreen
import com.example.ui.screens.publicsite.HomeScreen
import com.example.ui.screens.publicsite.MediaHubScreen
import com.example.ui.theme.CrispWhite
import com.example.ui.theme.EmeraldAccent
import com.example.ui.theme.JanSevaTheme
import com.example.ui.theme.RoyalNavy
import com.example.ui.theme.SaffronLight
import com.example.ui.theme.SaffronPrimary
import com.example.viewmodel.CampaignViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val viewModel: CampaignViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            JanSevaTheme {
                JanSevaApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun JanSevaApp(viewModel: CampaignViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val strings = state.strings
    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    LaunchedEffect(state.snackbarMessage) {
        state.snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessage()
        }
    }

    // Proper back navigation for dashboards and secondary tabs
    BackHandler(enabled = state.inDashboard) {
        viewModel.exitDashboardToPublic()
    }
    BackHandler(enabled = !state.inDashboard && state.currentTab != PublicTab.HOME) {
        viewModel.selectPublicTab(PublicTab.HOME)
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = CrispWhite,
                modifier = Modifier.width(300.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(RoyalNavy)
                        .padding(horizontal = 20.dp, vertical = 24.dp)
                ) {
                    Text(
                        text = strings.appName,
                        style = MaterialTheme.typography.headlineSmall,
                        color = CrispWhite
                    )
                    Text(
                        text = strings.constituencyName,
                        style = MaterialTheme.typography.bodySmall,
                        color = SaffronLight
                    )
                    Text(
                        text = strings.constituencyNumber,
                        style = MaterialTheme.typography.labelSmall,
                        color = CrispWhite.copy(alpha = 0.78f)
                    )
                }
                TricolorAccentStrip()
                Spacer(modifier = Modifier.height(8.dp))

                fun closeAnd(action: () -> Unit) {
                    scope.launch { drawerState.close() }
                    action()
                }

                val itemColors = NavigationDrawerItemDefaults.colors(
                    selectedContainerColor = SaffronLight,
                    selectedIconColor = SaffronPrimary,
                    selectedTextColor = RoyalNavy,
                    unselectedContainerColor = Color.Transparent
                )

                NavigationDrawerItem(
                    label = { Text(strings.navHome) },
                    selected = !state.inDashboard && state.currentTab == PublicTab.HOME,
                    onClick = { closeAnd { viewModel.selectPublicTab(PublicTab.HOME) } },
                    icon = { Icon(Icons.Rounded.Home, contentDescription = null) },
                    colors = itemColors,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                NavigationDrawerItem(
                    label = { Text(strings.navAbout) },
                    selected = !state.inDashboard && state.currentTab == PublicTab.ABOUT,
                    onClick = { closeAnd { viewModel.selectPublicTab(PublicTab.ABOUT) } },
                    icon = { Icon(Icons.Rounded.Info, contentDescription = null) },
                    colors = itemColors,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                NavigationDrawerItem(
                    label = { Text(strings.navSpeeches) },
                    selected = !state.inDashboard && state.currentTab == PublicTab.MEDIA && state.mediaSubTab == MediaSubTab.SPEECHES,
                    onClick = { closeAnd { viewModel.navigateToMediaSubTab(MediaSubTab.SPEECHES) } },
                    icon = { Icon(Icons.Rounded.Mic, contentDescription = null) },
                    colors = itemColors,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                NavigationDrawerItem(
                    label = { Text(strings.navPress) },
                    selected = !state.inDashboard && state.currentTab == PublicTab.MEDIA && state.mediaSubTab == MediaSubTab.PRESS,
                    onClick = { closeAnd { viewModel.navigateToMediaSubTab(MediaSubTab.PRESS) } },
                    icon = { Icon(Icons.Rounded.Newspaper, contentDescription = null) },
                    colors = itemColors,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                NavigationDrawerItem(
                    label = { Text(strings.navGallery) },
                    selected = !state.inDashboard && state.currentTab == PublicTab.MEDIA && state.mediaSubTab == MediaSubTab.GALLERY,
                    onClick = { closeAnd { viewModel.navigateToMediaSubTab(MediaSubTab.GALLERY) } },
                    icon = { Icon(Icons.Rounded.PhotoLibrary, contentDescription = null) },
                    colors = itemColors,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                NavigationDrawerItem(
                    label = { Text(strings.navEvents) },
                    selected = !state.inDashboard && state.currentTab == PublicTab.EVENTS,
                    onClick = { closeAnd { viewModel.selectPublicTab(PublicTab.EVENTS) } },
                    icon = { Icon(Icons.Rounded.CalendarMonth, contentDescription = null) },
                    colors = itemColors,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                NavigationDrawerItem(
                    label = { Text(strings.navContact) },
                    selected = !state.inDashboard && state.currentTab == PublicTab.CONTACT,
                    onClick = { closeAnd { viewModel.selectPublicTab(PublicTab.CONTACT) } },
                    icon = { Icon(Icons.Rounded.SupportAgent, contentDescription = null) },
                    colors = itemColors,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )

                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                NavigationDrawerItem(
                    label = { Text(strings.heroCtaJoin, fontWeight = FontWeight.Bold) },
                    selected = false,
                    onClick = { closeAnd { viewModel.openJoinModal() } },
                    icon = { Icon(Icons.Rounded.Badge, contentDescription = null, tint = SaffronPrimary) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.padding(horizontal = 12.dp)
                )

                if (state.currentUser != null) {
                    NavigationDrawerItem(
                        label = { Text(strings.dashboardBtn, fontWeight = FontWeight.Bold) },
                        selected = state.inDashboard,
                        onClick = { closeAnd { viewModel.openDashboard() } },
                        icon = { Icon(Icons.Rounded.Dashboard, contentDescription = null, tint = EmeraldAccent) },
                        colors = itemColors,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                    NavigationDrawerItem(
                        label = { Text(strings.logoutBtn) },
                        selected = false,
                        onClick = { closeAnd { viewModel.logout() } },
                        icon = { Icon(Icons.Rounded.Logout, contentDescription = null) },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                } else {
                    NavigationDrawerItem(
                        label = { Text(strings.heroCtaLogin, fontWeight = FontWeight.Bold) },
                        selected = false,
                        onClick = { closeAnd { viewModel.openLoginModal() } },
                        icon = { Icon(Icons.Rounded.Login, contentDescription = null, tint = RoyalNavy) },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                }
            }
        }
    ) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                CampaignTopBar(
                    strings = strings,
                    language = state.language,
                    currentUser = state.currentUser,
                    showBackToPublic = state.inDashboard,
                    onBackToPublic = { viewModel.exitDashboardToPublic() },
                    onMenuClick = { scope.launch { drawerState.open() } },
                    onToggleLanguage = { viewModel.toggleLanguage() },
                    onAuthAction = {
                        if (state.currentUser != null) {
                            if (state.inDashboard) viewModel.exitDashboardToPublic()
                            else viewModel.openDashboard()
                        } else {
                            viewModel.openLoginModal()
                        }
                    }
                )
            },
            bottomBar = {
                if (!state.inDashboard) {
                    NavigationBar(
                        containerColor = CrispWhite,
                        tonalElevation = 4.dp,
                        modifier = Modifier.navigationBarsPadding()
                    ) {
                        val tabs = listOf(
                            Triple(PublicTab.HOME, strings.navHome, Icons.Rounded.Home to Icons.Outlined.Home),
                            Triple(PublicTab.ABOUT, strings.navAbout, Icons.Rounded.Info to Icons.Outlined.Info),
                            Triple(PublicTab.MEDIA, strings.navMedia, Icons.Rounded.PermMedia to Icons.Outlined.PermMedia),
                            Triple(PublicTab.EVENTS, strings.navEvents, Icons.Rounded.CalendarMonth to Icons.Outlined.CalendarMonth),
                            Triple(PublicTab.CONTACT, strings.navContact, Icons.Rounded.SupportAgent to Icons.Outlined.SupportAgent)
                        )
                        tabs.forEach { (tab, label, iconPair) ->
                            val selected = state.currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectPublicTab(tab) },
                                modifier = Modifier.testTag("bottom_nav_${tab.name.lowercase()}"),
                                icon = {
                                    Icon(
                                        imageVector = if (selected) iconPair.first else iconPair.second,
                                        contentDescription = label
                                    )
                                },
                                label = {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = SaffronPrimary,
                                    selectedTextColor = SaffronPrimary,
                                    indicatorColor = SaffronLight,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (state.inDashboard && state.currentUser != null) {
                    when (state.currentUser!!.role) {
                        UserRole.ADMIN -> AdminDashboardScreen(
                            state = state,
                            onSelectTab = viewModel::selectAdminTab,
                            onQueryChange = viewModel::updateAdminQuery,
                            onBoothFilterChange = viewModel::updateAdminBoothFilter,
                            onOccupationFilterChange = viewModel::updateAdminOccupationFilter,
                            onResetFilters = viewModel::resetAdminFilters,
                            onBulkImportCsv = viewModel::importBoothPresidentsFromCsv,
                            onToggleGrievance = viewModel::toggleGrievanceResolved,
                            onSaveEvent = viewModel::saveEvent,
                            onDeleteEvent = viewModel::deleteEvent,
                            onLogout = viewModel::logout,
                            onShowMessage = viewModel::showMessage
                        )
                        UserRole.BOOTH_PRESIDENT -> BoothPresidentDashboardScreen(
                            state = state,
                            onAddActiveWorker = viewModel::addActiveWorker,
                            onLogout = viewModel::logout
                        )
                        UserRole.MEMBER -> {
                            val member = viewModel.getMemberForCurrentUser()
                            val bp = member?.let { viewModel.getBoothPresidentForBooth(it.boothNumber) }
                            MemberDashboardScreen(
                                state = state,
                                member = member,
                                boothPresident = bp,
                                onLogout = viewModel::logout,
                                onShowMessage = viewModel::showMessage
                            )
                        }
                    }
                } else {
                    when (state.currentTab) {
                        PublicTab.HOME -> HomeScreen(
                            strings = strings,
                            language = state.language,
                            upcomingEvents = state.events,
                            onJoinClick = viewModel::openJoinModal,
                            onLoginClick = viewModel::openLoginModal,
                            onNavigateTab = viewModel::selectPublicTab,
                            onNavigateMedia = viewModel::navigateToMediaSubTab
                        )
                        PublicTab.ABOUT -> AboutScreen(
                            strings = strings,
                            language = state.language,
                            developmentWorks = state.developmentWorks
                        )
                        PublicTab.MEDIA -> MediaHubScreen(
                            strings = strings,
                            language = state.language,
                            activeSubTab = state.mediaSubTab,
                            onSelectSubTab = viewModel::navigateToMediaSubTab,
                            speeches = state.speeches,
                            pressItems = state.pressItems,
                            galleryItems = state.galleryItems
                        )
                        PublicTab.EVENTS -> EventsScreen(
                            strings = strings,
                            language = state.language,
                            events = state.events
                        )
                        PublicTab.CONTACT -> ContactScreen(
                            strings = strings,
                            onSubmitGrievance = viewModel::submitGrievance
                        )
                    }
                }
            }
        }
    }

    // Multi-step Join OTP & Digital Membership Card Modal
    if (state.showJoinModal) {
        JoinMembershipModal(
            state = state,
            onDismiss = viewModel::closeJoinModal,
            onMobileChange = viewModel::updateJoinMobile,
            onSendOtp = viewModel::sendOtp,
            onOtpChange = viewModel::updateJoinOtp,
            onVerifyOtp = viewModel::verifyOtp,
            onPhotoSelected = viewModel::setJoinPhotoUri,
            onSubmitMember = viewModel::submitNewMember,
            onShowMessage = viewModel::showMessage
        )
    }

    // Three-Tier Role-Based Login Modal with Demo Quick-Login
    if (state.showLoginModal) {
        LoginModal(
            strings = strings,
            loginError = state.loginError,
            onSignIn = viewModel::signIn,
            onQuickDemoLogin = viewModel::quickDemoLogin,
            onDismiss = viewModel::closeLoginModal
        )
    }
}
