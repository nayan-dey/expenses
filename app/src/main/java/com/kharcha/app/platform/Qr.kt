package com.kharcha.app.platform

import android.content.Context
import android.net.Uri
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter

/**
 * QR codes for joining a Mandli.
 *
 * The code on screen holds a web link, not just the six letters: a friend who does not have
 * Kharcha yet can point their phone's camera at it and land on the download page. A friend who
 * has Kharcha scans it from the "Join" box, and [codeFrom] picks the six letters out of the link.
 */
object Qr {

    /** The letters and digits a join code is made of. No 0, O, 1 or I, which look alike. */
    const val ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
    const val CODE_LENGTH = 6

    fun inviteLink(code: String): String = "https://github.com/nayan-dey/expenses/releases/latest?mandli=$code"

    /** Tidies what was typed: capitals only, no spaces or dashes. */
    fun clean(typed: String): String = typed.uppercase().filter { it in ALPHABET }.take(CODE_LENGTH)

    /** The join code inside a scanned QR (a link with `mandli=`), or the text itself if it is a bare code. */
    fun codeFrom(scanned: String): String {
        val fromLink = runCatching { Uri.parse(scanned.trim()).getQueryParameter("mandli") }.getOrNull()
        return clean(fromLink ?: scanned)
    }

    /**
     * Opens Google Play services' scanner: a full-screen camera that hands back what the code
     * says. It needs no camera permission, because the camera belongs to Play services, not to us.
     */
    fun scan(context: Context, onCode: (String) -> Unit, onProblem: (String) -> Unit) {
        val broken = "The scanner could not open on this phone. Type the code instead."
        runCatching {
            GmsBarcodeScanning.getClient(context).startScan()
                .addOnSuccessListener { barcode ->
                    val text = barcode.rawValue
                    if (text.isNullOrBlank()) onProblem("That code could not be read.") else onCode(text)
                }
                .addOnFailureListener { onProblem(broken) }
        }.onFailure { onProblem(broken) }
    }

    /** The squares of a QR code for this text: `true` is a dark square. Null if it cannot be drawn. */
    fun squares(text: String): Array<BooleanArray>? = runCatching {
        // Width and height 0 ask for the code's natural size: one cell per square.
        val matrix = QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, 0, 0, mapOf(EncodeHintType.MARGIN to 1))
        Array(matrix.height) { y -> BooleanArray(matrix.width) { x -> matrix.get(x, y) } }
    }.getOrNull()
}
