android {
    lint {
        abortOnError = true
        warningsAsErrors = true
        checkDependencies = true
        // These checks compare against the newest release, so their result changes
        // with the calendar instead of the code.
        disable += "AndroidGradlePluginVersion"
        disable += "GradleDependency"
        disable += "NewerVersionAvailable"
        disable += "OldTargetApi"
    }
}
