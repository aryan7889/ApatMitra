package com.example.aapatmitra.data.dao

import androidx.room.*
import com.example.aapatmitra.data.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserAccountDao {
    @Query("SELECT * FROM user_accounts WHERE REPLACE(REPLACE(phone, ' ', ''), '+91', '') = REPLACE(REPLACE(:phone, ' ', ''), '+91', '') LIMIT 1")
    suspend fun getUserByPhone(phone: String): UserAccountEntity?

    @Query("SELECT * FROM user_accounts WHERE REPLACE(REPLACE(phone, ' ', ''), '+91', '') = REPLACE(REPLACE(:phone, ' ', ''), '+91', '') AND password = :password LIMIT 1")
    suspend fun loginWithPhoneAndPassword(phone: String, password: String): UserAccountEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUserAccount(user: UserAccountEntity)

    @Query("SELECT * FROM user_accounts WHERE isLoggedIn = 1 LIMIT 1")
    fun getActiveLoggedInUser(): Flow<UserAccountEntity?>

    @Query("SELECT * FROM user_accounts WHERE isLoggedIn = 1 LIMIT 1")
    suspend fun getActiveLoggedInUserOnce(): UserAccountEntity?

    @Query("UPDATE user_accounts SET isLoggedIn = 0")
    suspend fun logoutAllUsers()

    @Query("UPDATE user_accounts SET isLoggedIn = 1 WHERE REPLACE(REPLACE(phone, ' ', ''), '+91', '') = REPLACE(REPLACE(:phone, ' ', ''), '+91', '')")
    suspend fun setLoggedIn(phone: String)

    @Query("SELECT * FROM user_accounts ORDER BY createdAt DESC")
    suspend fun getAllUserAccounts(): List<UserAccountEntity>

    @Query("SELECT * FROM user_accounts WHERE LOWER(name) LIKE '%' || LOWER(:query) || '%' OR REPLACE(REPLACE(phone, ' ', ''), '+91', '') LIKE '%' || :query || '%'")
    suspend fun searchUsers(query: String): List<UserAccountEntity>
}

@Dao
interface UserDao {
    @Query("SELECT * FROM user_profile WHERE id = 'primary_user' LIMIT 1")
    fun getUserProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 'primary_user' LIMIT 1")
    suspend fun getUserProfileOnce(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateUserProfile(user: UserProfileEntity)

    @Query("UPDATE user_profile SET isLoggedIn = :loggedIn WHERE id = 'primary_user'")
    suspend fun setLoginStatus(loggedIn: Boolean)

    @Query("DELETE FROM user_profile")
    suspend fun clearUser()
}

@Dao
interface InsuranceDao {
    @Query("SELECT * FROM insurance_policies ORDER BY id ASC")
    fun getAllInsurances(): Flow<List<InsuranceEntity>>

    @Query("SELECT * FROM insurance_policies ORDER BY id ASC")
    suspend fun getAllInsurancesOnce(): List<InsuranceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInsurance(insurance: InsuranceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllInsurances(insurances: List<InsuranceEntity>)

    @Delete
    suspend fun deleteInsurance(insurance: InsuranceEntity)

    @Query("DELETE FROM insurance_policies WHERE id = :id")
    suspend fun deleteInsuranceById(id: String)

    @Query("UPDATE insurance_policies SET isVerified = :verified, verificationCode = :code WHERE id = :id")
    suspend fun updateInsuranceVerification(id: String, verified: Boolean, code: String)

    @Query("UPDATE insurance_policies SET isVerified = 1, verificationCode = 'IRDAI-GENUINE-2026'")
    suspend fun verifyAllInsurances()
}

@Dao
interface AngelContactDao {
    @Query("SELECT * FROM angel_contacts ORDER BY id ASC")
    fun getAllAngelContacts(): Flow<List<AngelContactEntity>>

    @Query("SELECT * FROM angel_contacts ORDER BY id ASC")
    suspend fun getAllAngelContactsOnce(): List<AngelContactEntity>

    @Query("SELECT * FROM angel_contacts WHERE status = 'ACTIVE' ORDER BY id ASC")
    fun getActiveAngelContacts(): Flow<List<AngelContactEntity>>

    @Query("SELECT * FROM angel_contacts WHERE status = 'ACTIVE'")
    suspend fun getActiveAngelContactsOnce(): List<AngelContactEntity>

    @Query("SELECT * FROM angel_contacts WHERE REPLACE(REPLACE(phone, ' ', ''), '+91', '') = REPLACE(REPLACE(:phone, ' ', ''), '+91', '') LIMIT 1")
    suspend fun getAngelByPhone(phone: String): AngelContactEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAngelContact(contact: AngelContactEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllAngelContacts(contacts: List<AngelContactEntity>)

    @Query("DELETE FROM angel_contacts WHERE id = :id")
    suspend fun deleteAngelContactById(id: String)

    @Query("UPDATE angel_contacts SET status = :status WHERE id = :id")
    suspend fun updateAngelStatus(id: String, status: String)

    @Query("UPDATE angel_contacts SET canViewLocation = :viewLoc, canTrackAmbulance = :trackAmb, canViewHospital = :viewHosp, canSubmitAssistance = :subAssist WHERE id = :id")
    suspend fun updateAngelPermissions(id: String, viewLoc: Boolean, trackAmb: Boolean, viewHosp: Boolean, subAssist: Boolean)

    @Query("UPDATE angel_contacts SET lastAlertStatus = :status, lastAlertTime = :time")
    suspend fun updateAlertStatusForAll(status: String, time: String)

    @Query("UPDATE angel_contacts SET lastAlertStatus = :status, lastAlertTime = :time WHERE id = :id")
    suspend fun updateAngelAlertStatus(id: String, status: String, time: String)

    @Query("UPDATE angel_contacts SET lastAlertStatus = :status, assistanceNotes = :notes, lastAlertTime = :time WHERE id = :id")
    suspend fun updateAngelAssistance(id: String, status: String, notes: String, time: String)
}

@Dao
interface AngelRequestDao {
    @Query("SELECT * FROM angel_requests ORDER BY timestamp DESC")
    fun getAllAngelRequests(): Flow<List<AngelRequestEntity>>

    @Query("SELECT * FROM angel_requests WHERE status = 'PENDING' ORDER BY timestamp DESC")
    fun getPendingAngelRequests(): Flow<List<AngelRequestEntity>>

    @Query("SELECT * FROM angel_requests WHERE requestId = :requestId LIMIT 1")
    suspend fun getRequestById(requestId: String): AngelRequestEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAngelRequest(request: AngelRequestEntity)

    @Query("UPDATE angel_requests SET status = :status WHERE requestId = :requestId")
    suspend fun updateRequestStatus(requestId: String, status: String)

    @Query("DELETE FROM angel_requests WHERE requestId = :requestId")
    suspend fun deleteAngelRequestById(requestId: String)
}

@Dao
interface DriverAccountDao {
    @Query("SELECT * FROM driver_accounts ORDER BY createdAt DESC")
    fun getAllDrivers(): Flow<List<DriverAccountEntity>>

    @Query("SELECT * FROM driver_accounts ORDER BY createdAt DESC")
    suspend fun getAllDriversOnce(): List<DriverAccountEntity>

    @Query("SELECT * FROM driver_accounts WHERE REPLACE(REPLACE(phone, ' ', ''), '+91', '') = REPLACE(REPLACE(:phone, ' ', ''), '+91', '') LIMIT 1")
    suspend fun getDriverByPhone(phone: String): DriverAccountEntity?

    @Query("SELECT * FROM driver_accounts WHERE REPLACE(REPLACE(phone, ' ', ''), '+91', '') = REPLACE(REPLACE(:phone, ' ', ''), '+91', '') AND pin = :pin LIMIT 1")
    suspend fun loginWithPhoneAndPin(phone: String, pin: String): DriverAccountEntity?

    @Query("SELECT * FROM driver_accounts WHERE isLoggedIn = 1 LIMIT 1")
    fun getActiveLoggedInDriver(): Flow<DriverAccountEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDriver(driver: DriverAccountEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllDrivers(drivers: List<DriverAccountEntity>)

    @Query("UPDATE driver_accounts SET isLoggedIn = 0")
    suspend fun logoutAllDrivers()

    @Query("UPDATE driver_accounts SET isLoggedIn = 1 WHERE driverId = :driverId")
    suspend fun setDriverLoggedIn(driverId: String)

    @Query("UPDATE driver_accounts SET dutyStatus = :status WHERE driverId = :driverId")
    suspend fun updateDutyStatus(driverId: String, status: String)

    @Query("UPDATE driver_accounts SET totalTrips = totalTrips + 1 WHERE driverId = :driverId")
    suspend fun incrementDriverTrips(driverId: String)

    @Query("DELETE FROM driver_accounts WHERE driverId = :driverId")
    suspend fun deleteDriverById(driverId: String)
}

@Dao
interface FamilyMemberDao {
    @Query("SELECT * FROM family_members ORDER BY id ASC")
    fun getAllFamilyMembers(): Flow<List<FamilyMemberEntity>>

    @Query("SELECT * FROM family_members ORDER BY id ASC")
    suspend fun getAllFamilyMembersOnce(): List<FamilyMemberEntity>

    @Query("SELECT * FROM family_members WHERE REPLACE(REPLACE(phone, ' ', ''), '+91', '') = REPLACE(REPLACE(:phone, ' ', ''), '+91', '') LIMIT 1")
    suspend fun getFamilyMemberByPhone(phone: String): FamilyMemberEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFamilyMember(member: FamilyMemberEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllFamilyMembers(members: List<FamilyMemberEntity>)

    @Query("DELETE FROM family_members WHERE id = :id")
    suspend fun deleteFamilyMemberById(id: String)
}

@Dao
interface NonEmergencyBookingDao {
    @Query("SELECT * FROM non_emergency_bookings ORDER BY id DESC")
    fun getAllBookings(): Flow<List<NonEmergencyBookingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooking(booking: NonEmergencyBookingEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllBookings(bookings: List<NonEmergencyBookingEntity>)

    @Query("UPDATE non_emergency_bookings SET status = :status WHERE id = :id")
    suspend fun updateBookingStatus(id: String, status: String)

    @Query("DELETE FROM non_emergency_bookings WHERE id = :id")
    suspend fun deleteBookingById(id: String)
}

@Dao
interface HospitalDao {
    @Query("SELECT * FROM hospitals WHERE activeStatus = 'ACTIVE' ORDER BY name ASC")
    fun getAllActiveHospitals(): Flow<List<HospitalEntity>>

    @Query("SELECT * FROM hospitals WHERE activeStatus = 'ACTIVE'")
    suspend fun getAllActiveHospitalsOnce(): List<HospitalEntity>

    @Query("SELECT * FROM hospitals WHERE hospitalId = :hospitalId LIMIT 1")
    suspend fun getHospitalById(hospitalId: String): HospitalEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHospital(hospital: HospitalEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllHospitals(hospitals: List<HospitalEntity>)

    @Query("DELETE FROM hospitals")
    suspend fun clearHospitals()

    @Query("SELECT COUNT(*) FROM hospitals")
    suspend fun getHospitalCount(): Int
}

@androidx.room.Dao
interface MedicalReportDao {
    @androidx.room.Query("SELECT * FROM medical_reports WHERE ownerId = :ownerId")
    suspend fun getReportsForOwner(ownerId: String): List<com.example.aapatmitra.data.entity.MedicalReportEntity>

    @androidx.room.Insert(onConflict = androidx.room.OnConflictStrategy.REPLACE)
    suspend fun insertReport(report: com.example.aapatmitra.data.entity.MedicalReportEntity)

    @androidx.room.Query("DELETE FROM medical_reports WHERE id = :reportId")
    suspend fun deleteReport(reportId: String)
}
