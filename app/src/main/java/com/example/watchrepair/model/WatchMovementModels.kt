package com.example.watchrepair.model

import androidx.compose.ui.graphics.Color

data class MovementPart(
    val partNumber: String,
    val name: String,
    val description: String,
    val lubricant: String = "Moebius 9010",
    val status: String = "Good Condition"
)

data class MovementLayer(
    val id: String,
    val name: String,
    val description: String,
    val parts: List<MovementPart>,
    val layerColor: Color
)

data class WatchCaliber(
    val id: String,
    val name: String,
    val brand: String,
    val type: String,
    val frequency: String,
    val jewels: Int,
    val powerReserve: String,
    val description: String,
    val layers: List<MovementLayer>
)

data class AssemblyStep(
    val stepNumber: Int,
    val title: String,
    val instructions: String,
    val toolsRequired: String,
    val lubricant: String,
    val cautionNote: String?,
    val targetPartNumber: String
)

val rolexCaliber3135 = WatchCaliber(
    id = "CAL-3135",
    name = "Caliber 3135",
    brand = "Rolex",
    type = "Automatic Mechanical",
    frequency = "28,800 vph (4 Hz)",
    jewels = 31,
    powerReserve = "48 Hours",
    description = "Self-winding mechanical movement entirely developed and manufactured by Rolex. Features Parachrom hairspring and KIF shock absorption.",
    layers = listOf(
        MovementLayer(
            id = "L1",
            name = "Layer 1: Auto Winding Module & Rotor",
            description = "Perpetual rotor mechanism and reversing wheels providing bi-directional winding.",
            layerColor = Color(0xFF2E7D32),
            parts = listOf(
                MovementPart("#1140", "Oscillating Weight (Rotor)", "Heavy tungsten perimeter weight mounted on central axle ball bearing.", "Moebius 9010", "Inspected"),
                MovementPart("#1135", "Reversing Wheels (Red Anodized)", "Teflon-coated aluminum alloy wheels ensuring silent bi-directional winding.", "Microgliss D5", "Good Condition"),
                MovementPart("#1145", "Auto-Winding Bridge", "Secures the winding train wheels to the main movement assembly.", "Moebius 9010", "Needs Cleaning")
            )
        ),
        MovementLayer(
            id = "L2",
            name = "Layer 2: Gear Train & Mainspring Barrel",
            description = "Mainspring power store, center wheel, third wheel, fourth wheel (seconds), and escape wheel.",
            layerColor = Color(0xFF0288D1),
            parts = listOf(
                MovementPart("#180/1", "Mainspring Barrel Assembly", "Complete barrel with Nivaflex mainspring supplying 48-hour reserve.", "Moebius 8200", "Good Condition"),
                MovementPart("#210", "Center Wheel & Pinion", "Drives the minute hand, rotates once per hour.", "HP-1300", "Inspected"),
                MovementPart("#220", "Third Wheel", "Intermediate ratio transmission wheel.", "HP-1300", "Inspected"),
                MovementPart("#224", "Fourth Wheel (Center Seconds)", "Drives the sweep seconds hand at 1 RPM.", "Moebius 9010", "Good Condition")
            )
        ),
        MovementLayer(
            id = "L3",
            name = "Layer 3: Escapement & Balance Assembly",
            description = "Heart of timekeeping regulation containing balance wheel, hairspring, and pallet fork.",
            layerColor = Color(0xFFD81B60),
            parts = listOf(
                MovementPart("#721", "Glucydur Balance Wheel", "Variable inertia balance wheel with Microstella adjusting screws.", "Dry (Unlubricated)", "Calibrated"),
                MovementPart("#722", "Blue Parachrom Hairspring", "Paramagnetic alloy hairspring resistant to magnetic fields and temperature shifts.", "N/A", "Optimal Rate"),
                MovementPart("#705", "Pallet Fork (Escapement Lever)", "Synthetic ruby pallet stones transmitting impulse to balance staff.", "Moebius 9415", "Oiled"),
                MovementPart("#710", "Escape Wheel", "Specially shaped teeth providing impulse pulses to the pallet fork.", "Moebius 9415", "Cleaned")
            )
        ),
        MovementLayer(
            id = "L4",
            name = "Layer 4: Keyless Works & Mainplate Base",
            description = "Winding stem, clutch wheel, setting lever, and mainplate jewels.",
            layerColor = Color(0xFFF57C00),
            parts = listOf(
                MovementPart("#401", "Winding Stem", "Steel stem connecting crown to keyless works mechanism.", "Moebius DX", "Inspected"),
                MovementPart("#407", "Clutch Wheel (Sliding Pinion)", "Engages winding wheel or hand-setting train depending on crown position.", "Moebius DX", "Good Condition"),
                MovementPart("#443", "Setting Lever", "Holds winding stem in position and switches crown pulling modes.", "Moebius DX", "Inspected"),
                MovementPart("#100", "Mainplate (Platine)", "Perlage decorated nickel-plated brass baseplate housing 31 ruby jewels.", "Multi-grade", "Cleaned")
            )
        )
    )
)

val sampleCalibersList = listOf(
    rolexCaliber3135,
    WatchCaliber(
        id = "CAL-2824",
        name = "ETA Caliber 2824-2",
        brand = "ETA / Swiss",
        type = "Automatic Mechanical",
        frequency = "28,800 vph (4 Hz)",
        jewels = 25,
        powerReserve = "38 Hours",
        description = "Workhorse Swiss automatic movement with quickset date and Novodiac/Incabloc shock system.",
        layers = rolexCaliber3135.layers
    ),
    WatchCaliber(
        id = "CAL-NH35",
        name = "Seiko NH35A / 4R35",
        brand = "Seiko Instruments",
        type = "Automatic Mechanical",
        frequency = "21,600 vph (3 Hz)",
        jewels = 24,
        powerReserve = "41 Hours",
        description = "Reliable Japanese automatic movement featuring Magic Lever bi-directional winding and hacking seconds.",
        layers = rolexCaliber3135.layers
    ),
    WatchCaliber(
        id = "CAL-8500",
        name = "Omega Co-Axial 8500",
        brand = "Omega",
        type = "Automatic Mechanical",
        frequency = "25,200 vph (3.5 Hz)",
        jewels = 39,
        powerReserve = "60 Hours",
        description = "Co-Axial escapement twin-barrel movement with free-sprung balance and silicon Si14 balance spring.",
        layers = rolexCaliber3135.layers
    )
)

val sampleAssemblySteps = listOf(
    AssemblyStep(
        stepNumber = 1,
        title = "Mount Mainplate & Keyless Works",
        instructions = "Secure nickel-plated platine #100 in watchmaker movement holder. Install winding stem #401 and sliding clutch wheel #407 onto keyless works setting lever assembly.",
        toolsRequired = "Movement Holder, #3 Dumont Tweezers, Pegwood",
        lubricant = "Apply Moebius DX grease to winding stem square and clutch teeth",
        cautionNote = "Ensure setting lever spring clicks smoothly into winding position.",
        targetPartNumber = "#401"
    ),
    AssemblyStep(
        stepNumber = 2,
        title = "Install Mainspring Barrel & Gear Train",
        instructions = "Place complete barrel #180/1 into barrel recess. Carefully seat center wheel #210, third wheel #220, and fourth wheel #224 pinions into jewel holes.",
        toolsRequired = "Fine Tweezers, 10x Horological Loupe, Rodico",
        lubricant = "Moebius HP-1300 on barrel arbor pivots and center jewel",
        cautionNote = "Verify endshake play on all train wheels before tightening bridge screws.",
        targetPartNumber = "#180/1"
    ),
    AssemblyStep(
        stepNumber = 3,
        title = "Set Pallet Fork & Escapement Lever",
        instructions = "Position pallet fork #705 into upper/lower jewel bearings. Mount pallet bridge #710 and check free swing motion using pegwood.",
        toolsRequired = "00-Tweezers, Bergeon Oil Cup #1",
        lubricant = "Moebius 9415 impulse grease on pallet stone exit face only",
        cautionNote = "Do NOT apply standard oil to pallet jewels. Use designated pallet grease 9415.",
        targetPartNumber = "#705"
    ),
    AssemblyStep(
        stepNumber = 4,
        title = "Mount Balance Wheel & Regulate Rate",
        instructions = "Lower Glucydur balance wheel #721 and Parachrom hairspring assembly onto balance cock. Tighten bridge screw and observe amplitude on Timegrapher.",
        toolsRequired = "Anti-magnetic Tweezers, Timing Machine",
        lubricant = "Dry (Unlubricated balance hairspring & rim)",
        cautionNote = "Extreme care with hairspring! Avoid touching Parachrom coil directly.",
        targetPartNumber = "#721"
    ),
    AssemblyStep(
        stepNumber = 5,
        title = "Attach Auto-Winding Module & Rotor",
        instructions = "Fit reversing wheels #1135 and auto-winding bridge #1145 over train bridge. Secure oscillating weight #1140 rotor with central axle bolt.",
        toolsRequired = "Rotor Screwdriver, Micro-Oiler",
        lubricant = "Moebius 9010 on rotor ball bearing race",
        cautionNote = "Check 360-degree free spin rotation of perpetual rotor.",
        targetPartNumber = "#1140"
    )
)
