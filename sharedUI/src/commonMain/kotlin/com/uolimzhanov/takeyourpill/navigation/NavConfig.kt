// commonMain — navigation/NavConfig.kt
package com.uolimzhanov.takeyourpill.navigation

import androidx.navigation3.runtime.NavKey
import androidx.savedstate.serialization.SavedStateConfiguration
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import kotlinx.serialization.modules.subclass

val appNavConfig = SavedStateConfiguration {
    serializersModule = SerializersModule {
        polymorphic(NavKey::class) {
            subclass(ScheduleRoute::class, ScheduleRoute.serializer())
            subclass(MedicineCabinetRoute::class, MedicineCabinetRoute.serializer())
            subclass(PharmacyListRoute::class, PharmacyListRoute.serializer())
            subclass(AddMedicineStep1Route::class, AddMedicineStep1Route.serializer())
            subclass(AddMedicineStep2Route::class, AddMedicineStep2Route.serializer())
            subclass(NotificationRoute::class, NotificationRoute.serializer())
        }
    }
}
