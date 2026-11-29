package com.example.edittextsrollselectionbug

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.edittextsrollselectionbug.ui.theme.EditTextSrollSelectionBugTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EditTextSrollSelectionBugTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->

                    val fakeText =
                        "Lorem ipsum dolor sit amet, consectetur adipiscing elit".repeat(50)
                    val textFields = List(10) { rememberTextFieldState(fakeText) }

                    val scrollState = rememberScrollState()

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .consumeWindowInsets(innerPadding)
                            // imePadding must be applied to the viewport (before verticalScroll),
                            // otherwise the area hidden by the keyboard is considered "visible"
                            // and nothing gets scrolled above it.
                            .imePadding()
                            .verticalScroll(scrollState)
                            .padding(12.dp)
                    ) {
                        textFields.forEachIndexed { index, state ->
                            val selectionAutoScroll = rememberSelectionAutoScroll(state)
                            OutlinedTextField(
                                state = state,
                                label = { Text("Field${index + 1}") },
                                onTextLayout = selectionAutoScroll.onTextLayout,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                                    .then(selectionAutoScroll.modifier)
                            )
                        }
                    }
                }
            }
        }
    }
}
