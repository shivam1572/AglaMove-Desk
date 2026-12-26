package com.aglamove.desk.data

enum class UserRole { ADMIN, STUDENT }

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
    val isDocument: Boolean = false
)

data class FeeOffer(
    val id: String,
    val code: String,
    val discountAmount: Int,
    val description: String,
    val active: Boolean = true
)

data class Student(
    val id: String,
    val name: String,
    val phone: String,
    val shift: String,
    val seatNumber: Int?,
    val status: String, // "pending" | "approved" | "due"
    val feePaid: Int,
    val dueDate: String,
    val notes: String = ""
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
        CustomField("f1", "Full Name", true),
        CustomField("f2", "Phone Number", true),
        CustomField("f3", "Address", false),
        CustomField("f4", "ID Proof (Aadhaar / College ID)", true, isDocument = true),
        CustomField("f5", "Passport Photo", true, isDocument = true)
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
