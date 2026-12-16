package com.example.watchrepair.model

import androidx.compose.ui.graphics.Color

enum class RepairStatus(val label: String, val color: Color) {
    PENDING("Pending", Color(0xFFE65100)),
    IN_PROGRESS("In Progress", Color(0xFF0288D1)),
    COMPLETED("Completed", Color(0xFF2E7D32)),
    WAITING_PARTS("Waiting Parts", Color(0xFFC2185B))
}

enum class Priority {
    HIGH, MEDIUM, LOW
}

data class RepairTask(
    val id: String,
    val title: String,
    val isCompleted: Boolean = false
)

data class WatchRepairItem(
    val id: String,
    val ownerName: String,
    val watchModel: String,
    val brand: String,
    val issueDescription: String,
    val status: RepairStatus,
    val priority: Priority,
    val receivedDate: String,
    val estimatedCost: String,
    val tasks: List<RepairTask>
)

val sampleRepairs = listOf(
    WatchRepairItem(
        id = "WR-101",
        ownerName = "Alexander Wright",
        watchModel = "Submariner Date 116610LN",
        brand = "Rolex",
        issueDescription = "Movement running fast (+45s/day), power reserve depleting quickly.",
        status = RepairStatus.IN_PROGRESS,
        priority = Priority.HIGH,
        receivedDate = "Oct 24, 2024",
        estimatedCost = "\$350.00",
        tasks = listOf(
            RepairTask("1", "Demagnetize movement", true),
            RepairTask("2", "Full overhaul & ultrasonic cleaning", true),
            RepairTask("3", "Replace mainspring barrel", false),
            RepairTask("4", "Regulate balance wheel on Timegrapher", false),
            RepairTask("5", "Water resistance gasket pressure test (100m)", false)
        )
    ),
    WatchRepairItem(
        id = "WR-102",
        ownerName = "Sophia Martinez",
        watchModel = "Speedmaster Professional Moonwatch",
        brand = "Omega",
        issueDescription = "Chronograph pusher stuck, crystal scratched at 2 o'clock.",
        status = RepairStatus.WAITING_PARTS,
        priority = Priority.MEDIUM,
        receivedDate = "Oct 25, 2024",
        estimatedCost = "\$280.00",
        tasks = listOf(
            RepairTask("1", "Inspect pusher assembly", true),
            RepairTask("2", "Order replacement Hesalite crystal", true),
            RepairTask("3", "Replace chronograph reset lever spring", false),
            RepairTask("4", "Polywatch crystal polish & case cleaning", false)
        )
    ),
    WatchRepairItem(
        id = "WR-103",
        ownerName = "David Chen",
        watchModel = "Navitimer B01 Chronograph",
        brand = "Breitling",
        issueDescription = "Automatic rotor noise, date wheel failing to change at midnight.",
        status = RepairStatus.PENDING,
        priority = Priority.HIGH,
        receivedDate = "Oct 26, 2024",
        estimatedCost = "\$420.00",
        tasks = listOf(
            RepairTask("1", "Check rotor bearing play", false),
            RepairTask("2", "Inspect date driving wheel pinions", false),
            RepairTask("3", "Re-lubricate movement jewels with Moebius 9010", false)
        )
    ),
    WatchRepairItem(
        id = "WR-104",
        ownerName = "Emma Watson",
        watchModel = "Tank Must Large WSTA0041",
        brand = "Cartier",
        issueDescription = "Battery replacement & water seal gasket renewal.",
        status = RepairStatus.COMPLETED,
        priority = Priority.LOW,
        receivedDate = "Oct 22, 2024",
        estimatedCost = "\$75.00",
        tasks = listOf(
            RepairTask("1", "Replace Renata 371 silver oxide cell", true),
            RepairTask("2", "Renew case back rubber O-ring", true),
            RepairTask("3", "Dry pressure test (3 bar)", true)
        )
    ),
    WatchRepairItem(
        id = "WR-105",
        ownerName = "Michael Brown",
        watchModel = "Nautilus 5711/1A-010",
        brand = "Patek Philippe",
        issueDescription = "Periodic stopping after 6 hours, amplitude loss on dial down.",
        status = RepairStatus.IN_PROGRESS,
        priority = Priority.HIGH,
        receivedDate = "Oct 27, 2024",
        estimatedCost = "\$1,250.00",
        tasks = listOf(
            RepairTask("1", "Disassemble Caliber 324 S C", true),
            RepairTask("2", "Inspect balance staff pivots under microscope", false),
            RepairTask("3", "Clean train wheel bridge & repivoting", false),
            RepairTask("4", "Timing & beat error alignment", false)
        )
    )
)
