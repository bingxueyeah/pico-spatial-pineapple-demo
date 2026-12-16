package com.pico.demo.pineapple.content

import com.pico.spatial.core.ecs.BoundingBox
import com.pico.spatial.core.ecs.Entity
import com.pico.spatial.core.ecs.ModelEntity
import com.pico.spatial.core.ecs.resource.MeshModel
import com.pico.spatial.core.ecs.resource.MeshResource
import com.pico.spatial.core.ecs.resource.UnlitMaterial
import com.pico.spatial.core.math.Color4
import com.pico.spatial.core.math.Vector3
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * An original, code-owned pineapple. Geometry is built once and batched by colour.
 * A baked directional tint keeps the demo legible in any Shared Space lighting.
 */
class PineappleScene : AutoCloseable {
    val root = Entity()
    private val meshes = mutableListOf<MeshResource>()
    private val materials = mutableListOf<UnlitMaterial>()
    private var closed = false

    init {
        try {
            val geometry = Geometry()
            geometry.body()
            geometry.scales()
            geometry.crown()
            geometry.batches.forEach { (key, vertices) ->
                val mesh = MeshResource.createWithMeshModel(
                    model = MeshModel(
                        positions = vertices,
                        triangleIndices = vertices.indices.toList(),
                    ),
                    bounds = bounds(vertices),
                    name = "pineapple_${key.family}_${key.shade}",
                )
                meshes += mesh
                val material = UnlitMaterial.create()
                materials += material
                material.setBaseColor(key.color())
                root.addChild(ModelEntity(mesh, material))
            }
        } catch (failure: Exception) {
            close()
            throw failure
        }
    }

    override fun close() {
        if (closed) return
        closed = true
        // Consumers must be destroyed before their shared mesh/material resources.
        root.destroy(true)
        materials.forEach { it.close() }
        meshes.forEach { it.close() }
        materials.clear()
        meshes.clear()
    }

    private data class Tint(val family: Int, val shade: Int) {
        fun color(): Color4 {
            val light = 0.53f + shade * 0.055f
            val base = when (family) {
                0 -> floatArrayOf(0.68f, 0.37f, 0.08f) // recessed amber rind
                1 -> floatArrayOf(1.00f, 0.73f, 0.22f) // golden raised scales
                2 -> floatArrayOf(0.57f, 0.34f, 0.12f) // small fruit eyes
                else -> floatArrayOf(0.30f, 0.68f, 0.25f) // leaf crown
            }
            return Color4(
                min(1f, base[0] * light),
                min(1f, base[1] * light),
                min(1f, base[2] * light),
                1f,
            )
        }
    }

    private class Geometry {
        val batches = linkedMapOf<Tint, MutableList<Vector3>>()
        private val centerY = -0.12f
        private val radius = 0.165f
        private val halfHeight = 0.255f

        private fun surface(latitude: Float, longitude: Float, lift: Float = 0f): Vector3 {
            // Slightly squared shoulders give the fruit a pineapple silhouette.
            val r = radius * max(0f, cos(latitude)).pow(0.67f) + lift
            return Vector3(
                r * sin(longitude),
                centerY + halfHeight * sin(latitude),
                r * cos(longitude),
            )
        }

        fun body() {
            val rings = 28
            val sides = 48
            for (row in 0 until rings) {
                val a = (-PI / 2 + PI * row / rings).toFloat()
                val b = (-PI / 2 + PI * (row + 1) / rings).toFloat()
                for (col in 0 until sides) {
                    val u = (2 * PI * col / sides).toFloat()
                    val v = (2 * PI * (col + 1) / sides).toFloat()
                    val p = surface(a, u)
                    val q = surface(a, v)
                    val r = surface(b, v)
                    val s = surface(b, u)
                    triangle(p, q, r, 0)
                    triangle(p, r, s, 0)
                }
            }
        }

        fun scales() {
            val rows = 11
            val columns = 18
            val rowStep = 2.48f / rows
            val colStep = (2 * PI / columns).toFloat()
            for (row in 0 until rows) {
                val latitude = -1.24f + (row + 0.5f) * rowStep
                for (col in 0 until columns) {
                    val longitude = col * colStep + (row % 2) * colStep * 0.5f
                    val top = surface(latitude + rowStep * 0.46f, longitude, 0.0015f)
                    val right = surface(latitude, longitude + colStep * 0.46f, 0.0015f)
                    val bottom = surface(latitude - rowStep * 0.46f, longitude, 0.0015f)
                    val left = surface(latitude, longitude - colStep * 0.46f, 0.0015f)
                    val peak = surface(latitude, longitude, 0.0065f)
                    triangle(top, right, peak, 1)
                    triangle(right, bottom, peak, 1)
                    triangle(bottom, left, peak, 1)
                    triangle(left, top, peak, 1)

                    // A tiny brown diamond eye with a short golden pointed tip.
                    val eyeTop = surface(latitude + 0.020f, longitude, 0.007f)
                    val eyeRight = surface(latitude, longitude + 0.027f, 0.007f)
                    val eyeBottom = surface(latitude - 0.020f, longitude, 0.007f)
                    val eyeLeft = surface(latitude, longitude - 0.027f, 0.007f)
                    val eyePeak = surface(latitude + 0.003f, longitude, 0.010f)
                    triangle(eyeTop, eyeRight, eyePeak, 2)
                    triangle(eyeRight, eyeBottom, eyePeak, 2)
                    triangle(eyeBottom, eyeLeft, eyePeak, 2)
                    triangle(eyeLeft, eyeTop, eyePeak, 2)
                }
            }
        }

        fun crown() {
            // Outer leaves curve out; the inner shoots remain tall and upright.
            for (ring in 0..2) {
                val count = if (ring == 0) 9 else if (ring == 1) 7 else 5
                for (index in 0 until count) {
                    val angle = (2 * PI * index / count + ring * 0.49).toFloat()
                    val height = when (ring) { 0 -> 0.19f; 1 -> 0.28f; else -> 0.34f }
                    val reach = when (ring) { 0 -> 0.20f; 1 -> 0.13f; else -> 0.055f }
                    val width = when (ring) { 0 -> 0.036f; 1 -> 0.029f; else -> 0.024f }
                    leaf(angle, height + 0.012f * sin(index * 2f), reach, width)
                }
            }
        }

        private fun leaf(angle: Float, height: Float, reach: Float, width: Float) {
            val outward = Vector3(sin(angle), 0f, cos(angle))
            val across = Vector3(cos(angle), 0f, -sin(angle))
            fun point(t: Float, side: Int): Vector3 {
                val spread = reach * t.pow(1.7f) + 0.013f
                // Float sin(PI) can be slightly negative; fractional powers need >= 0.
                val taper = max(0f, sin(PI.toFloat() * t)).pow(0.65f)
                val halfWidth = width * taper + 0.001f * (1f - t)
                val ridge = if (side == 0) 0.007f * sin(PI.toFloat() * t) else 0f
                return Vector3(
                    outward.x * spread + across.x * halfWidth * side,
                    0.10f + height * (sin(t * PI.toFloat() * 0.65f) / sin(PI.toFloat() * 0.65f)) + ridge,
                    outward.z * spread + across.z * halfWidth * side,
                )
            }
            for (segment in 0 until 12) {
                val a = segment / 12f
                val b = (segment + 1) / 12f
                for (side in listOf(-1, 1)) {
                    val p = point(a, side)
                    val q = point(b, side)
                    val r = point(b, 0)
                    val s = point(a, 0)
                    triangle(p, q, r, 3, doubleSided = true)
                    triangle(p, r, s, 3, doubleSided = true)
                }
            }
        }

        private fun triangle(
            a: Vector3, b: Vector3, c: Vector3,
            family: Int, doubleSided: Boolean = false,
        ) {
            val ab = b - a
            val ac = c - a
            var nx = ab.y * ac.z - ab.z * ac.y
            var ny = ab.z * ac.x - ab.x * ac.z
            var nz = ab.x * ac.y - ab.y * ac.x
            val length = sqrt(nx * nx + ny * ny + nz * nz)
            if (length < 0.00000001f) return
            val midpoint = (a + b + c) / 3f
            val reversed = if (family == 3) ny < 0f else
                nx * midpoint.x + ny * (midpoint.y - centerY) + nz * midpoint.z < 0f
            if (reversed) { nx = -nx; ny = -ny; nz = -nz }
            val diffuse = max(0f, (-0.45f * nx + 0.72f * ny + 0.53f * nz) / length)
            val shade = (diffuse * 9f).toInt().coerceIn(0, 9)
            val vertices = batches.getOrPut(Tint(family, shade)) { mutableListOf() }
            vertices.add(a)
            vertices.add(if (reversed) c else b)
            vertices.add(if (reversed) b else c)
            if (doubleSided) {
                vertices.add(a)
                vertices.add(if (reversed) b else c)
                vertices.add(if (reversed) c else b)
            }
        }
    }

    private fun bounds(vertices: List<Vector3>): BoundingBox {
        val lo = Vector3(
            vertices.minOf { it.x }, vertices.minOf { it.y }, vertices.minOf { it.z },
        )
        val hi = Vector3(
            vertices.maxOf { it.x }, vertices.maxOf { it.y }, vertices.maxOf { it.z },
        )
        return BoundingBox(center = (lo + hi) / 2f, halfExtent = (hi - lo) / 2f)
    }
}
