package com.huanchengfly.tieba

import org.gradle.api.GradleException
import org.gradle.api.Project
import org.gradle.api.artifacts.VersionCatalog
import org.gradle.api.artifacts.VersionCatalogsExtension
import org.gradle.kotlin.dsl.getByType

val Project.libs
    get(): VersionCatalog = extensions.getByType<VersionCatalogsExtension>().named("libs")

val Project.sdks
    get(): VersionCatalog = extensions.getByType<VersionCatalogsExtension>().named("sdks")

fun VersionCatalog.findVersionInt(alias: String): Int {
    val version = findVersion(alias).get()
    return version.requiredVersion.toIntOrNull() ?: throw GradleException("Invalid version ${version.displayName}")
}
