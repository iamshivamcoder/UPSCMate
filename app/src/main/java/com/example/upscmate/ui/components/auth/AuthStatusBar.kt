package com.example.upscmate.ui.components.auth

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.upscmate.ui.auth.AuthContext
import com.example.upscmate.ui.auth.rememberAuthState

/**
 * A simple component that displays the current authentication status
 */
@Composable
fun AuthStatusBar(
    authContext: AuthContext,
    modifier: Modifier = Modifier
) {
    val authState by rememberAuthState(authContext)

    Row(
        modifier = modifier.padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (authState.isLoggedIn) {
            Icon(
                imageVector = if (authState.isAnonymous) Icons.Filled.Person else Icons.Filled.VerifiedUser,
                contentDescription = if (authState.isAnonymous) "Anonymous User" else "Verified User",
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                text = if (authState.isAnonymous) 
                    "Anonymous User" 
                else 
                    "Welcome, ${authState.user?.displayName ?: authState.user?.email ?: "User"}",
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = 8.dp)
            )
        } else {
            Text(
                text = "Not logged in",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}