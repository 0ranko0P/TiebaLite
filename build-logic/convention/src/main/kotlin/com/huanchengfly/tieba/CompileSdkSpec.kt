package com.huanchengfly.tieba

import com.android.build.api.dsl.CompileSdkSpec
import com.android.build.api.dsl.CompileSdkVersion
import org.gradle.api.GradleException
import org.gradle.api.artifacts.VersionConstraint

internal fun CompileSdkSpec.release(version: VersionConstraint): CompileSdkVersion {
    val versionString = version.requiredVersion.ifBlank {
        version.preferredVersion.ifBlank {
            version.strictVersion.ifBlank {
                throw GradleException("Invalid sdk version: ${version.displayName}")
            }
        }
    }

    val (major, minor) = versionString.split(".", limit = 2).let {
        it[0].toInt() to it.getOrNull(1)?.toInt()
    }
    return release(major) { minorApiLevel = minor }
}
