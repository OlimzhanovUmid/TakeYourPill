package com.uolimzhanov.takeyourpill.core.database

import androidx.room.TypeConverter

class MealRelationConverter {
    @TypeConverter
    fun fromMealRelation(value: MealRelation): String = value.name

    @TypeConverter
    fun toMealRelation(value: String): MealRelation = MealRelation.valueOf(value)
}
