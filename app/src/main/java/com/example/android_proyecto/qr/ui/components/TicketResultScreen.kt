package com.example.android_proyecto.qr.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.android_proyecto.qr.model.TicketResponse
import com.example.android_proyecto.qr.model.TicketType
import com.example.android_proyecto.qr.ui.theme.*
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@Composable
fun TicketResultScreen(
    ticket: TicketResponse,
    isAlreadyUsed: Boolean,
    isVerifyMode: Boolean,
    onClose: () -> Unit
) {
    val type = TicketType.fromId(ticket.tipo)
    
    // Texto amigable para el tipo de entrada
    val typeLabel = when(type) {
        TicketType.ORGANITZACIO -> "Organización"
        TicketType.PROFESSOR -> "Profesor"
        TicketType.AUTORITAT -> "Autoridad"
        TicketType.ESTUDIANT -> "Estudiante"
        TicketType.CONVIDAT -> "Invitado"
    }
    
    val currentTime = remember { 
        LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"))
    }
    
    val bgColor = when {
        isAlreadyUsed -> Color.Red
        isVerifyMode -> Color.White
        else -> when (type) {
            TicketType.ORGANITZACIO -> ColorOrganitzacioBg
            TicketType.PROFESSOR -> ColorProfessorBg
            TicketType.AUTORITAT -> ColorAutoritatBg
            TicketType.ESTUDIANT -> ColorEstudiantBg
            TicketType.CONVIDAT -> ColorConvidatBg
        }
    }

    val textColor = if (isVerifyMode) Color.Black else Color.White

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(bgColor)
    ) {
        if (ticket.pmr && !isAlreadyUsed && !isVerifyMode) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.5f)
                    .align(Alignment.BottomCenter)
                    .background(ColorPmrYellow)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (isAlreadyUsed) {
                Button(
                    onClick = onClose,
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Black),
                    modifier = Modifier.padding(bottom = 32.dp)
                ) {
                    Text("Cerrar", color = Color.White)
                }

                Text(
                    text = "¡ATENCIÓN!",
                    color = Color.White,
                    fontSize = 50.sp,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "ENTRADA YA USADA",
                    color = Color.White,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(30.dp))
            } else if (isVerifyMode) {
                Text(
                    text = "VERIFICACIÓN",
                    color = Color.Gray,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "(Resultado a título informativo)",
                    color = Color.Gray.copy(alpha = 0.7f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Normal,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            Text(
                text = ticket.nombre,
                color = textColor,
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = ticket.apellido,
                color = textColor,
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            
            // TIPO DE ENTRADA
            Text(
                text = "Tipo: $typeLabel",
                color = textColor.copy(alpha = 0.9f),
                fontSize = 26.sp,
                fontWeight = FontWeight.Medium
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Text(
                text = "Local ${ticket.numeroLocal}",
                color = textColor,
                fontSize = 32.sp
            )

            // HORA DE ACCESO CON PREFIJO (Ahora visible en todos los modos)
            Text(
                text = "Hora en que se ha accedido: $currentTime",
                color = textColor.copy(alpha = 0.8f),
                fontSize = 20.sp,
                fontWeight = FontWeight.Light,
                textAlign = TextAlign.Center
            )

            if (isVerifyMode) {
                Spacer(modifier = Modifier.height(24.dp))
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Usada: ",
                        color = Color.Black,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (ticket.consumed) "SÍ" else "NO",
                        color = if (ticket.consumed) Color(0xFF008000) else Color.Red,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "PMR: ",
                        color = Color.Black,
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (ticket.pmr) "SÍ" else "NO",
                        color = if (ticket.pmr) Color(0xFF008000) else Color.Red,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            } else {
                if (ticket.pmr) {
                    Spacer(modifier = Modifier.height(24.dp))
                    Text(
                        text = "PMR",
                        color = Color.Black,
                        fontSize = 48.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
            
            if (!isAlreadyUsed) {
                Spacer(modifier = Modifier.height(64.dp))
                Button(
                    onClick = onClose,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isVerifyMode) Color.DarkGray else MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text("Cerrar", color = Color.White)
                }
            }
        }
    }
}
