package com.customcursor.app.ui.components
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.customcursor.app.model.CursorConfig
import com.customcursor.app.model.CursorShape
import kotlin.math.*
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.platform.LocalDensity

private fun arrowPath(s: Float) = android.graphics.Path().apply {
    moveTo(0f, 0f)
    lineTo(0f, s * .75f)
    lineTo(s * .28f, s * .55f)
    lineTo(s * .44f, s * .92f)
    lineTo(s * .56f, s * .88f)
    lineTo(s * .4f, s * .5f)
    lineTo(s * .62f, s * .5f)
    close()
}

private fun arrowIcon(config: CursorConfig, density: Float): PointerIcon {
    // Keep the bitmap under 256 KiB even on high-density displays.
    val size = (config.sizeDp * density).coerceIn(1f, 224f)
    val width = (config.borderThicknessDp * density).coerceIn(0f, 28f)
    val inset = ceil(width / 2) + 1f
    val side = ceil(size + 2 * inset).toInt()
    val bitmap = android.graphics.Bitmap.createBitmap(side, side, android.graphics.Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bitmap)
    canvas.translate(inset, inset)
    val path = arrowPath(size)
    val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG)
    paint.color = config.fillColorArgb
    paint.alpha = (255 * config.opacity).roundToInt()
    canvas.drawPath(path, paint)
    if (width > 0) {
        paint.style = android.graphics.Paint.Style.STROKE
        paint.strokeJoin = android.graphics.Paint.Join.ROUND
        paint.strokeWidth = width
        paint.color = config.borderColorArgb
        canvas.drawPath(path, paint)
    }
    return PointerIcon(android.view.PointerIcon.create(bitmap, inset, inset))
}

@Composable
fun CursorPreviewCanvas(config: CursorConfig, modifier: Modifier=Modifier) {
    val s by animateFloatAsState(config.sizeDp, tween(250), label="s")
    val density = LocalDensity.current.density
    val hover = if (config.shape == CursorShape.ARROW) {
        Modifier.pointerHoverIcon(remember(config, density) { arrowIcon(config, density) })
    } else Modifier
    Box(modifier.then(hover).height(180.dp).clip(RoundedCornerShape(24.dp)).background(MaterialTheme.colorScheme.surfaceVariant).border(1.dp,MaterialTheme.colorScheme.outline,RoundedCornerShape(24.dp)),Alignment.Center){
        Canvas(Modifier.size(s.dp)){
            val fill=Color(config.fillColorArgb).copy(alpha=config.opacity); val border=Color(config.borderColorArgb)
            val stroke=Stroke(config.borderThicknessDp*density, cap=StrokeCap.Round, join=StrokeJoin.Round)
            val sz=s*density; val cx=size.width/2f; val cy=size.height/2f
            when(config.shape){
                CursorShape.ARROW -> {
                    val path = arrowPath(sz).asComposePath()
                    drawPath(path, fill)
                    if (stroke.width > 0) drawPath(path, border, style = stroke)
                }
                CursorShape.CIRCLE->{drawCircle(fill,sz/2,Offset(cx,cy));drawCircle(border,sz/2,Offset(cx,cy),style=stroke)}
                CursorShape.CROSSHAIR->{val g=sz*.15f;drawLine(fill,Offset(cx-sz/2,cy),Offset(cx-g,cy),stroke.width);drawLine(fill,Offset(cx+g,cy),Offset(cx+sz/2,cy),stroke.width);drawLine(fill,Offset(cx,cy-sz/2),Offset(cx,cy-g),stroke.width);drawLine(fill,Offset(cx,cy+g),Offset(cx,cy+sz/2),stroke.width);drawCircle(border,g,Offset(cx,cy),style=stroke)}
                CursorShape.DIAMOND->{val p=Path().apply{moveTo(cx,cy-sz/2);lineTo(cx+sz/2,cy);lineTo(cx,cy+sz/2);lineTo(cx-sz/2,cy);close()};drawPath(p,fill);drawPath(p,border,style=stroke)}
                CursorShape.STAR->{val p=Path();for(i in 0 until 10){val a=Math.PI/5*i-Math.PI/2;val r=if(i%2==0)sz/2 else sz/2*.4f;val x=cx+r*cos(a).toFloat();val y=cy+r*sin(a).toFloat();if(i==0)p.moveTo(x,y) else p.lineTo(x,y)};p.close();drawPath(p,fill);drawPath(p,border,style=stroke)}
                CursorShape.HAND->{val p=Path().apply{moveTo(sz*.3f,sz*.4f);lineTo(sz*.3f,sz*.85f);lineTo(sz*.7f,sz*.85f);lineTo(sz*.7f,sz*.25f);lineTo(sz*.62f,sz*.25f);lineTo(sz*.62f,sz*.15f);lineTo(sz*.52f,sz*.15f);lineTo(sz*.52f,sz*.1f);lineTo(sz*.42f,sz*.1f);lineTo(sz*.42f,sz*.15f);lineTo(sz*.38f,sz*.15f);lineTo(sz*.38f,sz*.25f);lineTo(sz*.3f,sz*.25f);close()};drawPath(p,fill);drawPath(p,border,style=stroke)}
            }
        }
    }
}
