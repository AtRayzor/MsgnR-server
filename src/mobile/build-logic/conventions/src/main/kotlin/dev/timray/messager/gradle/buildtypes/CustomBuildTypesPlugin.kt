package dev.timray.messager.gradle.buildtypes

import com.android.build.api.dsl.ApplicationBuildType
import com.android.build.api.dsl.CommonExtension
import org.gradle.api.NamedDomainObjectContainer
import org.gradle.api.Plugin
import org.gradle.api.Project

class CustomBuildTypesPlugin: Plugin<Project> {
    override fun apply(target: Project) {
           target.extensions.getByType(CommonExtension::class.java)
               .apply {
                   buildTypes.maybeCreate("staging")
                       .also { bt -> bt.matchingFallbacks.add("release")   }
               }
    }
}

fun NamedDomainObjectContainer<ApplicationBuildType>.staging(
    action: ApplicationBuildType.() -> Unit
) = getByName("staging", action)