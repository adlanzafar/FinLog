package com.example.finlog

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.finlog.data.GoogleAuthUiClient
import com.example.finlog.presentation.sign_in.SignInScreen
import com.example.finlog.presentation.sign_in.SignInViewModel
import com.example.finlog.presentation.transaction.AddTransactionScreen
import com.example.finlog.presentation.transaction.AnalysisScreen
import com.example.finlog.presentation.transaction.CategoryScreen
import com.example.finlog.presentation.transaction.HistoryScreen // Import Baru
import com.example.finlog.presentation.transaction.TransactionScreen
import com.example.finlog.presentation.transaction.TransactionViewModel
import com.example.finlog.ui.theme.FinLogTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val googleAuthUiClient by lazy {
        GoogleAuthUiClient(context = applicationContext)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            FinLogTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    val transactionViewModel = viewModel<TransactionViewModel>()

                    NavHost(navController = navController, startDestination = "sign_in") {

                        // 1. LOGIN
                        composable("sign_in") {
                            val viewModel = viewModel<SignInViewModel>()
                            val state by viewModel.state.collectAsStateWithLifecycle()

                            LaunchedEffect(key1 = Unit) {
                                if(googleAuthUiClient.getSignedInUser() != null) {
                                    navController.navigate("transaction_list") {
                                        popUpTo("sign_in") { inclusive = true }
                                    }
                                }
                            }

                            val context = applicationContext
                            LaunchedEffect(key1 = state.isSignInSuccessful) {
                                if(state.isSignInSuccessful) {
                                    Toast.makeText(context, "Login Berhasil", Toast.LENGTH_LONG).show()
                                    navController.navigate("transaction_list") {
                                        popUpTo("sign_in") { inclusive = true }
                                    }
                                    viewModel.resetState()
                                }
                            }

                            SignInScreen(
                                state = state,
                                onSignInClick = {
                                    lifecycleScope.launch {
                                        val result = googleAuthUiClient.signIn()
                                        viewModel.onSignInResult(result)
                                    }
                                }
                            )
                        }

                        // 2. DASHBOARD (HARIAN)
                        composable("transaction_list") {
                            val userData = googleAuthUiClient.getSignedInUser()
                            LaunchedEffect(userData) {
                                userData?.userId?.let { transactionViewModel.initData(it) }
                            }

                            TransactionScreen(
                                userData = userData,
                                viewModel = transactionViewModel,
                                onNavigateToAdd = {
                                    transactionViewModel.clearSelectedTransaction()
                                    navController.navigate("add_transaction")
                                },
                                onNavigateToAnalysis = { navController.navigate("analysis") },
                                onNavigateToCategories = { navController.navigate("categories") },
                                onNavigateToHistory = { navController.navigate("history") }, // Navigasi Baru
                                onTransactionClick = { transaction ->
                                    transactionViewModel.selectTransaction(transaction)
                                    navController.navigate("add_transaction")
                                },
                                onSignOut = {
                                    lifecycleScope.launch {
                                        googleAuthUiClient.signOut()
                                        navController.navigate("sign_in") {
                                            popUpTo("transaction_list") { inclusive = true }
                                        }
                                    }
                                }
                            )
                        }

                        // 3. TAMBAH / EDIT
                        composable("add_transaction") {
                            AddTransactionScreen(
                                userData = googleAuthUiClient.getSignedInUser(),
                                viewModel = transactionViewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        // 4. ANALISIS
                        composable("analysis") {
                            AnalysisScreen(
                                viewModel = transactionViewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        // 5. KATEGORI
                        composable("categories") {
                            CategoryScreen(
                                userData = googleAuthUiClient.getSignedInUser(),
                                viewModel = transactionViewModel,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        // 6. HISTORY & SEARCH (BARU)
                        composable("history") {
                            HistoryScreen(
                                userData = googleAuthUiClient.getSignedInUser(),
                                viewModel = transactionViewModel,
                                onBack = { navController.popBackStack() },
                                onTransactionClick = { transaction ->
                                    transactionViewModel.selectTransaction(transaction)
                                    navController.navigate("add_transaction")
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}