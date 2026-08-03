package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserRole
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.DriverHomeScreen
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.IncidentListScreen
import com.example.ui.screens.PassengerHomeScreen
import com.example.ui.theme.NuevaAmericaTheme
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.SecondaryBlue
import com.example.ui.theme.TextPrimary
import com.example.ui.viewmodel.AppViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            NuevaAmericaTheme {
                var currentScreen by remember { mutableStateOf("HOME") }
                val currentUser by viewModel.currentUser.collectAsState()
                val currentRole = currentUser?.role ?: UserRole.PASSENGER

                Scaffold(
                    bottomBar = {
                        RoleSwitchBottomBar(
                            currentRole = currentRole,
                            onRoleSelect = { role ->
                                viewModel.switchRole(role)
                                currentScreen = "HOME"
                            }
                        )
                    },
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        when (currentScreen) {
                            "FAVORITES" -> FavoritesScreen(
                                viewModel = viewModel,
                                onBack = { currentScreen = "HOME" }
                            )
                            "INCIDENTS" -> IncidentListScreen(
                                viewModel = viewModel,
                                onBack = { currentScreen = "HOME" }
                            )
                            else -> {
                                when (currentRole) {
                                    UserRole.PASSENGER -> PassengerHomeScreen(
                                        viewModel = viewModel,
                                        onNavigateToFavorites = { currentScreen = "FAVORITES" },
                                        onNavigateToIncidents = { currentScreen = "INCIDENTS" }
                                    )
                                    UserRole.DRIVER -> DriverHomeScreen(
                                        viewModel = viewModel
                                    )
                                    UserRole.ADMIN -> AdminDashboardScreen(
                                        viewModel = viewModel
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RoleSwitchBottomBar(
    currentRole: UserRole,
    onRoleSelect: (UserRole) -> Unit
) {
    Surface(
        color = Color.White,
        shadowElevation = 12.dp,
        modifier = Modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "CAMBIAR ROL EN TIEMPO REAL (MODO DEMO)",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryBlue,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                RoleTabButton(
                    label = "Pasajero",
                    icon = Icons.Default.Person,
                    isSelected = (currentRole == UserRole.PASSENGER),
                    onClick = { onRoleSelect(UserRole.PASSENGER) },
                    testTag = "role_passenger_button",
                    modifier = Modifier.weight(1f)
                )

                RoleTabButton(
                    label = "Chofer GPS",
                    icon = Icons.Default.DirectionsBus,
                    isSelected = (currentRole == UserRole.DRIVER),
                    onClick = { onRoleSelect(UserRole.DRIVER) },
                    testTag = "role_driver_button",
                    modifier = Modifier.weight(1f)
                )

                RoleTabButton(
                    label = "Admin",
                    icon = Icons.Default.AdminPanelSettings,
                    isSelected = (currentRole == UserRole.ADMIN),
                    onClick = { onRoleSelect(UserRole.ADMIN) },
                    testTag = "role_admin_button",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun RoleTabButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (isSelected) PrimaryBlue else Color(0xFFF1F5F9),
        modifier = modifier.testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (isSelected) Color.White else TextPrimary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                color = if (isSelected) Color.White else TextPrimary,
                fontSize = 12.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
            )
        }
    }
}
