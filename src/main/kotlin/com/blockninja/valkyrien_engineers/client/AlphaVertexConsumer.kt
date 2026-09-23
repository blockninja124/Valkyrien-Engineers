package com.blockninja.valkyrien_engineers.client

import com.mojang.blaze3d.vertex.VertexConsumer

// Vibed, I won't lie. I don't understand rendering.
class AlphaVertexConsumer(private val d: VertexConsumer, private val alpha: Float) : VertexConsumer {
    override fun vertex(x: Double, y: Double, z: Double) = apply { d.vertex(x, y, z) }
    override fun color(r: Int, g: Int, b: Int, a: Int) = apply { d.color(r, g, b, (a * alpha).toInt()) }
    override fun uv(u: Float, v: Float) = apply { d.uv(u, v) }
    override fun overlayCoords(u: Int, v: Int) = apply { d.overlayCoords(u, v) }
    override fun uv2(u: Int, v: Int) = apply { d.uv2(u, v) }
    override fun normal(x: Float, y: Float, z: Float) = apply { d.normal(x, y, z) }
    override fun endVertex() = d.endVertex()
    override fun defaultColor(r: Int, g: Int, b: Int, a: Int) = d.defaultColor(r, g, b, (a * alpha).toInt())
    override fun unsetDefaultColor() = d.unsetDefaultColor()

    // putBulkData (used by block models) goes through this method with alpha = 1
    override fun vertex(
        x: Float, y: Float, z: Float, r: Float, g: Float, b: Float, a: Float,
        u: Float, v: Float, overlay: Int, light: Int, nx: Float, ny: Float, nz: Float
    ) = d.vertex(x, y, z, r, g, b, a * alpha, u, v, overlay, light, nx, ny, nz)
}
