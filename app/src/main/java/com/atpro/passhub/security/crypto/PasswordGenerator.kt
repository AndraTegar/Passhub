package com.atpro.passhub.security.crypto

import java.security.SecureRandom

object PasswordGenerator {
    private const val UPPER = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"
    private const val LOWER = "abcdefghijklmnopqrstuvwxyz"
    private const val DIGITS = "0123456789"
    private const val SYMBOLS = "!@#$%^&*()-_=+?"
    private const val ALL_CHARS = UPPER + LOWER + DIGITS + SYMBOLS

    fun generate(length: Int = 16): String {
        val random = SecureRandom()
        val passwordChars = mutableListOf(
            UPPER[random.nextInt(UPPER.length)],
            LOWER[random.nextInt(LOWER.length)],
            DIGITS[random.nextInt(DIGITS.length)],
            SYMBOLS[random.nextInt(SYMBOLS.length)]
        )

        // Lengkapi sisa panjang karakter secara acak
        repeat((length - passwordChars.size).coerceAtLeast(0)) {
            passwordChars.add(ALL_CHARS[random.nextInt(ALL_CHARS.length)])
        }

        // Acak urutan posisi karakter
        for (i in passwordChars.lastIndex downTo 1) {
            val j = random.nextInt(i + 1)
            val temp = passwordChars[i]
            passwordChars[i] = passwordChars[j]
            passwordChars[j] = temp
        }

        return passwordChars.joinToString("")
    }
}
