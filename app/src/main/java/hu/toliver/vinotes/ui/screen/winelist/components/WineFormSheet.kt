package hu.toliver.vinotes.ui.screen.winelist.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import hu.toliver.vinotes.R
import hu.toliver.vinotes.domain.WineYears
import hu.toliver.vinotes.domain.model.Wine
import hu.toliver.vinotes.domain.model.enums.WineColour
import hu.toliver.vinotes.domain.model.enums.WineSweetness
import kotlinx.coroutines.launch
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WineFormSheet(
    sessionId: Int,
    editingWine: Wine?,
    onSave: (Wine, Boolean) -> Unit,
    onDelete: (Wine) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    var allowSheetHide by remember { mutableStateOf(false) }
    var showDiscardDialog by rememberSaveable { mutableStateOf(false) }

    val isEdit = editingWine != null
    val isNew = !isEdit
    val formKey = sessionId to (editingWine?.id ?: "new")

    var name by rememberSaveable(formKey) { mutableStateOf(editingWine?.name ?: "") }
    var producer by rememberSaveable(formKey) { mutableStateOf(editingWine?.producer ?: "") }
    var year by rememberSaveable(formKey) { mutableStateOf(editingWine?.year?.toString() ?: "") }
    var grape by rememberSaveable(formKey) { mutableStateOf(editingWine?.grape ?: "") }
    var isCuvee by rememberSaveable(formKey) { mutableStateOf(editingWine?.isCuvee ?: false) }
    var cuveeText by rememberSaveable(formKey) { mutableStateOf(editingWine?.cuveeComponents?.joinToString(", ") ?: "") }
    var selectedColour by rememberSaveable(formKey) { mutableStateOf(editingWine?.colour ?: WineColour.RED) }
    var country by rememberSaveable(formKey) { mutableStateOf(editingWine?.country ?: "") }
    var region by rememberSaveable(formKey) { mutableStateOf(editingWine?.region ?: "") }
    var alcoholText by rememberSaveable(formKey) { mutableStateOf(editingWine?.alcoholPercentage?.toString() ?: "") }
    var description by rememberSaveable(formKey) { mutableStateOf(editingWine?.description ?: "") }

    var showDeleteDialog by rememberSaveable(formKey) { mutableStateOf(false) }
    var showYearError by rememberSaveable(formKey) { mutableStateOf(false) }

    val isDirty = isWineFormDirty(
        editingWine = editingWine,
        name = name,
        producer = producer,
        year = year,
        grape = grape,
        isCuvee = isCuvee,
        cuveeText = cuveeText,
        selectedColour = selectedColour,
        country = country,
        region = region,
        alcoholText = alcoholText,
        description = description,
    )

    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        confirmValueChange = { newValue ->
            if (newValue == SheetValue.Hidden && isDirty && !allowSheetHide) {
                false
            } else {
                true
            }
        },
    )

    fun performDismiss() {
        scope.launch {
            allowSheetHide = true
            sheetState.hide()
            allowSheetHide = false
            onDismiss()
        }
    }

    fun requestDismiss() {
        if (isDirty) {
            showDiscardDialog = true
        } else {
            performDismiss()
        }
    }

    ModalBottomSheet(
        onDismissRequest = { requestDismiss() },
        sheetState = sheetState,
        modifier = modifier,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = if (isNew) stringResource(R.string.add_new_wine) else stringResource(
                            R.string.edit_wine
                        ),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    IconButton(onClick = { requestDismiss() }) {
                        Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.close))
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(stringResource(R.string.wine_name_req)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
            }

            item {
                OutlinedTextField(
                    value = producer,
                    onValueChange = { producer = it },
                    label = { Text(stringResource(R.string.producer_req)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
            }

            item {
                val yearErrorMessage = stringResource(
                    R.string.invalid_wine_year,
                    WineYears.MIN_YEAR,
                    WineYears.maxYear(),
                )
                OutlinedTextField(
                    value = year,
                    onValueChange = {
                        year = filterWineYearInput(it)
                        showYearError = false
                    },
                    label = { Text(stringResource(R.string.year_req)) },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    isError = showYearError,
                    supportingText = if (showYearError) {
                        { Text(yearErrorMessage) }
                    } else {
                        null
                    },
                )
            }

            item {
                OutlinedTextField(
                    value = grape,
                    onValueChange = { grape = it },
                    label = { Text(stringResource(R.string.vine_type_req)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(stringResource(R.string.cuvee_q), style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = isCuvee, onCheckedChange = { isCuvee = it })
                }
            }

            if (isCuvee) {
                item {
                    OutlinedTextField(
                        value = cuveeText,
                        onValueChange = { cuveeText = it },
                        label = { Text(stringResource(R.string.cuvee_ingredient)) },
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = { Text("pl. Merlot, Cabernet Sauvignon") },
                    )
                }
            }

            item {
                WineColourDropdown(
                    selected = selectedColour,
                    onSelect = { selectedColour = it },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            item {
                OutlinedTextField(
                    value = country,
                    onValueChange = { country = it },
                    label = { Text(stringResource(R.string.country)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
            }

            item {
                OutlinedTextField(
                    value = region,
                    onValueChange = { region = it },
                    label = { Text(stringResource(R.string.region)) },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
            }

            item {
                OutlinedTextField(
                    value = alcoholText,
                    onValueChange = { alcoholText = it },
                    label = { Text(stringResource(R.string.alcohol_perc)) },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                )
            }

            item {
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(stringResource(R.string.description)) },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 4,
                    minLines = 3,
                )
            }

            if (isEdit) {
                item {
                    OutlinedButton(
                        onClick = { showDeleteDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = MaterialTheme.colorScheme.error
                        ),
                    ) {
                        Icon(
                            Icons.Outlined.Delete,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.delete_wine))
                    }
                }
            }

            item {
                val isValid = name.isNotBlank() && producer.isNotBlank()
                    && isWineFormYearInRange(year) && grape.isNotBlank()

                Button(
                    onClick = {
                        if (!isWineFormYearInRange(year)) {
                            showYearError = true
                            return@Button
                        }
                        val wine = Wine(
                            id = editingWine?.id ?: UUID.randomUUID().toString(),
                            name = name,
                            producer = producer,
                            year = year.toInt(),
                            grape = grape,
                            isCuvee = isCuvee,
                            cuveeComponents = if (isCuvee) cuveeText.split(",").map { it.trim() } else emptyList(),
                            colour = selectedColour,
                            sugar = 0f,
                            sweetness = WineSweetness.DRY,
                            country = country,
                            region = region,
                            alcoholPercentage = alcoholText.toDoubleOrNull() ?: 0.0,
                            volume = 750,
                            description = description,
                            image = editingWine?.image ?: "",
                        )
                        onSave(wine, isNew)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp),
                    enabled = isValid,
                ) {
                    Text(stringResource(R.string.save))
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }

    if (showDeleteDialog && isEdit) {
        DeleteConfirmDialog(
            wineName = editingWine.name,
            onConfirm = {
                onDelete(editingWine)
                showDeleteDialog = false
                performDismiss()
            },
            onDismiss = { showDeleteDialog = false },
        )
    }

    if (showDiscardDialog) {
        DiscardChangesDialog(
            onConfirm = {
                showDiscardDialog = false
                performDismiss()
            },
            onDismiss = { showDiscardDialog = false },
        )
    }
}