package com.app.stride

import android.Manifest
import android.content.Context
import android.widget.Toast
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.navigation.NavController
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown

val bgLight = 0xFFF7F5F0
val fgLight = 0xFF1C1B19

val bgDark = 0xFF161513
val fgDark = 0xFFEDEAE3

data class StrideDataClass (
    val id: Int,
    val name: String,
    val timestamp: Int,
    val unit: String = "",
    val isEditing: Boolean = false,
    var address: String = ""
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
    var timestamp by viewModel::timestamp
    var unit by viewModel::unit

    var showInput by remember { mutableStateOf(false) }
    var inputExpanded by remember { mutableStateOf(false) }

    val bgAccent = if (isSystemInDarkTheme()) Color(bgDark) else Color(bgLight)
    val fgAccent  = if (isSystemInDarkTheme()) Color(fgDark) else Color(fgLight)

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
                                strides = strides.map{
                                    if (it.id == item.id) it.copy(isEditing = true) else it
                                }
                            },
                            {
                                strides = strides.filter {it.id != item.id}
                            }
                        )
                        ItemEdit(
                            item,
                            {
                            strides = strides.map{
                                if (it.id == item.id) it.copy(isEditing = false) else it
                            }
                            },
                            { newName, newQuantity ->
                                strides = strides.map{
                                    if (it.id == item.id) it.copy(name = newName, timestamp = newQuantity, isEditing = false) else it
                                }
                            }
                        )
                    }
                }
            }

            if(showInput){
                AlertDialog(
                    onDismissRequest = {showInput = false},
                    confirmButton = {
                        Row {
                            Button(
                                onClick = {showInput = false},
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
                                        viewModel.addStride("")
                                        showInput = false
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = fgAccent,
                                    contentColor = bgAccent
                                )
                            ) {
                                Text("Add")
                            }
                        }
                    },
                    title = {
                        Text(
                            "Add Stride",
                            modifier = Modifier.padding(bottom = 6.dp),
                            fontWeight = FontWeight.Bold,
                            color = bgAccent,
                        )
                    },
                    text = {
                        Column {
                            OutlinedTextField(
                                value = name,
                                onValueChange = {name = it},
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

                            Row (modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                OutlinedTextField(
                                    value = timestamp,
                                    onValueChange = {timestamp = it},
                                    singleLine = true,
                                    shape = RoundedCornerShape(50.dp),
                                    modifier = Modifier.weight(0.3f).height(47.dp).padding(0.dp),
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Number
                                    ),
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

                                Spacer(modifier = Modifier.width(10.dp))

                                Box(modifier = Modifier.weight(0.7f).height(47.dp)) {
                                    Button(
                                        onClick = { inputExpanded = true },
                                        modifier = Modifier.fillMaxSize(),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = bgAccent,
                                            contentColor = if (isSystemInDarkTheme()) Color(bgLight) else Color(bgDark)
                                        )
                                    ){
                                        Text(unit)
                                        Icon(
                                            Icons.Default.ArrowDropDown,
                                            contentDescription = "Arrow Down"
                                        )
                                    }
                                    DropdownMenu(
                                        expanded = inputExpanded,
                                        onDismissRequest = { inputExpanded = false },
                                        containerColor = fgAccent
                                    ) {
                                        DropdownMenuItem(text = { Text("Minutes") }, onClick = {
                                            unit = "Minutes"
                                            inputExpanded = false
                                        }, colors = MenuDefaults.itemColors(textColor = bgAccent))

                                        DropdownMenuItem(text = { Text("Hours") }, onClick = {
                                            unit = "Hours"
                                            inputExpanded = false
                                        }, colors = MenuDefaults.itemColors(textColor = bgAccent))

                                        DropdownMenuItem(text = { Text("Days") }, onClick = {
                                            unit = "Days"
                                            inputExpanded = false
                                        }, colors = MenuDefaults.itemColors(textColor = bgAccent))

                                        DropdownMenuItem(text = { Text("Months") }, onClick = {
                                            unit = "Months"
                                            inputExpanded = false
                                        }, colors = MenuDefaults.itemColors(textColor = bgAccent))
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            Button(
                                onClick = {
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
                                Text("Open Maps")
                            }

                        }
                    },
                    containerColor = fgAccent
                )
            }

            Box (modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { showInput = true },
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
            .padding(16.dp)
        , horizontalArrangement = Arrangement.Absolute.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)){

            Text(
                text = item.name,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Row {
                Text(item.timestamp.toString())
                Text(" " + item.unit)
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    painter = painterResource(R.drawable.cm_location),
                    contentDescription = "Location",
                    tint =  fgAccent,
                    modifier = Modifier.size(15.dp)
                )

                Spacer(modifier = Modifier.width(6.dp))

                Text(
                    text = if (item.address.isBlank()) "No location specified!" else item.address,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Row(verticalAlignment = Alignment.CenterVertically){
            IconButton(onClick = onEditClick) {
                Icon(
                    painter = painterResource(R.drawable.cm_edit),
                    contentDescription = "Edit",
                    tint =  fgAccent,
                    modifier = Modifier.size(50.dp)
                )
            }
            IconButton(onClick = onDeleteClick) {
                Icon(
                    painter = painterResource(R.drawable.cm_delete),
                    contentDescription = "Edit",
                    tint =  fgAccent,
                    modifier = Modifier.size(35.dp)
                )
            }
        }
    }
}

@Composable
fun ItemEdit(item: StrideDataClass, onDismiss: () -> Unit, onEditComplete: (String, Int) -> Unit){

    var editedName by remember { mutableStateOf(item.name) }
    var editedQuantity by remember { mutableStateOf(item.timestamp.toString()) }

    val bgAccent = if (isSystemInDarkTheme()) Color(bgDark) else Color(bgLight)
    val fgAccent = if (isSystemInDarkTheme()) Color(fgDark) else Color(fgLight)

    if (item.isEditing){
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
                            if (editedName.isNotBlank()){
                                onEditComplete(editedName, editedQuantity.toIntOrNull() ?: 1)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = fgAccent,
                            contentColor = bgAccent
                        )
                    ) {
                        Text("Edit")
                    }
                }
            },
            title = {
                Text(
                    "Edit Stride",
                    modifier = Modifier.padding(bottom = 6.dp),
                    fontWeight = FontWeight.Bold,
                    color = bgAccent,
                )
            },
            text = {
                Column {
                    OutlinedTextField(
                        value = editedName,
                        onValueChange = {editedName = it},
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

                    OutlinedTextField(
                        value = editedQuantity,
                        onValueChange = {editedQuantity = it},
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number
                        ),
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
                }
            },
            containerColor = fgAccent
        )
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
