package com.example.udc2500sim

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class Lesson(
    val title: String,
    val source: String,
    val explanation: String,
    val practice: String,
    val extra: Boolean = false
)

private val manualLessons = listOf(
    Lesson("Front-panel keys and display", "Honeywell manual §1.2, p.3",
        "SET UP enters configuration and cycles setup groups. FUNCTION selects individual prompts. LOWER DISPLAY cycles operating parameters. M-A RESET changes AUTO/MANUAL operation (and has reset/cancel functions in applicable contexts). The arrow keys change selected values. SP SELECT changes the active setpoint. RUN/HOLD controls setpoint programming and acknowledges applicable latched messages.",
        "On the simulator, identify each key. Enter setup, move between groups, select a prompt, change a value, and return to the process display."),
    Lesson("Configuration procedure", "Honeywell manual §3.3, Table 3-3, p.35",
        "The manual describes entering setup with SET UP, using SET UP to cycle group titles, FUNCTION to move through prompts, and the up/down keys to change a selection. M-A RESET can recall the original value while editing. The documented inactivity timeout is 30 seconds.",
        "Practise navigating TUNING and ALGOR. Record the original value before changing a setting, then practise cancelling an edit."),
    Lesson("ON/OFF control algorithm", "Honeywell manual §3.7, Table 3-5, p.47",
        "For ONOF, the output is either 100% or 0%. The controller compares PV with SP using error PV − SP. Direct and reverse action determine which error direction produces 100% output. The manual also describes an adjustable hysteresis band and the OUTHYS prompt.",
        "Set the simulator to ONOF. Change SP and hysteresis, then observe the output switch as the simulated PV crosses the switching thresholds."),
    Lesson("Tuning concepts", "Honeywell manual §3.4, p.36 onward",
        "The TUNING setup group contains tuning-related configuration. Proportional band, reset/integral and rate/derivative settings influence how a PID loop responds. The exact available prompts and ranges depend on the controller configuration; consult the manual's prompt tables for the installed option set.",
        "Instructor exercise: compare a wide and narrow proportional band in a simulated process. Observe stability, speed and overshoot. This is a teaching model, not a reproduction of Honeywell's tuning algorithm.", true),
    Lesson("Output configuration", "Honeywell manual §3.8, p.52 onward",
        "The OUTPUT setup group configures output behaviour. Available output functions depend on the hardware fitted to the controller. The manual distinguishes relay, current and other output arrangements; do not assume every unit has every option.",
        "Identify whether the training scenario uses relay ON/OFF or a current output. Explain why hardware verification is needed before selecting an output configuration."),
    Lesson("Input 1 configuration", "Honeywell manual §3.9, p.56 onward",
        "The INPUT1 setup group contains the primary process input configuration. The sensor type and engineering range must match the actual connected sensor and wiring. A wrong sensor type or range can produce misleading process values.",
        "Choose a thermocouple or RTD scenario. Predict what happens to the displayed PV if the selected input type does not match the sensor."),
    Lesson("Setpoint programming and operation", "Honeywell manual §4, pp. 97–125 (topic sections)",
        "The operating section explains monitoring and operating the controller, including setpoint selection and setpoint programming. RUN/HOLD is used with configured setpoint programs. Behaviour after power loss depends on the configured power-up behaviour described in the manual.",
        "Practise changing setpoints and placing a simulated program into RUN and HOLD. Explain the difference between changing a local setpoint and running a programmed ramp."),
    Lesson("Current output calibration", "Honeywell manual §6.2, pp.153–154",
        "The manual describes calibrating current output using a shop milliammeter. It specifies warming the controller for 30 minutes, setting LOCK to NONE, disconnecting field wiring from the specified output terminals, and connecting the meter according to the procedure. The manual describes a 0–21 mA output capability and common 4–20 mA calibration points.",
        "Theory-only exercise: identify the instrument needed and explain why field wiring must be isolated and tagged before calibration. Do not perform this on a live plant from the simulator."),
    Lesson("Troubleshooting approach", "Honeywell manual §7.2 onward, p.160 onward",
        "The troubleshooting section provides aids and procedures for investigating controller problems. Start by recording the displayed message, checking the process indication and configuration, and following the relevant manual procedure. Do not change plant settings simply to clear an alarm.",
        "Scenario: PV shows a sensor-failure indication. List the checks you would make, separating confirmed observations from possible causes.")
)

private val instructorLessons = listOf(
    Lesson("PV, SP, error and output", "Instructor lesson • fundamentals",
        "PV is the measured process variable; SP is the target; error is the difference used by the control algorithm. Output is the controller's command to the final control element. A high output does not guarantee the process is heating: check the actuator, wiring, power and process response.",
        "Explain what you expect when PV is below SP in reverse-acting heating control, then verify it in the simulator.", true),
    Lesson("Direct-acting vs reverse-acting", "Instructor lesson • control action",
        "Control action describes how output responds to the relationship between PV and SP. Never choose direction from the words 'heating' or 'cooling' alone: establish the process response and the controller's definition, then verify the configured action against the manual and approved loop documentation.",
        "Given a heating process where increasing output raises PV, explain which output response is needed when PV is below SP." , true),
    Lesson("Sensor fault diagnosis", "Instructor lesson • field troubleshooting",
        "A bad PV can result from sensor failure, open/short wiring, wrong input type, incorrect range, loose terminals, or electrical noise. These are possible causes, not conclusions. Confirm using approved isolation, inspection and test procedures.",
        "Build a fault tree for an implausible PV. State one test that would distinguish a sensor fault from an input-configuration error.", true),
    Lesson("PID response and process behaviour", "Instructor lesson • process dynamics",
        "Proportional action responds to present error, integral action accumulates error over time, and derivative action responds to the rate of change. Excessive or poorly selected tuning can cause slow response, oscillation or overshoot. Actual tuning must follow site procedures.",
        "Describe how you would recognise an oscillating loop from a PV trend, and what evidence you would gather before changing tuning.", true),
    Lesson("Alarm investigation", "Instructor lesson • safe diagnosis",
        "An alarm is an indication requiring investigation, not proof of one specific fault. Compare PV, SP, alarm configuration, event history and process conditions. Confirm alarm type and latching behaviour from the applicable manual section and installed options.",
        "A high-PV alarm appears while output is 0%. Give three process or measurement explanations that should be investigated.", true)
)

@Composable
fun LearningHub(onClose: () -> Unit) {
    var section by remember { mutableStateOf("MANUAL") }
    var selected by remember { mutableIntStateOf(0) }
    var answer by remember { mutableStateOf("") }
    var checked by remember { mutableStateOf(false) }
    val lessons = if (section == "MANUAL") manualLessons else instructorLessons
    val quizQuestion = "In the UDC2500 manual's ONOF description, what are the two possible output states?"
    val quizOptions = listOf("0% or 100%", "4 mA or 20 mA only", "25% or 75%", "AUTO or MANUAL")
    Column(Modifier.fillMaxSize().background(Color(0xFF111820)).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column(Modifier.weight(1f)) {
                Text("UDC2500 LEARNING ACADEMY", color = Color(0xFFFFD46A), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("Manual-based lessons • practical training • assessment", color = Color.LightGray, fontSize = 11.sp)
            }
            TextButton(onClick = onClose) { Text("CLOSE") }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("MANUAL", "INSTRUCTOR", "QUIZ").forEach { item ->
                FilterChip(selected = section == item, onClick = { section = item; selected = 0; checked = false; answer = "" }, label = { Text(item, fontSize = 10.sp) })
            }
        }
        if (section == "QUIZ") {
            Text("CHECK YOUR UNDERSTANDING", color = Color.White, fontWeight = FontWeight.Bold)
            Text(quizQuestion, color = Color.White, fontSize = 16.sp)
            quizOptions.forEach { option ->
                Row(Modifier.fillMaxWidth().background(Color(0xFF202A33), MaterialTheme.shapes.medium).clickable { answer = option; checked = false }.padding(12.dp)) {
                    RadioButton(selected = answer == option, onClick = { answer = option; checked = false })
                    Text(option, color = Color.White, modifier = Modifier.padding(top = 10.dp))
                }
            }
            Button(onClick = { checked = true }, enabled = answer.isNotBlank()) { Text("CHECK ANSWER") }
            if (checked) {
                val correct = answer == quizOptions[0]
                Text(if (correct) "Correct." else "Not quite. The manual describes ONOF output as 100% or 0%.", color = if (correct) Color(0xFF80D8A5) else Color(0xFFFFB4A9))
                Text("Source: Honeywell UDC2500 Product Manual, §3.7, Table 3-5, p.47.", color = Color.LightGray, fontSize = 11.sp)
            }
            Text("More questions will be added across operation, configuration, inputs, outputs, alarms, calibration and troubleshooting.", color = Color.LightGray, fontSize = 12.sp)
        } else {
            Text(if (section == "MANUAL") "FROM THE HONEYWELL PRODUCT MANUAL" else "ADDITIONAL INSTRUCTOR-LED MATERIAL", color = Color.White, fontWeight = FontWeight.Bold)
            lessons.forEachIndexed { index, lesson ->
                Card(colors = CardDefaults.cardColors(containerColor = if (selected == index) Color(0xFF35434D) else Color(0xFF202A33)), onClick = { selected = index }) {
                    Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("${index + 1}. ${lesson.title}", color = Color.White, fontWeight = FontWeight.Bold)
                        Text(lesson.source, color = Color(0xFFFFD46A), fontSize = 10.sp)
                        if (selected == index) {
                            Text(lesson.explanation, color = Color(0xFFE0E6EA), fontSize = 12.sp)
                            Text("PRACTICE", color = Color(0xFFFFD46A), fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            Text(lesson.practice, color = Color.White, fontSize = 12.sp)
                            if (lesson.extra) Text("Additional teaching material — not a verbatim Honeywell specification.", color = Color(0xFFFFB4A9), fontSize = 10.sp)
                        } else Text("Tap to open lesson and exercise", color = Color.LightGray, fontSize = 11.sp)
                    }
                }
            }
        }
        Text("TRAINING ONLY • No physical I/O • Not for plant control, commissioning or live calibration", color = Color(0xFFFFB4A9), fontSize = 10.sp)
    }
}
