package com.msy.data.local.entitiy

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.msy.domain.model.ExampleDataModel

@Entity(tableName = "example_entity")
data class ExampleEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String
) {
    companion object {
        fun fromDomain(model: ExampleDataModel): ExampleEntity {
            return ExampleEntity(
                id = model.id,
                name = model.name,
                description = model.description
            )
        }

        fun toDomain(entity: ExampleEntity): ExampleDataModel {
            return ExampleDataModel(
                id = entity.id,
                name = entity.name,
                description = entity.description
            )
        }
    }
}