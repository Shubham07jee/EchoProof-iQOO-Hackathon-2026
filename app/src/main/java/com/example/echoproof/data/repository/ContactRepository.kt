package com.example.echoproof.data.repository

import com.example.echoproof.data.local.dao.ContactDao
import com.example.echoproof.data.local.entity.EmergencyContactEntity
import com.example.echoproof.data.model.EmergencyContact
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class ContactRepository(private val contactDao: ContactDao) {

    fun getAllContacts(): Flow<List<EmergencyContact>> {
        return contactDao.getAllContactsFlow().map { list ->
            list.map { it.toDomainModel() }
        }
    }

    suspend fun getPrimaryContact(): EmergencyContact? = withContext(Dispatchers.IO) {
        contactDao.getPrimaryContact()?.toDomainModel()
    }

    suspend fun saveContact(contact: EmergencyContact) = withContext(Dispatchers.IO) {
        contactDao.insertContact(EmergencyContactEntity.fromDomainModel(contact))
    }

    suspend fun updateContact(contact: EmergencyContact) = withContext(Dispatchers.IO) {
        contactDao.updateContact(EmergencyContactEntity.fromDomainModel(contact))
    }

    suspend fun deleteContact(contact: EmergencyContact) = withContext(Dispatchers.IO) {
        contactDao.deleteContact(EmergencyContactEntity.fromDomainModel(contact))
    }
}
