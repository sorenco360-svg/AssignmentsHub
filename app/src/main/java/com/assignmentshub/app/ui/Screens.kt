package com.assignmentshub.app.ui

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.assignmentshub.app.auth.AuthManager
import com.assignmentshub.app.data.Catalog
import com.assignmentshub.app.data.Institute
import com.assignmentshub.app.downloads.Downloader
import com.assignmentshub.app.downloads.DownloadsStore
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val PagePadding = PaddingValues(16.dp)

private fun instituteColors(id: String): Pair<Color, Color> = when (id) {
    "ignou" -> Color(0xFF4338CA) to Color(0xFF6366F1)
    else -> Color(0xFF0F766E) to Color(0xFF0D9488)
}

private fun instituteIcon(id: String): ImageVector = when (id) {
    "ignou" -> Icons.Filled.School
    else -> Icons.Filled.AccountBalance
}

private fun plural(n: Int, word: String) = "$n $word" + if (n == 1) "" else "s"

// ---------- Sign in ----------

@Composable
fun LoginScreen(onSignedIn: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    Column(
        Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier.size(120.dp).clip(RoundedCornerShape(32.dp)).background(Indigo),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Filled.Download, contentDescription = "AssignmentsHub logo", tint = Color.White, modifier = Modifier.size(60.dp))
        }
        Spacer(Modifier.height(16.dp))
        Text("AssignmentsHub", fontSize = 30.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Text(
            "Find and download study material for your courses.",
            color = Gray, fontSize = 16.sp, textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(40.dp))
        OutlinedButton(
            onClick = {
                busy = true
                error = null
                scope.launch {
                    val result = AuthManager.signIn(ctx)
                    busy = false
                    result.onSuccess { onSignedIn() }
                        .onFailure { error = it.message ?: "Sign-in failed. Please try again." }
                }
            },
            enabled = !busy,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        ) {
            Text("G", color = Color(0xFF4285F4), fontWeight = FontWeight.Bold, fontSize = 18.sp)
            Spacer(Modifier.width(8.dp))
            Text(if (busy) "Signing in…" else "Continue with Google", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
        error?.let {
            Spacer(Modifier.height(12.dp))
            Text(it, color = MaterialTheme.colorScheme.error, fontSize = 13.sp, textAlign = TextAlign.Center)
        }
        Spacer(Modifier.height(12.dp))
        Text(
            "Sign in with your Google account. We never see your password.",
            color = Gray, fontSize = 13.sp, textAlign = TextAlign.Center,
        )
    }
}

// ---------- Home: institutes ----------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(onInstitute: (String) -> Unit) {
    var query by remember { mutableStateOf("") }
    val shown = Catalog.institutes.filter {
        it.name.contains(query, true) || it.fullName.contains(query, true)
    }
    LazyColumn(contentPadding = PagePadding, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Column {
                    Text("Welcome back", color = Gray, fontSize = 14.sp)
                    Text("Your courses", fontSize = 26.sp, fontWeight = FontWeight.Bold)
                }
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search courses") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        items(shown, key = { it.id }) { inst -> InstituteCard(inst) { onInstitute(inst.id) } }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InstituteCard(inst: Institute, onClick: () -> Unit) {
    val (a, b) = instituteColors(inst.id)
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Border),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(
            Modifier.fillMaxWidth().height(150.dp).background(Brush.linearGradient(listOf(a, b))),
            contentAlignment = Alignment.Center,
        ) {
            Icon(instituteIcon(inst.id), contentDescription = null, tint = Color.White, modifier = Modifier.size(72.dp))
        }
        Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(inst.name, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(inst.fullName, fontSize = 14.sp, color = Gray)
            Text(plural(inst.courses.size, "course"), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Indigo)
        }
    }
}

// ---------- Institute: courses ----------

@Composable
fun InstituteScreen(instituteId: String, onBack: () -> Unit, onCourse: (String) -> Unit) {
    val inst = Catalog.institute(instituteId) ?: return
    LazyColumn(contentPadding = PagePadding, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Banner(inst.name, inst.fullName, instituteIcon(inst.id), instituteColors(inst.id), onBack = onBack)
            Spacer(Modifier.height(16.dp))
            SectionHeader("Courses", "${inst.courses.size} available")
            Spacer(Modifier.height(2.dp))
        }
        items(inst.courses, key = { it.code }) { c ->
            RowCard(
                badge = c.code,
                title = c.name,
                meta = if (c.subjects.isEmpty()) "Subjects coming soon" else plural(c.subjects.size, "subject"),
                onClick = { onCourse(c.code) },
            )
        }
    }
}

// ---------- Course: subjects ----------

@Composable
fun SubjectsScreen(instituteId: String, courseCode: String, onBack: () -> Unit, onSubject: (String) -> Unit) {
    val inst = Catalog.institute(instituteId) ?: return
    val course = Catalog.course(instituteId, courseCode) ?: return
    LazyColumn(contentPadding = PagePadding, verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Banner(
                title = course.code,
                subtitle = course.name,
                icon = Icons.Filled.FavoriteBorder.takeIf { course.code == "DECE" } ?: instituteIcon(inst.id),
                colors = instituteColors(inst.id),
                label = inst.name,
                onBack = onBack,
            )
            Spacer(Modifier.height(16.dp))
            SectionHeader("Subjects", plural(course.subjects.size, "subject"))
            Spacer(Modifier.height(2.dp))
        }
        if (course.subjects.isEmpty()) {
            item { Text("Subjects for this course will be added soon.", color = Gray, fontSize = 14.sp) }
        }
        items(course.subjects, key = { it.code }) { s ->
            RowCard(
                badge = s.code,
                title = s.name,
                meta = if (s.hasAssignment) "${s.credits} credits · Compulsory assignment"
                else "${s.credits} credits · Project report / internship file · No assignment",
                onClick = if (s.hasAssignment) ({ onSubject(s.code) }) else null,
            )
        }
    }
}

// ---------- Subject: assignment files ----------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssignmentsScreen(
    subjectCode: String,
    onBack: () -> Unit,
    onOpen: (String) -> Unit,
    snackbar: SnackbarHostState,
) {
    val (inst, _, subject) = Catalog.locate(subjectCode) ?: return
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var filter by remember { mutableStateOf("All") }
    val shown = subject.files.filter { filter == "All" || it.kind == filter }

    LazyColumn(contentPadding = PagePadding, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
                Column {
                    Text("${inst.name} · ${subject.code}", color = Gray, fontSize = 13.sp)
                    Text(subject.name, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("All", "Theory", "Practical").forEach {
                    FilterChip(selected = filter == it, onClick = { filter = it }, label = { Text(it) })
                }
            }
        }
        item {
            Surface(shape = RoundedCornerShape(14.dp), color = Tint) {
                Text(
                    "Compulsory assignment · Theory + practical exercises · ${subject.credits} credits",
                    color = Color(0xFF3730A3), fontSize = 14.sp, modifier = Modifier.padding(14.dp),
                )
            }
        }
        items(shown, key = { it.id }) { f ->
            Card(
                onClick = { onOpen(f.id) },
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Border),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(f.kind, color = Indigo, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        Text(f.title, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        Text(f.sizeLabel, color = Gray, fontSize = 13.sp)
                    }
                    FilledTonalIconButton(onClick = {
                        Downloader.enqueue(ctx, f)
                        scope.launch { snackbar.showSnackbar("Downloading ${f.fileName}") }
                    }) { Icon(Icons.Filled.Download, contentDescription = "Download ${f.fileName}") }
                }
            }
        }
    }
}

// ---------- Assignment detail ----------

@Composable
fun DetailScreen(fileId: String, onBack: () -> Unit, onDownloaded: () -> Unit) {
    val file = Catalog.file(fileId) ?: return
    val (inst, course, subject) = Catalog.locate(file.subjectCode) ?: return
    val ctx = LocalContext.current

    Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
        IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back") }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(shape = RoundedCornerShape(999.dp), color = Tint) {
                Text(file.kind, color = Indigo, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
            }
            Text(file.title, fontSize = 26.sp, fontWeight = FontWeight.Bold)
            Text("${file.kind} part of ${subject.code}, ${subject.name}.", color = Gray, fontSize = 16.sp)
        }
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Border),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(Tint), contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.Description, contentDescription = null, tint = Indigo)
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(file.fileName, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                    Text(file.sizeLabel, fontSize = 13.sp, color = Gray)
                }
            }
        }
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Border),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column {
                DetailRow("Course", "${inst.name} · ${course.code}")
                HorizontalDivider(color = Border)
                DetailRow("Subject", "${subject.code} · ${subject.credits} credits")
            }
        }
        Spacer(Modifier.weight(1f))
        Button(
            onClick = {
                Downloader.enqueue(ctx, file)
                onDownloaded()
            },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        ) {
            Icon(Icons.Filled.Download, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Download", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(Modifier.fillMaxWidth().padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, color = Gray, fontSize = 14.sp)
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.End)
    }
}

// ---------- Downloads ----------

@Composable
fun DownloadsScreen() {
    val ctx = LocalContext.current
    var items by remember { mutableStateOf(DownloadsStore.list(ctx)) }
    var tick by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            tick++
        }
    }
    LazyColumn(contentPadding = PagePadding, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item { Text("Downloads", fontSize = 26.sp, fontWeight = FontWeight.Bold) }
        if (items.isEmpty()) {
            item { Text("Nothing downloaded yet.", color = Gray, fontSize = 14.sp) }
        }
        items(items, key = { it.id }) { e ->
            val st = remember(tick, e.id) { Downloader.status(ctx, e.id) }
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, Border),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(Tint), contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.Description, contentDescription = null, tint = Indigo)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(e.fileName, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        when {
                            st == null -> Text("No longer available", fontSize = 13.sp, color = Gray)
                            st.running -> {
                                val p = st.progress
                                Text(if (p == null) "Downloading…" else "Downloading · ${(p * 100).toInt()}%", fontSize = 13.sp, color = Gray)
                                Spacer(Modifier.height(6.dp))
                                if (p == null) LinearProgressIndicator(Modifier.fillMaxWidth())
                                else LinearProgressIndicator(progress = { p }, modifier = Modifier.fillMaxWidth())
                            }
                            st.done -> Text("Downloaded · ${e.title}", fontSize = 13.sp, color = Gray)
                            else -> Text("Download failed", fontSize = 13.sp, color = MaterialTheme.colorScheme.error)
                        }
                    }
                    if (st?.done == true) {
                        TextButton(onClick = { Downloader.open(ctx, e.id) }) { Text("Open") }
                    }
                    IconButton(onClick = {
                        Downloader.remove(ctx, e.id)
                        items = DownloadsStore.list(ctx)
                    }) { Icon(Icons.Filled.Delete, contentDescription = "Delete ${e.fileName}", tint = Gray) }
                }
            }
        }
    }
}

// ---------- Profile ----------

@Composable
fun ProfileScreen(onSignedOut: () -> Unit) {
    val ctx: Context = LocalContext.current
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Profile", fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text(AuthManager.displayName(ctx).ifBlank { "Signed in" }, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        Text(AuthManager.email(ctx), color = Gray, fontSize = 14.sp)
        Spacer(Modifier.height(12.dp))
        OutlinedButton(
            onClick = {
                AuthManager.signOut(ctx)
                onSignedOut()
            },
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
        ) { Text("Sign out", fontSize = 16.sp, fontWeight = FontWeight.SemiBold) }
    }
}
