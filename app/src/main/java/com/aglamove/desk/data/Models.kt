package com.aglamove.desk.data

import java.util.Locale

enum class UserRole { ADMIN, STUDENT }

enum class ThemeMode(val label: String) {
    AUTO("Auto"),
    LIGHT("Light"),
    DARK("Dark")
}

enum class FieldType(val label: String) {
    SHORT_TEXT("Short Answer"),
    LONG_TEXT("Paragraph"),
    DROPDOWN("Dropdown"),
    NUMBER("Number"),
    MEDIA_UPLOAD("Media / File Upload")
}

enum class AttendanceMode(val label: String, val desc: String) {
    STANDARD(
        "Standard Mode",
        "System Gate QR + Approved Student Check + GPS Geofence (80m) + 1-Device Lock"
    ),
    STRICT_DYNAMIC(
        "Strict Dynamic QR",
        "30-second rotating system QR on Reception screen (prevents photo proxy)"
    ),
    STRICT_COUNTER(
        "Strict Counter Scan",
        "Admin scans each student's personal ID QR at reception"
    )
}

fun generateLibraryPrefix(libraryName: String): String {
    val words = libraryName
        .trim()
        .split(Regex("\\s+"))
        .filter { it.isNotBlank() && it[0].isLetterOrDigit() }
    val raw = when {
        words.isEmpty() -> "ALM"
        words.size == 1 -> words[0].take(3).uppercase(Locale.ROOT)
        else -> words.take(3).joinToString("") { it.first().uppercaseChar().toString() }
    }
    return raw.ifBlank { "ALM" }
}

fun generateStudentId(libraryName: String, sequenceNumber: Int): String {
    val prefix = generateLibraryPrefix(libraryName)
    return "$prefix-${sequenceNumber.toString().padStart(3, '0')}"
}

data class ShiftPlan(
    val id: String,
    val name: String,
    val fee: Int,
    val timing: String
)

data class CustomField(
    val id: String,
    val label: String,
    val required: Boolean,
    val fieldType: FieldType = FieldType.SHORT_TEXT,
    val options: List<String> = emptyList(),
    val isDocument: Boolean = false
)

data class FeeOffer(
    val id: String,
    val code: String,
    val discountAmount: Int,
    val description: String,
    val active: Boolean = true
)


data class ScheduledTest(
    val id: String,
    val title: String,
    val subject: String,
    val date: String,
    val time: String,
    val maxMarks: Int,
    val targetShift: String = "All Shifts",
    val instructions: String = ""
)

data class WeeklyTestResult(
    val id: String,
    val testName: String,
    val date: String,
    val score: Int,
    val maxScore: Int,
    val rank: Int? = null
)

data class AttendanceRecord(
    val date: String,
    val entryTime: String,
    val exitTime: String?,
    val durationMinutes: Int
)

data class FeeReceipt(
    val receiptId: String,
    val studentId: String,
    val studentName: String,
    val feeMonth: String,
    val amountPaid: Int,
    val paidDate: String,
    val validTill: String,
    val shift: String,
    val seatNumber: Int?,
    val paymentMode: String = "UPI / Cash"
)

data class Student(
    val id: String,
    val name: String,
    val phone: String,
    val email: String = "",
    val photoUri: String? = null,
    val shift: String,
    val seatNumber: Int?,
    val status: String, // "pending" | "approved" | "due"
    val feePaid: Int,
    val monthlyFee: Int = 700,
    val advanceMonths: Int = 1,
    val feeMonth: String = "December 2026",
    val dueDate: String,
    val daysRemaining: Int = 18,
    val joinedDate: String = "2026-11-15",
    val targetExam: String = "Competitive Exam",
    val notes: String = "",
    val customAnswers: Map<String, String> = emptyMap(),
    val weeklyResults: List<WeeklyTestResult> = emptyList(),
    val attendanceHistory: List<AttendanceRecord> = emptyList()
)

data class Notice(
    val id: String,
    val title: String,
    val message: String,
    val audience: String,
    val date: String,
    val isUnread: Boolean = false
)

data class PaymentProof(
    val id: String,
    val studentName: String,
    val amount: Int,
    val date: String,
    val status: String // "pending" | "verified"
)

data class InstituteState(
    val name: String = "My Study Hub",
    val type: String = "Library & Coaching",
    val address: String = "Main Road, City",
    val phone: String = "9105081019",
    val totalSeats: Int = 34,
    val bufferDays: Int = 3,
    val signatoryName: String = "Authorized Signatory",
    val signatureUri: String? = null,
    val facilities: List<String> = listOf("Wi-Fi", "AC", "CCTV", "Drinking Water", "Power Backup"),
    val shifts: List<ShiftPlan> = listOf(
        ShiftPlan("s1", "Morning Shift", 700, "07:00 AM – 01:00 PM"),
        ShiftPlan("s2", "Evening Shift", 700, "01:00 PM – 07:00 PM"),
        ShiftPlan("s3", "Full Day", 1200, "07:00 AM – 09:00 PM")
    ),
    val customFields: List<CustomField> = listOf(
        CustomField("f1", "Full Name", true, FieldType.SHORT_TEXT),
        CustomField("f2", "Phone Number (Optional if no phone)", false, FieldType.NUMBER),
        CustomField("f3", "Address", false, FieldType.LONG_TEXT),
        CustomField("f4", "Target Exam", true, FieldType.DROPDOWN, listOf("NEET", "JEE", "SSC", "UP Police", "Banking", "Board Exam")),
        CustomField("f5", "ID Proof (Aadhaar / College ID)", true, FieldType.MEDIA_UPLOAD, isDocument = true),
        CustomField("f6", "Passport Photo", true, FieldType.MEDIA_UPLOAD, isDocument = true)
    ),
    val attendanceMode: AttendanceMode = AttendanceMode.STANDARD,
    val admissionFormLink: String = "https://aglamove.in/join",
    val whatsappGroup: String = "https://chat.whatsapp.com/example",
    val whatsappChannel: String = "https://whatsapp.com/channel/example",
    val telegramGroup: String = "https://t.me/example",
    val upiId: String = "yourinstitute@upi",
    val feeQrUri: String? = null,
    val supportEmail: String = "helloaglamove@gmail.com",
    val supportWhatsapp: String = "9105081019",
    val socialHandle: String = "HelloAglaMove",
    val planStatus: String = "Trial",
    val planExpiry: String = "30 days left"
)
