package com.aglamove.desk.data

enum class UserRole { ADMIN, STUDENT }

enum class AttendanceMode(val label: String, val desc: String) {
    STANDARD(
        "Standard Mode",
        "Printed Gate QR + Approved Student Check + GPS Geofence (80m) + 1-Device Lock"
    ),
    STRICT_DYNAMIC(
        "Strict Dynamic QR",
        "30-second rotating QR on Reception screen (prevents photo proxy)"
    ),
    STRICT_COUNTER(
        "Strict Counter Scan",
        "Admin scans each student's personal QR at gate"
    )
}

enum class SeatStatus { VACANT, OCCUPIED, EXPIRING, BLOCKED }

data class ShiftPlan(
    val id: String,
    val name: String,
    val fee: Int,
    val timing: String
)

data class CustomField(
    val label: String,
    val required: Boolean,
    val isDocument: Boolean = false
)

data class Student(
    val id: String,
    val name: String,
    val phone: String,
    val shift: String,
    val seatNumber: Int?,
    val status: String, // "pending" | "approved" | "due"
    val feePaid: Int,
    val dueDate: String
)

data class Notice(
    val id: String,
    val title: String,
    val message: String,
    val audience: String,
    val date: String
)

data class PaymentProof(
    val id: String,
    val studentName: String,
    val amount: Int,
    val date: String,
    val status: String // "pending" | "verified"
)

data class AppNotification(
    val id: String,
    val title: String,
    val body: String,
    val time: String,
    val channel: String
)

data class InstituteState(
    val name: String = "My Study Hub",
    val type: String = "Library & Coaching",
    val totalSeats: Int = 34,
    val bufferDays: Int = 3,
    val facilities: List<String> = listOf("Wi-Fi", "AC", "CCTV", "Drinking Water", "Power Backup"),
    val shifts: List<ShiftPlan> = listOf(
        ShiftPlan("s1", "Morning Shift", 700, "07:00 AM – 01:00 PM"),
        ShiftPlan("s2", "Evening Shift", 700, "01:00 PM – 07:00 PM"),
        ShiftPlan("s3", "Full Day", 1200, "07:00 AM – 09:00 PM")
    ),
    val attendanceMode: AttendanceMode = AttendanceMode.STANDARD,
    val whatsappGroup: String = "https://chat.whatsapp.com/example",
    val whatsappChannel: String = "https://whatsapp.com/channel/example",
    val telegramGroup: String = "https://t.me/example",
    val upiId: String = "yourinstitute@upi",
    val supportEmail: String = "support@aglamove.in",
    val planStatus: String = "trial",
    val planExpiry: String = "30 days left"
)
