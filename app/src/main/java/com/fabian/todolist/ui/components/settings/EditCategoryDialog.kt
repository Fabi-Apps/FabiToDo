package com.fabian.todolist.ui.components.settings

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fabian.todolist.R
import com.fabian.todolist.ui.SettingsViewModel
import com.fabian.todolist.ui.TaskViewModel
import com.fabian.todolist.util.CATEGORY_COLOR_PALETTE
import com.fabian.todolist.util.CategoryIconCatalog
import com.fabian.todolist.util.getCategoryColor
import com.fabian.todolist.util.getCategoryIconVector

@Composable
fun EditCategoryDialog(
    category: String,
    viewModel: TaskViewModel,
    settingsViewModel: SettingsViewModel,
    onDismiss: () -> Unit
) {
    val colors by settingsViewModel.categoryColors.collectAsStateWithLifecycle()
    val iconsMap by settingsViewModel.categoryIcons.collectAsStateWithLifecycle()
    val categories by settingsViewModel.categories.collectAsStateWithLifecycle()

    var newCategoryName by remember(category) { mutableStateOf(category) }
    var selectedColor by remember(category, colors) {
        mutableStateOf(colors[category] ?: CATEGORY_COLOR_PALETTE.first())
    }
    var selectedIconName by remember(category, iconsMap) {
        mutableStateOf(iconsMap[category] ?: "List")
    }
    var iconSearchQuery by remember { mutableStateOf("") }

    LaunchedEffect(category, colors, iconsMap) {
        colors[category]?.let { selectedColor = it }
        iconsMap[category]?.let { selectedIconName = it }
    }

    var showValidationError by remember(category) { mutableStateOf(false) }

    val trimmedName = newCategoryName.trim()
    val isReservedName = trimmedName.isNotEmpty() &&
        trimmedName != category &&
        com.fabian.todolist.data.SystemCategory.isSystemCategory(trimmedName)
    val isDuplicateName = trimmedName.isNotEmpty() &&
        trimmedName != category &&
        categories.any { it != category && it.equals(trimmedName, ignoreCase = true) }
    val isEmptyError = showValidationError && trimmedName.isEmpty()
    val hasError = isEmptyError || isReservedName || isDuplicateName

    val filteredIcons = remember(iconSearchQuery) {
        CategoryIconCatalog.searchIcons(iconSearchQuery)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = stringResource(R.string.edit_category),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 480.dp)
                    .animateContentSize(animationSpec = spring(stiffness = Spring.StiffnessMediumLow))
            ) {
                OutlinedTextField(
                    value = newCategoryName,
                    onValueChange = {
                        newCategoryName = it
                        if (showValidationError) showValidationError = false
                    },
                    label = { Text(stringResource(R.string.list_name)) },
                    singleLine = true,
                    isError = hasError,
                    supportingText = if (hasError) {
                        {
                            val msgRes = when {
                                isEmptyError -> R.string.category_error_empty
                                isReservedName -> R.string.category_error_reserved
                                else -> R.string.category_error_duplicate
                            }
                            Text(text = stringResource(msgRes))
                        }
                    } else null,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Live Preview Card
                val targetPreviewColor = getCategoryColor(newCategoryName, selectedColor)
                val previewColor by animateColorAsState(
                    targetValue = targetPreviewColor,
                    animationSpec = tween(durationMillis = 220),
                    label = "EditCategoryPreviewColor"
                )
                val previewIcon = getCategoryIconVector(newCategoryName, selectedIconName)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = previewColor.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, previewColor.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(previewColor.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = previewIcon,
                                contentDescription = null,
                                tint = previewColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = if (newCategoryName.isBlank()) category else newCategoryName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Color Selector
                Text(
                    text = stringResource(R.string.category_color),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(CATEGORY_COLOR_PALETTE.size) { index ->
                        val colorInt = CATEGORY_COLOR_PALETTE[index]
                        val isSelected = selectedColor == colorInt
                        val swatchScale by animateFloatAsState(
                            targetValue = if (isSelected) 1.1f else 1f,
                            animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium),
                            label = "EditColorSwatchScale"
                        )
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .graphicsLayer {
                                    scaleX = swatchScale
                                    scaleY = swatchScale
                                }
                                .clip(CircleShape)
                                .background(Color(colorInt))
                                .border(
                                    width = if (isSelected) 3.dp else 0.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.onSurface else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { selectedColor = colorInt },
                            contentAlignment = Alignment.Center
                        ) {
                            androidx.compose.animation.AnimatedVisibility(
                                visible = isSelected,
                                enter = fadeIn(tween(150)) + scaleIn(initialScale = 0.7f),
                                exit = fadeOut(tween(120)) + scaleOut(targetScale = 0.7f)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Icon Selector with Search
                Text(
                    text = stringResource(R.string.category_icon_count, stringResource(R.string.category_icon), CategoryIconCatalog.ENTRIES.size),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = iconSearchQuery,
                    onValueChange = { iconSearchQuery = it },
                    placeholder = { Text(stringResource(R.string.search_icon_placeholder)) },
                    singleLine = true,
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    trailingIcon = {
                        if (iconSearchQuery.isNotEmpty()) {
                            IconButton(onClick = { iconSearchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 44.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    items(filteredIcons.size) { idx ->
                        val (name, vector) = filteredIcons[idx]
                        val isSelected = selectedIconName == name
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                )
                                .border(
                                    width = if (isSelected) 1.5.dp else 0.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { selectedIconName = name },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = vector,
                                contentDescription = name,
                                tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (trimmedName.isEmpty()) {
                        showValidationError = true
                        return@Button
                    }
                    if (isReservedName || isDuplicateName) {
                        return@Button
                    }
                    if (trimmedName != category) {
                        settingsViewModel.renameCategory(category, trimmedName)
                    }
                    settingsViewModel.setCategoryColor(trimmedName, selectedColor)
                    settingsViewModel.setCategoryIcon(trimmedName, selectedIconName)
                    onDismiss()
                },
                enabled = !isReservedName && !isDuplicateName
            ) {
                Text(stringResource(R.string.accept), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel))
            }
        }
    )
}
