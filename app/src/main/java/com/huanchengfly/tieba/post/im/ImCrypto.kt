package com.huanchengfly.tieba.post.im

import android.util.Base64
import java.security.KeyFactory
import java.security.SecureRandom
import java.security.spec.X509EncodedKeySpec
import javax.crypto.Cipher
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/** IM 会话密钥派生及 RSA/AES 加解密。 */
object ImCrypto {
    private const val RSA_PUBLIC_KEY_BASE64 =
        "MIIBIjANBgkqhkiG9w0BAQEFAAOCAQ8AMIIBCgKCAQEAwQpwBZxXJV/JVRF/uNfy" +
            "MSdu7YWwRNLM8+2xbniGp2iIQHOikPpTYQjlQgMi1uvq1kZpJ32rHo3hkwjy2l0l" +
            "Fwr3u4Hk2Wk7vnsqYQjAlYlK0TCzjpmiI+OiPOUNVtbWHQiLiVqFtzvpvi4AU7C1" +
            "iKGvc/4IS45WjHxeScHhnZZ7njS4S1UgNP/GflRIbzgbBhyZ9kEW5/OO5YfG1fy6" +
            "r4KSlDJw4o/mw5XhftyIpL+5ZBVBC6E1EIiP/dd9AbK62VV1PByfPMHMixpxI3GM" +
            "2qwcmFsXcCcgvUXJBa9k6zP8dDQ3csCM2QNT+CQAOxthjtp/TFWaD7MzOdsIYb3T" +
            "HwIDAQAB"

    private val rsaCipher: Cipher by lazy {
        val der = Base64.decode(RSA_PUBLIC_KEY_BASE64, Base64.NO_WRAP)
        val publicKey = KeyFactory.getInstance("RSA").generatePublic(X509EncodedKeySpec(der))
        Cipher.getInstance("RSA/ECB/PKCS1Padding").apply { init(Cipher.ENCRYPT_MODE, publicKey) }
    }

    private val secureRandom = SecureRandom()

    fun generateSecKey(): ByteArray = ByteArray(ImConstants.SEC_KEY_LENGTH).also { secureRandom.nextBytes(it) }

    /** 按 RFC 2898 对原始字节执行 PBKDF2-HMAC-SHA1，避免 PBEKeySpec 的字符编码歧义。 */
    fun pbkdf2HmacSha1(password: ByteArray, salt: ByteArray, iterations: Int, keyLength: Int): ByteArray {
        val mac = Mac.getInstance("HmacSHA1")
        mac.init(SecretKeySpec(password, "HmacSHA1"))
        val hLen = mac.macLength
        val blocks = (keyLength + hLen - 1) / hLen
        val result = ByteArray(keyLength)
        var offset = 0
        for (block in 1..blocks) {
            val blockIndex = byteArrayOf(
                (block ushr 24).toByte(),
                (block ushr 16).toByte(),
                (block ushr 8).toByte(),
                block.toByte(),
            )
            mac.update(salt)
            var u = mac.doFinal(blockIndex)
            val t = u.copyOf()
            for (round in 1 until iterations) {
                u = mac.doFinal(u)
                for (i in t.indices) t[i] = (t[i].toInt() xor u[i].toInt()).toByte()
            }
            val n = minOf(hLen, keyLength - offset)
            System.arraycopy(t, 0, result, offset, n)
            offset += n
        }
        return result
    }

    fun deriveAesKey(secKey: ByteArray): ByteArray = pbkdf2HmacSha1(
        password = secKey,
        salt = ImConstants.PBKDF2_SALT,
        iterations = ImConstants.PBKDF2_ITERATIONS,
        keyLength = ImConstants.AES_KEY_LENGTH,
    )

    fun aesEcbEncrypt(data: ByteArray, aesKey: ByteArray): ByteArray {
        val cipher = Cipher.getInstance("AES/ECB/PKCS5Padding")
        cipher.init(Cipher.ENCRYPT_MODE, SecretKeySpec(aesKey, "AES"))
        return cipher.doFinal(data)
    }

    fun aesEcbDecrypt(data: ByteArray, aesKey: ByteArray): ByteArray {
        val cipher = Cipher.getInstance("AES/ECB/PKCS5Padding")
        cipher.init(Cipher.DECRYPT_MODE, SecretKeySpec(aesKey, "AES"))
        return cipher.doFinal(data)
    }

    fun wrapSecKey(secKey: ByteArray): ByteArray = rsaCipher.doFinal(secKey)
}
