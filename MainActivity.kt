package com.example.udc2500sim

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import kotlinx.coroutines.delay
import kotlin.math.max
import kotlin.math.min

private val groups = listOf(
    "TUNING", "SPRAMP", "ATUNE", "ALGOR", "OUTPUT", "INPUT1", "INPUT2", "CONTRL", "OPTIONS", "COM", "ALARMS", "DISPLY"
)
private data class Param(val name:String, val values:List<String>, val initial:Int=0, val help:String="")
private val config = mapOf(
 "TUNING" to listOf(Param("PB", listOf("20.0","10.0","50.0","100.0"),0,"Proportional band (%)"), Param("RATE T",listOf("0.00","0.10","1.00","2.00"),0,"Rate time (minutes)"), Param("RSET",listOf("1.00","2.00","5.00"),0,"Reset time (minutes)"), Param("LOCK",listOf("NONE","CAL","CONF","VIEW","ALL"),0,"Keyboard lockout level"), Param("AUTOMA",listOf("ENAB","DIS"),0,"Manual/Auto key lockout"), Param("RN HLD",listOf("ENAB","DIS"),0,"Run/Hold key lockout"), Param("SP SEL",listOf("ENAB","DIS"),0,"Setpoint select key lockout")),
 "SPRAMP" to listOf(Param("SPRAMP",listOf("DIS","ENAB")),Param("SP RATE",listOf("1.0","5.0","10.0"),0,"Setpoint ramp rate")),
 "ATUNE" to listOf(Param("ACCUTUNE",listOf("DIS","ENAB")),Param("TUNE",listOf("NO","YES"))),
 "ALGOR" to listOf(Param("CTRALG",listOf("ONOF","PID A","PID B","3PSTEP"),0,"Control algorithm. ONOF provides 0% or 100% output."),Param("ACTION",listOf("REV","DIR"),0,"Control action"),Param("OUTHYS",listOf("0.0","0.5","1.0","2.0","3.0","5.0"),2,"ON/OFF hysteresis band")),
 "OUTPUT" to listOf(Param("OUTALG",listOf("RLY","RLY2","CUR","RLYD","CURD","CURT","TCUR"),0,"Output algorithm; selections depend on hardware"),Param("CYCLE",listOf("1","2","5","10","20"),1,"Time-proportional cycle time (seconds)")),
 "INPUT1" to listOf(Param("IN1 TYPE",listOf("J TC","K TC","T TC","RTD","0-5V","4-20mA"),0,"Input 1 sensor type"),Param("IN1 LO",listOf("0","-50","0.0")),Param("IN1 HI",listOf("200","100","500"))),
 "INPUT2" to listOf(Param("IN2 TYPE",listOf("DIS","J TC","K TC","RTD","4-20mA"))),
 "CONTRL" to listOf(Param("PIDSET",listOf("1","2")),Param("SPSRC",listOf("LSP","RSP")),Param("ACTION",listOf("REV","DIR"),0,"Output direction"),Param("HYST",listOf("0.0","0.5","1.0","1.5","2.0","3.0"),0,"Control hysteresis in % of PV range"),Param("SP LO",listOf("0","-50","0.0")),Param("SP HI",listOf("200","500","1000"))),
 "OPTIONS" to listOf(Param("AUX OUT",listOf("NONE","OUT","ALARM"))),
 "COM" to listOf(Param("PROTOCOL",listOf("NONE","MODBUS")),Param("BAUD",listOf("9600","19200","38400"))),
 "ALARMS" to listOf(Param("A1 TYPE",listOf("NONE","HIGH PV","LOW PV","DEVIATION")),Param("A1 SP",listOf("90.0","100.0","120.0")),Param("A2 TYPE",listOf("NONE","HIGH PV","LOW PV"))),
 "DISPLY" to listOf(Param("DECMAL",listOf("NONE","ONE","TWO"),1,"Decimal point location"),Param("UNITS",listOf("F","C","NONE"),1,"Temperature units"),Param("LANG",listOf("ENGLISH")),Param("FREQ",listOf("50HZ","60HZ")))
)

class MainActivity: ComponentActivity() {
 override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { SimulatorApp() } }
}

@Composable fun SimulatorApp() {
 var pv by remember { mutableFloatStateOf(25f) }; var sp by remember { mutableFloatStateOf(80f) }
 var output by remember { mutableFloatStateOf(0f) }; var auto by remember { mutableStateOf(true) }
 var manualOut by remember { mutableFloatStateOf(0f) }; var setup by remember { mutableStateOf(false) }
 var groupIndex by remember { mutableIntStateOf(0) }; var paramIndex by remember { mutableIntStateOf(0) }
 var values by remember { mutableStateOf(config.mapValues { it.value.map { p -> p.initial } }) }
 var editIndex by remember { mutableIntStateOf(0) }; var lowerIndex by remember { mutableIntStateOf(0) }
 var training by remember { mutableStateOf(true) }; var running by remember { mutableStateOf(false) }; var alarm by remember { mutableStateOf(false) }
 var sensorFault by remember { mutableStateOf(false) }; var message by remember { mutableStateOf("READY") }
 var tempTarget by remember { mutableFloatStateOf(25f) }; var showLearning by remember { mutableStateOf(false) }
 val group = groups[groupIndex]; val params = config[group] ?: emptyList(); val param = params.getOrNull(paramIndex)
 val hyst = (values["ALGOR"]?.getOrNull(2) ?: 2).let { listOf(0f,.5f,1f,2f,3f,5f).getOrElse(it){1f} }
 LaunchedEffect(Unit) {
   while(true) { delay(1000); if(!sensorFault) { val heating = if(auto) { if(output >= 50f) pv < sp else pv < sp-hyst } else manualOut > 0f; val target = if(heating) 160f else 22f; pv += (target-pv)*0.035f; output = if(auto) if(heating) 100f else 0f else manualOut; alarm = pv >= 100f }; }
 }
 MaterialTheme(colorScheme = darkColorScheme(primary=Color(0xFFD7A52B), background=Color(0xFF111820), surface=Color(0xFF202A33))) {
  if(showLearning) { LearningHub(onClose={showLearning=false}) } else Column(Modifier.fillMaxSize().background(Color(0xFF111820)).verticalScroll(rememberScrollState()).padding(14.dp), verticalArrangement=Arrangement.spacedBy(12.dp)) {
   Row(Modifier.fillMaxWidth(), horizontalArrangement=Arrangement.SpaceBetween, verticalAlignment=Alignment.CenterVertically) { Column { Text("UDC2500",color=Color.White,fontSize=24.sp,fontWeight=FontWeight.Bold); Text("UNIVERSAL DIGITAL CONTROLLER • TRAINING SIMULATOR",color=Color.LightGray,fontSize=9.sp) }; TextButton(onClick={showLearning=true}) { Text("LEARN",color=Color(0xFFFFD46A),fontWeight=FontWeight.Bold) }; Text("SIM",color=Color(0xFFD7A52B),fontWeight=FontWeight.Bold) }
   // front panel display
   Column(Modifier.fillMaxWidth().border(2.dp,Color(0xFF66717A),RoundedCornerShape(12.dp)).background(Color(0xFF26313A),RoundedCornerShape(12.dp)).padding(12.dp), verticalArrangement=Arrangement.spacedBy(7.dp)) {
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) { Text("PV",color=Color(0xFFB9C6CF),fontSize=11.sp); Text("SP",color=Color(0xFFB9C6CF),fontSize=11.sp); Text(if(auto) "A" else "M",color=Color(0xFFFFC84A),fontWeight=FontWeight.Bold) }
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
     LedDisplay(if(sensorFault) "----" else "%.1f".format(pv), Modifier.weight(1f)); Spacer(Modifier.width(8.dp)); LedDisplay(if(setup) "SET" else "%.1f".format(sp), Modifier.weight(1f))
    }
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) { Text("${if(alarm) "ALM 1" else "ALM -"}",color=if(alarm) Color.Red else Color.Gray,fontSize=10.sp); Text("OUT ${output.toInt()}%",color=if(output>0) Color(0xFFFFC84A) else Color.Gray,fontSize=10.sp); Text(if(running) "RUN" else "HOLD",color=Color.LightGray,fontSize=10.sp) }
    Text(if(setup) "${groups[groupIndex]}  /  ${param?.name ?: "—"}" else listOf("OT ${output.toInt()}%","SP ${sp.toInt()}","PV ${pv.toInt()}","DE ${(sp-pv).toInt()}")[lowerIndex%4],color=Color(0xFFFFD46A),fontFamily=FontFamily.Monospace,fontSize=13.sp)
   }
   if(setup) {
    Column(Modifier.fillMaxWidth().background(Color(0xFF1B252D),RoundedCornerShape(8.dp)).padding(12.dp)) {
     Text("CONFIGURATION SETUP",color=Color(0xFFFFD46A),fontWeight=FontWeight.Bold)
     Text("Group ${groupIndex+1}/${groups.size}: $group",color=Color.White,fontSize=18.sp)
     Text("Function ${paramIndex+1}/${params.size}: ${param?.name ?: "—"}",color=Color.LightGray)
     Text("Value: ${param?.values?.getOrNull(values[group]?.getOrNull(paramIndex) ?: 0) ?: "—"}",color=Color(0xFFFFD46A),fontSize=22.sp,fontWeight=FontWeight.Bold)
     Text(param?.help ?: "Use FUNCTION to scroll parameters; ▲/▼ to change selection.",color=Color.LightGray,fontSize=11.sp)
    }
   }
   Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
    Button(onClick={training=!training},modifier=Modifier.weight(1f)) { Text(if(training) "Training: ON" else "Training: OFF",fontSize=11.sp) }
    OutlinedButton(onClick={sensorFault=!sensorFault;message=if(sensorFault) "INPUT 1 SENSOR FAULT" else "SENSOR RESTORED"},modifier=Modifier.weight(1f)) { Text(if(sensorFault) "Restore sensor" else "Sensor fault",fontSize=11.sp) }
    OutlinedButton(onClick={pv=25f;sp=80f;output=0f;alarm=false;message="SIM RESET"},modifier=Modifier.weight(1f)) { Text("Reset",fontSize=11.sp) }
   }
   Text("FRONT PANEL KEYS",color=Color(0xFFFFD46A),fontWeight=FontWeight.Bold,fontSize=12.sp)
   Row(horizontalArrangement=Arrangement.spacedBy(8.dp),modifier=Modifier.fillMaxWidth()) {
    PanelKey("SET UP",Modifier.weight(1f)){ if(!setup){setup=true;groupIndex=0;paramIndex=0;message="SETUP MODE"} else {groupIndex=(groupIndex+1)%groups.size;paramIndex=0;message="GROUP: ${groups[groupIndex]}"} }
    PanelKey("FUNCTION",Modifier.weight(1f)){ if(setup){paramIndex=(paramIndex+1)%max(1,params.size)} else {message="FUNCTION: ENTER SETUP FIRST"} }
    PanelKey("LOWER\nDISPLAY",Modifier.weight(1f)){ if(!setup) lowerIndex++ }
   }
   Row(horizontalArrangement=Arrangement.spacedBy(8.dp),modifier=Modifier.fillMaxWidth()) {
    PanelKey("M-A\nRESET",Modifier.weight(1f)){ if(setup){setup=false;message="CONFIGURATION STORED"} else {auto=!auto;message=if(auto) "AUTO MODE" else "MANUAL MODE"} }
    PanelKey("▲",Modifier.weight(1f)){ if(setup && param!=null){ val old=values[group]?.getOrNull(paramIndex)?:0; val next=(old+1)%param.values.size; values=values.toMutableMap().also{it[group]=it[group]!!.toMutableList().also{l->l[paramIndex]=next}} } else {sp=min(200f,sp+1f)} }
    PanelKey("▼",Modifier.weight(1f)){ if(setup && param!=null){ val old=values[group]?.getOrNull(paramIndex)?:0; val next=(old-1+param.values.size)%param.values.size; values=values.toMutableMap().also{it[group]=it[group]!!.toMutableList().also{l->l[paramIndex]=next}} } else {sp=max(0f,sp-1f)} }
   }
   Row(horizontalArrangement=Arrangement.spacedBy(8.dp),modifier=Modifier.fillMaxWidth()) {
    PanelKey("SP SELECT",Modifier.weight(1f)){sp=if(sp==80f) 60f else 80f;message="SETPOINT SELECTED"}
    PanelKey("RUN / HOLD",Modifier.weight(1f)){running=!running;message=if(running) "RAMP / PROGRAM RUN" else "RAMP / PROGRAM HOLD"}
    PanelKey("GROUP ◀",Modifier.weight(1f)){if(setup){groupIndex=(groupIndex-1+groups.size)%groups.size;paramIndex=0}}
    PanelKey("GROUP ▶",Modifier.weight(1f)){if(setup){groupIndex=(groupIndex+1)%groups.size;paramIndex=0}}
   }
   if(!auto && !setup) { Text("MANUAL OUTPUT: ${manualOut.toInt()}%",color=Color.White); Slider(value=manualOut,onValueChange={manualOut=it},valueRange=0f..100f) }
   Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) { Text("PROCESS SIMULATION",color=Color(0xFFFFD46A),fontWeight=FontWeight.Bold,fontSize=12.sp); Text(message,color=Color.LightGray,fontSize=10.sp) }
   Text("Temperature follows a simple thermal model. Change SP and observe OUT 1 and PV response. High alarm is simulated at 100°C.",color=Color.LightGray,fontSize=11.sp)
   if(training) Column(Modifier.fillMaxWidth().background(Color(0xFF202A33),RoundedCornerShape(8.dp)).padding(12.dp)) { Text("TRAINING EXERCISE",color=Color(0xFFFFD46A),fontWeight=FontWeight.Bold); Text("1. Press SET UP to enter configuration.  2. Use GROUP ◀/▶ to select ALGOR.  3. Press FUNCTION to reach CTRALG, ACTION or OUTHYS.  4. Use ▲/▼ to change the selection.  5. Press SET UP to exit and store changes.",color=Color.White,fontSize=12.sp); Text("Try setting ONOF, REV and a hysteresis value, then return to the process display.",color=Color.LightGray,fontSize=11.sp) }
   Text("SIMULATION ONLY • Not a Honeywell product • Not for plant control or commissioning",color=Color(0xFFFFB4A9),fontSize=10.sp,textAlign=TextAlign.Center,modifier=Modifier.fillMaxWidth())
  }
 }
}

@Composable private fun LedDisplay(value:String, modifier:Modifier=Modifier) { Box(modifier.height(64.dp).background(Color(0xFF090E10),RoundedCornerShape(5.dp)).border(1.dp,Color(0xFF4E5A60),RoundedCornerShape(5.dp)).padding(6.dp),contentAlignment=Alignment.Center) { Text(value,color=Color(0xFFFFB64A),fontSize=30.sp,fontWeight=FontWeight.Bold,fontFamily=FontFamily.Monospace,textAlign=TextAlign.Center,maxLines=1) } }
@Composable private fun PanelKey(label:String,modifier:Modifier=Modifier,onClick:()->Unit) { Surface(modifier.height(54.dp).clickable(onClick=onClick),shape=RoundedCornerShape(7.dp),color=Color(0xFF394650),border=BorderStroke(1.dp,Color(0xFF71808A)),shadowElevation=3.dp) { Box(contentAlignment=Alignment.Center,modifier=Modifier.fillMaxSize().padding(3.dp)) { Text(label,color=Color.White,fontWeight=FontWeight.Bold,fontSize=11.sp,textAlign=TextAlign.Center,lineHeight=12.sp) } } }
