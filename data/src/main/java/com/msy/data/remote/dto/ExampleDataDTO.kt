package com.msy.data.remote.dto

import com.msy.domain.model.ExampleDataModel

data class ExampleDataDTO(
    val id: String,
    val name: String,
    val description: String
) {
    companion object {
        fun toDomain(dto: ExampleDataDTO): ExampleDataModel {
            return ExampleDataModel(
                id = dto.id,
                name = dto.name,
                description = dto.description
            )
        }
    }
}
