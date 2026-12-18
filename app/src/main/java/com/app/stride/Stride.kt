package com.app.stride

import android.Manifest
import android.content.Context
import android.content.Intent
import android.icu.util.Calendar
import android.provider.Settings
import android.widget.Toast
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.navigation.NavController
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.DateRangePickerState
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.TimePickerState
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.saveable.rememberSaveable
import java.text.SimpleDateFormat
import java.util.Date
import androidx.compose.ui.platform.LocalLocale

val bgLight = 0xFFF7F5F0
val fgLight = 0xFF1C1B19

val bgDark = 0xFF161513
val fgDark = 0xFFEDEAE3

data class StrideDataClass (
    val id: Int,
    val name: String,
    val startTime: String,
    val endTime: String,
    val startDate: Long?,
    val endDate: Long?,
    val isEditing: Boolean = false,
    var address: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null
)

@Composable
fun Stride(
    locationUtils: LocationUtils,
    viewModel: LocationViewModel,
    navController: NavController,
    context: Context
) {

    var strides by viewModel::strides
    var name by viewModel::name

    var startTime by viewModel::startTime
    var endTime by viewModel::endTime

    var startDate by viewModel::startDate
    var endDate by viewModel::endDate

    var showInput by rememberSaveable { mutableStateOf(false) }

    var showTimePicker by remember { mutableStateOf(false) }
    val currentTime = Calendar.getInstance()
    var pickingStart by remember { mutableStateOf(true) }

    val timePickerState = rememberTimePickerState(
        initialHour = currentTime.get(Calendar.HOUR_OF_DAY),
        initialMinute = currentTime.get(Calendar.MINUTE)
    )

    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDateRangePickerState()
    val dateFormat = SimpleDateFormat("dd-MM-yyyy", LocalLocale.current.platformLocale)

    val displayStart = startDate?.let { dateFormat.format(Date(it)) } ?: ""
    val displayEnd = endDate?.let { dateFormat.format(Date(it)) } ?: ""

    val bgAccent = if (isSystemInDarkTheme()) Color(bgDark) else Color(bgLight)
    val fgAccent  = if (isSystemInDarkTheme()) Color(fgDark) else Color(fgLight)

    var editingId by rememberSaveable { mutableStateOf<Int?>(null) }

    val requestPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
        onResult = { permissions ->
            if (permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true || permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true){
                locationUtils.requestLocationUpdates(viewModel = viewModel)
            } else {
                val rationaleRequired = ActivityCompat.shouldShowRequestPermissionRationale(
                    context as MainActivity,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
                if (rationaleRequired){
                    Toast.makeText(
                        context,
                        "Location permission is required for this!",
                        Toast.LENGTH_LONG
                    ).show()
                } else {
                    Toast.makeText(
                        context,
                        "Location permission is required for this, Please enable it in settings!",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    )

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = bgAccent,
        contentColor = fgAccent
    ) {
        Column (modifier = Modifier.padding(16.dp, 64.dp, 16.dp, 16.dp)) {

            Text(
                "Strides",
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 6.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (strides.isEmpty()){
                NoStride(modifier = Modifier.weight(1f))
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(strides){ item ->
                        ListColumn(
                            item,
                            {
                                name = item.name
                                startTime = item.startTime
                                endTime = item.endTime
                                startDate = item.startDate
                                endDate = item.endDate
                                viewModel.address = item.address
                                editingId = item.id
                                showInput = true
                                viewModel.pickedLocation = item.latitude?.let { lat ->
                                    item.longitude?.let {lng -> LocationData(lat, lng)}
                                }
                            },
                            {
                                strides = strides.filter {it.id != item.id}
                            }
                        )
                    }
                }
            }

            if (showInput){
                StrideForm(
                    name,
                    viewModel,

                    startTime,
                    endTime,
                    pickingStart,
                    showTimePicker,
                    timePickerState,

                    displayStart,
                    displayEnd,
                    showDatePicker,
                    datePickerState,

                    locationUtils,
                    navController,
                    requestPermissionLauncher,
                    context,

                    onDismiss = { showInput = false; editingId = null },
                    onConfirm = {
                        if (editingId == null){
                            viewModel.addStride()
                        } else {
                            strides = strides.map {
                                if (it.id == editingId) it.copy(
                                    name = name,
                                    startTime = startTime,
                                    endTime = endTime,
                                    startDate = startDate,
                                    endDate = endDate,
                                    address = viewModel.address,
                                    latitude = viewModel.pickedLocation?.latitude ?: it.latitude,
                                    longitude = viewModel.pickedLocation?.longitude ?: it.longitude
                                ) else it
                            }
                        }
                    },
                    onNameChange = { name = it },
                    updateShowTimePicker = { showTimePicker = it },
                    updatePickingStart = { pickingStart = it },
                    updateShowDatePicker = { showDatePicker = it },

                    updateStartTime = { startTime = it },
                    updateEndTime = { endTime = it },
                    updateStartDate = { startDate = it },
                    updateEndDate = { endDate = it },

                    isEditingForm = editingId != null
                )
            }

            Box (modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = {
                        name = ""
                        startTime = "Start"
                        endTime = "End"
                        startDate = null
                        endDate = null
                        viewModel.address = ""
                        editingId = null
                        showInput = true
                        viewModel.pickedLocation = null
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = fgAccent,
                        contentColor = bgAccent
                    )
                ){
                    Text("Add")
                }
            }
        }
    }
}

@Composable
fun StrideForm (
    name: String,
    viewModel: LocationViewModel,

    startTime: String,
    endTime: String,
    pickingStart: Boolean,
    showTimePicker: Boolean,
    timePickerState: TimePickerState,

    displayStart: String,
    displayEnd: String,
    showDatePicker: Boolean,
    datePickerState: DateRangePickerState,

    locationUtils: LocationUtils,
    navController: NavController,
    requestPermissionLauncher: ManagedActivityResultLauncher<Array<String>, Map<String, Boolean>>,
    context: Context,

    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    onNameChange: (it: String) -> Unit,
    updateShowTimePicker: (state: Boolean) -> Unit,
    updatePickingStart: (state: Boolean) -> Unit,
    updateShowDatePicker: (state: Boolean) -> Unit,

    updateStartTime: (value: String) -> Unit,
    updateEndTime: (value: String) -> Unit,
    updateStartDate: (value: Long?) -> Unit,
    updateEndDate: (value: Long?) -> Unit,

    isEditingForm: Boolean = false
){
    val bgAccent = if (isSystemInDarkTheme()) Color(bgDark) else Color(bgLight)
    val fgAccent = if (isSystemInDarkTheme()) Color(fgDark) else Color(fgLight)

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Row {
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = fgAccent,
                        contentColor = bgAccent
                    )
                ){
                    Text("Cancel")
                }

                Spacer(modifier = Modifier.width(8.dp))

                Button(
                    onClick = {
                        if (name.isNotBlank()){
                            onConfirm()
                            onDismiss()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = fgAccent,
                        contentColor = bgAccent
                    )
                ) {
                    Text(if(!isEditingForm) "Add" else "Update")
                }
            }
        },
        title = {
            Text(
                if(!isEditingForm) "Add Stride" else "Update Stride",
                modifier = Modifier.padding(bottom = 6.dp),
                fontWeight = FontWeight.Bold,
                color = bgAccent,
            )
        },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = onNameChange,
                    singleLine = true,
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = fgAccent,
                        unfocusedContainerColor = fgAccent,
                        focusedTextColor = bgAccent,
                        unfocusedTextColor = bgAccent,
                        focusedBorderColor = bgAccent,
                        unfocusedBorderColor = bgAccent,
                        cursorColor = bgAccent,
                        focusedPlaceholderColor = Color.Gray,
                        unfocusedPlaceholderColor = Color.Gray
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row (
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(modifier = Modifier
                        .weight(0.7f)
                        .height(47.dp)) {
                        Button(
                            onClick = {
                                updateShowTimePicker(true)
                                updatePickingStart(true)
                            },
                            modifier = Modifier.fillMaxSize(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = bgAccent,
                                contentColor = if (isSystemInDarkTheme()) Color(bgLight) else Color(bgDark)
                            )
                        ){
                            Text(startTime)
                            Icon(
                                Icons.Default.ArrowDropDown,
                                contentDescription = "Arrow Down"
                            )
                        }
                    }

                    Box(modifier = Modifier
                        .weight(0.7f)
                        .height(47.dp)) {
                        Button(
                            onClick = {
                                updateShowTimePicker(true)
                                updatePickingStart(false)
                            },
                            modifier = Modifier.fillMaxSize(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = bgAccent,
                                contentColor = if (isSystemInDarkTheme()) Color(bgLight) else Color(bgDark)
                            )
                        ){
                            Text(endTime)
                            Icon(
                                Icons.Default.ArrowDropDown,
                                contentDescription = "Arrow Down"
                            )
                        }
                    }

                    if (showTimePicker) {
                        AlertDialog(
                            onDismissRequest = { updateShowTimePicker(false) },
                            title = {
                                Text(if (pickingStart) "Start time" else "End time", color = bgAccent)
                            },
                            confirmButton = {
                                TextButton(
                                    onClick = {
                                        val hour = timePickerState.hour
                                        val minute = timePickerState.minute

                                        val twelveHour = if (hour % 12 == 0) 12 else hour % 12
                                        val meridiem = if (hour < 12) "AM" else "PM"
                                        val formattedTime = "$twelveHour:${minute.toString().padStart(2, '0')} $meridiem"
                                        if (pickingStart) updateStartTime(formattedTime) else updateEndTime(formattedTime)
                                        updateShowTimePicker(false)
                                    }
                                ){
                                    Text("OK", color = bgAccent)
                                }
                            },
                            dismissButton = {
                                TextButton(
                                    onClick = { updateShowTimePicker(false) }
                                ){
                                    Text("Cancel", color = bgAccent)
                                }
                            },
                            text = {
                                TimePicker(
                                    state = timePickerState,
                                    colors = TimePickerDefaults.colors(
                                        containerColor = fgAccent,

                                        clockDialColor = bgAccent,
                                        clockDialSelectedContentColor = bgAccent,
                                        clockDialContentColor = fgAccent,
                                        selectorColor = fgAccent,

                                        timeSelectorSelectedContainerColor = bgAccent,
                                        timeSelectorContainerColor = bgAccent.copy(alpha = 0.15f),
                                        timeSelectorSelectedContentColor = fgAccent,
                                        timeSelectorContentColor = bgAccent,

                                        periodSelectorBorderColor = bgAccent,
                                        periodSelectorSelectedContainerColor = bgAccent,
                                        periodSelectorContainerColor = fgAccent,
                                        periodSelectorSelectedContentColor = fgAccent,
                                        periodSelectorContentColor = bgAccent
                                    )
                                )
                            },
                            containerColor = fgAccent
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Box {
                    Button(
                        onClick = {updateShowDatePicker(true)},
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = bgAccent,
                            contentColor = if (isSystemInDarkTheme()) Color(bgLight) else Color(bgDark)
                        )
                    ){
                        Text( if (displayStart.isNotBlank()) "$displayStart - $displayEnd" else "Select Date" )
                        Icon(
                            Icons.Default.ArrowDropDown,
                            contentDescription = "Arrow Down"
                        )
                    }
                }

                if (showDatePicker){
                    DatePickerDialog(
                        onDismissRequest = { updateShowDatePicker(false) },
                        confirmButton = {
                            TextButton(
                                onClick = {
                                    updateStartDate(datePickerState.selectedStartDateMillis)
                                    updateEndDate(datePickerState.selectedEndDateMillis)
                                    updateShowDatePicker(false)
                                },
                                colors = ButtonDefaults.textButtonColors(
                                    contentColor = bgAccent
                                )
                            ) {
                                Text("OK")
                            }
                        },
                        dismissButton = {
                            TextButton(
                                onClick = {updateShowDatePicker(false)},
                                colors = ButtonDefaults.textButtonColors(
                                    contentColor = bgAccent
                                )
                            ) {
                                Text("Cancel")
                            }
                        },
                        colors = DatePickerDefaults.colors(
                            containerColor = fgAccent
                        )
                    ) {
                        DateRangePicker(
                            state = datePickerState,
                            title = {
                                Text("")
                            },
                            showModeToggle = false,
                            colors = DatePickerDefaults.colors(
                                containerColor = fgAccent,

                                titleContentColor = bgAccent,
                                headlineContentColor = bgAccent,
                                weekdayContentColor = bgAccent,
                                subheadContentColor = bgAccent,
                                navigationContentColor = bgAccent,

                                dayContentColor = bgAccent,
                                disabledDayContentColor = bgAccent.copy(alpha = 0.38f),

                                selectedDayContainerColor = bgAccent,
                                selectedDayContentColor = fgAccent,

                                todayContentColor = bgAccent,
                                todayDateBorderColor = bgAccent,

                                dayInSelectionRangeContainerColor = bgAccent.copy(alpha = 0.15f),
                                dayInSelectionRangeContentColor = bgAccent,

                                dividerColor = bgAccent.copy(alpha = 0.2f)
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = {
                        if (!locationUtils.isLocationEnabled()){
                            context.startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
                            return@Button
                        }
                        if (locationUtils.hasLocationPermission(context)){
                            locationUtils.requestLocationUpdates(viewModel)
                            navController.navigate("LocationScreen"){
                                this.launchSingleTop = true
                            }
                        } else {
                            requestPermissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_COARSE_LOCATION,
                                    Manifest.permission.ACCESS_FINE_LOCATION
                                )
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = bgAccent,
                        contentColor = fgAccent
                    )
                ){
                    if (viewModel.address.isBlank()) Text("Open Maps")
                    else Text(viewModel.address, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }

            }
        },
        containerColor = fgAccent
    )
}

@Composable
fun ListColumn(
    item: StrideDataClass,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val fgAccent = if (isSystemInDarkTheme()) Color(fgDark) else Color(fgLight)

    Row(
        modifier = Modifier
            .heightIn(min = 80.dp)
            .fillMaxWidth()
            .border(
                width = 0.8.dp,
                color = Color.Gray,
                shape = RoundedCornerShape(8.dp)
            )
            .padding(16.dp),
        horizontalArrangement = Arrangement.Absolute.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)){

            Box (modifier = Modifier.padding(start = 5.dp)) {
                Text(
                    text = item.name,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if(!(item.startTime == "Start" || item.endTime == "End")) {
                AssistChip(
                    onClick = {},
                    label = {
                        Text(item.startTime + " - " + item.endTime)
                    },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(R.drawable.cm_time),
                            contentDescription = "Time",
                            tint = fgAccent,
                            modifier = Modifier.size(AssistChipDefaults.IconSize)
                        )
                    }
                )
            } else if ((item.startTime == "Start" && item.endTime != "End") || (item.startTime != "Start" && item.endTime == "End")){
                AssistChip(
                    onClick = {},
                    label = {
                        Text(if (item.startTime == "Start") item.endTime else item.startTime)
                    },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(R.drawable.cm_time),
                            contentDescription = "Time",
                            tint = fgAccent,
                            modifier = Modifier.size(AssistChipDefaults.IconSize)
                        )
                    }
                )
            }

            if(!(item.startDate == null || item.endDate == null)) {

                val isUnitRange = item.startDate == item.endDate

                val dateFormat = SimpleDateFormat("dd-MM-yyyy", LocalLocale.current.platformLocale)
                val displayStart = item.startDate.let { dateFormat.format(Date(it)) } ?: ""
                val displayEnd = item.endDate.let { dateFormat.format(Date(it)) } ?: ""

                AssistChip(
                    onClick = {},
                    label = {
                        Text(if (!isUnitRange) "$displayStart - $displayEnd" else displayStart)
                    },
                    leadingIcon = {
                        Icon(
                            painter = painterResource(R.drawable.cm_date),
                            contentDescription = "Date",
                            tint = fgAccent,
                            modifier = Modifier.size(AssistChipDefaults.IconSize)
                        )
                    }
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 5.dp)) {
                Icon(
                    painter = painterResource(R.drawable.cm_location),
                    contentDescription = "Location",
                    tint =  fgAccent,
                    modifier = Modifier.size(AssistChipDefaults.IconSize)
                )

                Spacer(modifier = Modifier.width(6.dp))

                Text(
                    text = if (item.address.isBlank()) "No location specified!" else item.address,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Row {
            IconButton(onClick = onEditClick, modifier = Modifier.size(35.dp)) {
                Icon(
                    painter = painterResource(R.drawable.cm_edit),
                    contentDescription = "Edit",
                    tint =  fgAccent,
                    modifier = Modifier.size(35.dp)
                )
            }
            IconButton(onClick = onDeleteClick, modifier = Modifier.size(35.dp)) {
                Icon(
                    painter = painterResource(R.drawable.cm_delete),
                    contentDescription = "Edit",
                    tint =  fgAccent,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
    }
}

@Composable
fun NoStride(modifier: Modifier = Modifier) {
    Box (
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Column (
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(R.drawable.cm_no_stride),
                contentDescription = "Not Found SVG",
                modifier = Modifier.size(200.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Ready for your next Stride?"
            )
        }
    }
}
