package com.example.echoproof.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.echoproof.data.model.EmergencyContact

@Entity(tableName = "emergency_contacts")
data class EmergencyContactEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val phone: String,
    val relationship: String,
    val isPrimary: Boolean,
    val notifyOnEmergency: Boolean,
    val shareLocationOnEmergency: Boolean
) {
    fun toDomainModel(): EmergencyContact = EmergencyContact(
        id = id,
        name = name,
        phone = phone,
        relationship = relationship,
        isPrimary = isPrimary,
        notifyOnEmergency = notifyOnEmergency,
        shareLocationOnEmergency = shareLocationOnEmergency
    )

    companion object {
        fun fromDomainModel(contact: EmergencyContact): EmergencyContactEntity = EmergencyContactEntity(
            id = contact.id,
            name = contact.name,
            phone = contact.phone,
            relationship = contact.relationship,
            isPrimary = contact.isPrimary,
            notifyOnEmergency = contact.notifyOnEmergency,
            shareLocationOnEmergency = contact.shareLocationOnEmergency
        )
    }
}
