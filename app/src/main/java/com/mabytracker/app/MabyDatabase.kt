package com.mabytracker.app

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.mabytracker.app.appointments.AppointmentDao
import com.mabytracker.app.appointments.AppointmentEntity
import com.mabytracker.app.auth.UserDao
import com.mabytracker.app.auth.UserEntity
import com.mabytracker.app.consultation.ConsultationDao
import com.mabytracker.app.consultation.ConsultationEntity
import com.mabytracker.app.profile.BabyDao
import com.mabytracker.app.profile.BabyEntity
import com.mabytracker.app.maternalHealth.KickRecordEntity
import com.mabytracker.app.maternalHealth.MaternalHealthDao
import com.mabytracker.app.maternalHealth.WellnessRecordEntity
import com.mabytracker.app.medicationContraction.ContractionEntity
import com.mabytracker.app.medicationContraction.MedicationContractionDao
import com.mabytracker.app.medicationContraction.MedicationEntity
import com.mabytracker.app.newbornCare.NewbornCareDao
import com.mabytracker.app.newbornCare.NewbornCareEntity
import com.mabytracker.app.infantDevelopment.GrowthEntity
import com.mabytracker.app.infantDevelopment.InfantDevelopmentDao
import com.mabytracker.app.infantDevelopment.VaccinationEntity
import com.mabytracker.app.reports.ReportDao
import com.mabytracker.app.reports.ReportEntity

@Database(
    entities = [
        UserEntity::class,
        BabyEntity::class,
        AppointmentEntity::class,
        ConsultationEntity::class,
        KickRecordEntity::class,
        WellnessRecordEntity::class,
        MedicationEntity::class,
        ContractionEntity::class,
        NewbornCareEntity::class,
        GrowthEntity::class,
        VaccinationEntity::class,
        ReportEntity::class
    ],
    version = 10,
    exportSchema = false
)
abstract class MabyDatabase : RoomDatabase() {

    // Tells Room about the DAO created
    abstract fun userDao(): UserDao
    abstract fun babyDao(): BabyDao
    abstract fun appointmentDao(): AppointmentDao
    abstract fun consultationDao(): ConsultationDao
    abstract fun maternalHealthDao(): MaternalHealthDao
    abstract fun medicationContractionDao(): MedicationContractionDao
    abstract fun newbornCareDao(): NewbornCareDao
    abstract fun infantDevelopmentDao(): InfantDevelopmentDao
    abstract fun reportDao(): ReportDao

    // Everything inside a 'companion object' acts like a static variable.
    // It belongs to the class itself, not to a specific instance of the class.
    companion object {

        @Volatile
        private var INSTANCE: MabyDatabase? = null

        fun getDatabase(context: Context): MabyDatabase {
            // If the INSTANCE is not null, return it.
            // If it is null, create the database.
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    MabyDatabase::class.java,
                    "maby_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                // return instance
                instance
            }
        }
    }
}