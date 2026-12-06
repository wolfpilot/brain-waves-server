package com.wolfpilot.core.db

import com.wolfpilot.features.canvas.models.NodeType
import org.jetbrains.exposed.v1.core.ReferenceOption
import org.jetbrains.exposed.v1.core.Table
import org.jetbrains.exposed.v1.javatime.timestampWithTimeZone
import org.postgresql.util.PGobject

object Canvases : Table("canvases") {
    val id = uuid("id")
    val name = text("name")
    val createdAt = timestampWithTimeZone("created_at")
    val updatedAt = timestampWithTimeZone("updated_at")

    override val primaryKey = PrimaryKey(id)
}

object Nodes : Table("nodes") {
    val id = uuid("id")
    val canvasId = uuid("canvas_id").references(
        Canvases.id,
        onDelete = ReferenceOption.CASCADE
    )

    val type = customEnumeration(
        name = "type",
        sql = "node_type",
        fromDb = { value -> NodeType.valueOf((value as String)) },
        toDb = { PGobject().apply {
            type = "node_type";
            value = it.name
        } },
    )

    val zIndex = integer("z_index")
    val x = double("x")
    val y = double("y")
    val width = double("width")
    val height = double("height")
    val createdAt = timestampWithTimeZone("created_at")
    val updatedAt = timestampWithTimeZone("updated_at")

    override val primaryKey = PrimaryKey(id)
}
