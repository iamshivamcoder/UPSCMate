package com.example.upscmate.ui.screens.profile

import android.content.ActivityNotFoundException
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.upscmate.ui.components.profile.FieldType
import com.example.upscmate.ui.components.profile.ProfileEditField
import com.example.upscmate.ui.theme.ThemeConfig
import com.example.upscmate.ui.viewmodel.profile.ProfileUiState
import com.example.upscmate.ui.viewmodel.profile.ProfileViewModel
import kotlinx.coroutines.launch
import java.util.Calendar

private val OPTIONAL_SUBJECTS = listOf(
    "Agriculture", "Animal Husbandry & Veterinary Science", "Anthropology", "Botany",
    "Chemistry", "Civil Engineering", "Commerce & Accountancy", "Economics",
    "Electrical Engineering", "Geography", "Geology", "History", "Law", "Management",
    "Mathematics", "Mechanical Engineering", "Medical Science", "Philosophy",
    "Physics", "Political Science & International Relations", "Psychology",
    "Public Administration", "Sociology", "Statistics", "Zoology", "Literature"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    navController: NavController,
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isRefreshing by viewModel.isRefreshing.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val uploadedPhotoUrl by viewModel.uploadedPhotoUrl.collectAsStateWithLifecycle()
    val actionMessage by viewModel.actionMessage.collectAsStateWithLifecycle()

    var initialized by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var photoUrl by remember { mutableStateOf<String?>(null) }
    var examType by remember { mutableStateOf("") }
    var targetYear by remember { mutableStateOf("") }
    var attemptNumber by remember { mutableStateOf("") }
    var optionalSubject by remember { mutableStateOf("") }
    var preparationStage by remember { mutableStateOf("") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var isSaving by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val currentYear = remember { Calendar.getInstance().get(Calendar.YEAR) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            selectedImageUri = uri
            viewModel.uploadProfileImage(uri)
        }
    }

    // Initialize form fields once so in-progress user edits are never overwritten
    LaunchedEffect(userProfile) {
        if (!initialized && userProfile != null) {
            userProfile?.let { profile ->
                name = profile.displayName.orEmpty()
                email = viewModel.getAuthenticatedUserEmail() ?: profile.email.orEmpty()
                photoUrl = profile.photoUrl
                examType = profile.examType.orEmpty()
                targetYear = profile.targetYear?.toString().orEmpty()
                attemptNumber = profile.attemptNumber?.toString().orEmpty()
                optionalSubject = profile.optionalSubject.orEmpty()
                preparationStage = profile.preparationStage.orEmpty()
                initialized = true
            }
        }
    }

    // Update photoUrl cleanly when image upload finishes without touching typed text fields
    LaunchedEffect(uploadedPhotoUrl) {
        uploadedPhotoUrl?.let { newUrl ->
            photoUrl = newUrl
            selectedImageUri = null
            viewModel.clearUploadedPhotoUrl()
        }
    }

    LaunchedEffect(actionMessage) {
        actionMessage?.let { msg ->
            if (!isSaving) {
                snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
                viewModel.clearActionMessage()
            }
        }
    }

    LaunchedEffect(uiState) {
        when (val currentState = uiState) {
            is ProfileUiState.Success -> {
                if (isSaving) {
                    isSaving = false
                    navController.previousBackStackEntry?.savedStateHandle?.set("refresh_profile", true)
                    navController.navigateUp()
                }
            }
            is ProfileUiState.Error -> {
                isSaving = false
                snackbarHostState.showSnackbar(
                    message = currentState.message,
                    duration = SnackbarDuration.Short
                )
                viewModel.resetErrorState()
            }
            else -> Unit
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Edit Profile",
                        color = ThemeConfig.AppColors.focus,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.navigateUp() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = ThemeConfig.AppColors.focus
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ThemeConfig.AppColors.getSurfaceColor(0)
                )
            )
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                contentAlignment = Alignment.BottomEnd,
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                Card(
                    shape = CircleShape,
                    modifier = Modifier
                        .size(116.dp)
                        .clip(CircleShape),
                    colors = CardDefaults.cardColors(
                        containerColor = ThemeConfig.AppColors.focus.copy(alpha = 0.1f)
                    )
                ) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        val displayUri: Any? = selectedImageUri ?: photoUrl?.takeIf { it.isNotBlank() }
                        if (displayUri != null) {
                            AsyncImage(
                                model = ImageRequest.Builder(LocalContext.current)
                                    .data(displayUri)
                                    .crossfade(true)
                                    .build(),
                                contentDescription = "Profile Picture",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.AccountCircle,
                                contentDescription = "Profile Picture",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(10.dp),
                                tint = ThemeConfig.AppColors.focus
                            )
                        }
                        if (isRefreshing) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.35f)),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }
                }
                IconButton(
                    onClick = {
                        try {
                            imagePicker.launch("image/*")
                        } catch (_: ActivityNotFoundException) {
                            scope.launch {
                                snackbarHostState.showSnackbar("No image picker app found on this device")
                            }
                        }
                    },
                    enabled = !isRefreshing,
                    modifier = Modifier
                        .offset(x = (-4).dp, y = (-4).dp)
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(ThemeConfig.AppColors.focus)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Change profile picture",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Basic Information",
                        style = MaterialTheme.typography.titleMedium,
                        color = ThemeConfig.AppColors.focus,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    ProfileEditField(
                        label = "Name",
                        value = name,
                        placeholder = "Enter your full name",
                        onValueChange = { name = it }
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    ProfileEditField(
                        label = "Email",
                        value = email,
                        placeholder = "No email",
                        onValueChange = {},
                        isEditable = false
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "UPSC Details",
                        style = MaterialTheme.typography.titleMedium,
                        color = ThemeConfig.AppColors.study,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    ProfileEditField(
                        label = "Target Exam",
                        value = examType,
                        placeholder = "Select target exam",
                        onValueChange = { examType = it },
                        options = listOf("Civil Services Exam", "IFS Exam", "State Services", "Other UPSC Exam"),
                        fieldType = FieldType.DROPDOWN
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    ProfileEditField(
                        label = "Exam Year",
                        value = targetYear,
                        placeholder = "Select year",
                        onValueChange = { targetYear = it },
                        options = (currentYear..(currentYear + 5)).map { it.toString() },
                        fieldType = FieldType.DROPDOWN
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    ProfileEditField(
                        label = "Attempt Number",
                        value = attemptNumber,
                        placeholder = "Select attempt",
                        onValueChange = { attemptNumber = it },
                        options = (1..10).map { it.toString() },
                        fieldType = FieldType.DROPDOWN
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    ProfileEditField(
                        label = "Optional Subject",
                        value = optionalSubject,
                        placeholder = "Select optional subject",
                        onValueChange = { optionalSubject = it },
                        options = OPTIONAL_SUBJECTS,
                        fieldType = FieldType.DROPDOWN
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    ProfileEditField(
                        label = "Preparation Stage",
                        value = preparationStage,
                        placeholder = "Select stage",
                        onValueChange = { preparationStage = it },
                        options = listOf("Beginner", "Intermediate", "Advanced", "Revision", "Test Series"),
                        fieldType = FieldType.DROPDOWN
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            val buttonLoading = isSaving || uiState is ProfileUiState.Loading
            Button(
                onClick = {
                    if (name.isBlank()) {
                        scope.launch {
                            snackbarHostState.showSnackbar(
                                message = "Name cannot be empty",
                                duration = SnackbarDuration.Short
                            )
                        }
                        return@Button
                    }
                    isSaving = true
                    viewModel.updateBasicProfile(
                        displayName = name,
                        photoUrl = photoUrl,
                        examType = examType,
                        targetYear = targetYear.toIntOrNull(),
                        attemptNumber = attemptNumber.toIntOrNull(),
                        preparationStage = preparationStage,
                        optionalSubject = optionalSubject.ifBlank { null }
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                enabled = !buttonLoading && !isRefreshing && name.isNotBlank(),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ThemeConfig.AppColors.focus,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                )
            ) {
                AnimatedContent(
                    targetState = buttonLoading,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "save_profile_btn"
                ) { loading ->
                    if (loading) {
                        androidx.compose.foundation.layout.Row(verticalAlignment = Alignment.CenterVertically) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Saving...")
                        }
                    } else {
                        Text(
                            "Save Changes",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}