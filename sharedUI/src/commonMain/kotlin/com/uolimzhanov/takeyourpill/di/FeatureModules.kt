package com.uolimzhanov.takeyourpill.di

import org.koin.dsl.module

/**
 * Repository bindings for all features.
 * Feature-developer agents add their repository implementations here:
 *   single<MedicineRepository> { RoomMedicineRepository(get()) }
 *   single<ScheduleRepository> { RoomScheduleRepository(get()) }
 *   single<PharmacyRepository> { RoomPharmacyRepository(get()) }
 */
val repositoryModule = module {
    // feature-developer agents fill this in
}

/**
 * ViewModel bindings for all features.
 * Feature-developer agents register their ViewModels here:
 *   viewModel { MedicineCabinetViewModel(get()) }
 *   viewModel { ScheduleViewModel(get()) }
 *   viewModel { PharmacyListViewModel(get()) }
 *   viewModel { NotificationViewModel(get(), get()) }
 */
val viewModelModule = module {
    // feature-developer agents fill this in
}
