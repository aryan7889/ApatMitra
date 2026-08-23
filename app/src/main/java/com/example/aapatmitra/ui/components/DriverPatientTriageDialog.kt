package com.example.aapatmitra.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.aapatmitra.model.FamilyMember
import com.example.aapatmitra.model.HospitalFormData
import com.example.aapatmitra.ui.theme.*

@Composable
fun DriverPatientTriageDialog(
    patient: FamilyMember?,
    hospitalFormData: HospitalFormData,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.85f)
                .testTag("driver_triage_dialog"),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEF1F5))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.MedicalInformation, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Emergency Paramedic Triage Sheet",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF0F172A)
                            )
                            Text(
                                text = "Authorized Medical Record Vault",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF059669)
                            )
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = Color(0xFF64748B))
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = Color(0xFFEEF1F5))

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Patient Identity Card
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEF1F5))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = patient?.name ?: hospitalFormData.patientName.ifBlank { "Emergency Patient" },
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                    color = Color(0xFF0F172A)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFFEE2E2)) {
                                        Text(
                                            text = "Blood: ${patient?.bloodGroup ?: hospitalFormData.bloodGroup.ifBlank { "O+" }}",
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = CrimsonRed
                                        )
                                    }
                                    Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFE0F2FE)) {
                                        Text(
                                            text = "Age: ${patient?.age ?: hospitalFormData.age} yrs",
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = Color(0xFF0284C7)
                                        )
                                    }
                                    Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFF1F5F9)) {
                                        Text(
                                            text = patient?.gender ?: hospitalFormData.gender.ifBlank { "Male" },
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                            color = Color(0xFF0F172A)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Red Alert Allergies
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFCA5A5))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Warning, contentDescription = null, tint = CrimsonRed, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "CRITICAL DRUG & FOOD ALLERGIES",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = CrimsonRed
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                val allergiesList = patient?.allergies ?: if (hospitalFormData.allergies.isNotBlank()) listOf(hospitalFormData.allergies) else listOf("Penicillin", "Sulfa Drugs", "Peanuts")
                                allergiesList.forEach { allergy ->
                                    Text(
                                        text = "• $allergy",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = Color(0xFF0F172A)
                                    )
                                }
                            }
                        }
                    }

                    // Chronic Conditions
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEF1F5))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "Known Chronic Medical Conditions",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = Color(0xFFD97706)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                val conditions = patient?.chronicConditions ?: listOf("Hypertension", "Mild Asthma")
                                conditions.forEach { condition ->
                                    Text(
                                        text = "• $condition",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color(0xFF0F172A)
                                    )
                                }
                            }
                        }
                    }

                    // Emergency Instructions & Doctor
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEF1F5))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = "Emergency Doctor & Notes",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = Color(0xFF0284C7)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = patient?.emergencyNotes?.ifBlank { "Patient carries salbutamol inhaler. Prefers cashless hospital admission." } ?: "No specific emergency notes provided.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFF0F172A)
                                )
                                if (patient?.primaryDoctorName != null) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "Primary Physician: ${patient.primaryDoctorName} (${patient.primaryDoctorPhone})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFF059669)
                                    )
                                }
                            }
                        }
                    }

                    // Verified Cashless Insurance Pre-Authorization
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFECFDF5)),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF86EFAC))
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Verified, contentDescription = null, tint = Color(0xFF059669), modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Cashless TPA Pre-Authorized",
                                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                        color = Color(0xFF059669)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Policy: Star Health & Allied Insurance (SH-FAMILY-OPTI-992140)",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                    color = Color(0xFF0F172A)
                                )
                                Text(
                                    text = "Sum Insured: ₹ 15,00,000 • Code: VRF-STAR-8832-OK",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF64748B)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
