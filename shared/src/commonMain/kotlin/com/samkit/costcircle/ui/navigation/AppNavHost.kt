package com.samkit.costcircle.ui.navigation

import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import androidx.navigation3.runtime.NavKey
import androidx.savedstate.serialization.SavedStateConfiguration
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclassesOfSealed
import com.samkit.costcircle.data.auth.session.SessionManager
import com.samkit.costcircle.ui.screens.addExpense.AddExpenseScreen
import com.samkit.costcircle.ui.screens.auth.LoginScreen
import com.samkit.costcircle.ui.screens.auth.LoginViewModel
import com.samkit.costcircle.ui.screens.groupDetails.GroupDetailsScreen
import com.samkit.costcircle.ui.screens.main.MainScaffold
import com.samkit.costcircle.ui.screens.newGroupAddition.NewGroupAdditionScreen
import org.koin.compose.viewmodel.koinViewModel

// Non-Android targets need the NavKey serializers registered explicitly.
@OptIn(ExperimentalSerializationApi::class)
private val navConfig = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) { subclassesOfSealed<Destination>() }
    }
}

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    sessionManager: SessionManager = org.koin.compose.koinInject()

) {
    val startDestination = remember {
        if (sessionManager.isLoggedIn()) {
            Destination.Main
        } else {
            Destination.Login
        }
    }

    val backstack = rememberNavBackStack(navConfig, startDestination)

    val authViewModel : LoginViewModel = koinViewModel()
        NavDisplay(
            backStack = backstack,
            onBack = { backstack.removeLastOrNull() },
            entryProvider = entryProvider {
                entry<Destination.Login> { key ->
                    LoginScreen(
                        viewModel = authViewModel,
                        onLoginSuccess = {
                            backstack.clear()
                            backstack.add(Destination.Main)
                        }
                    )
                }
                entry<Destination.Main> { key ->
                    MainScaffold(
                        onLogout = {
                            sessionManager.clear()
                            backstack.clear()
                            backstack.add(Destination.Login)
                        },
                        onAddExpenseClick = {
                            backstack.add(Destination.AddExpense)
                        },
                        onGroupClick = { groupId, groupName ->
                            backstack.add(
                                Destination.GroupDetails(
                                    groupId = groupId,
                                    groupName = groupName
                                )
                            )
                        },
                        onAddGroupClick = {
                            backstack.add(Destination.AddNewGroup)
                        }
                    )
                }
                entry<Destination.GroupDetails> { key ->
                    GroupDetailsScreen(
                        groupName = key.groupName,
                        groupId = key.groupId,
                        onBack = {
                            backstack.removeLastOrNull()
                        },
                        NavigateToAddExpense = {
                            backstack.add(Destination.AddExpense)
                        }
                    )
                }

                entry<Destination.AddExpense> {
                    AddExpenseScreen(
                        onClose = {
                            backstack.removeLastOrNull()
                        }
                    )
                }
                entry<Destination.AddNewGroup> {
                    NewGroupAdditionScreen(
                        onBack = {
                            backstack.removeLastOrNull()
                        }
                    )
                }
            },
            transitionSpec = {
                slideInHorizontally(
                    initialOffsetX = { it }
                ) togetherWith slideOutHorizontally(
                    targetOffsetX = { -it }
                )
            },
            popTransitionSpec = {
                slideInHorizontally(
                    initialOffsetX = { it }
                ) togetherWith slideOutHorizontally(
                    targetOffsetX = { -it }
                )
            },
            predictivePopTransitionSpec = {
                slideInHorizontally(
                    initialOffsetX = { it }
                ) togetherWith slideOutHorizontally(
                    targetOffsetX = { -it }
                )
            }
        )
    }
