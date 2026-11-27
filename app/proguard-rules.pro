# R8 rules for release builds.
#
# No custom rules are needed: Retrofit, OkHttp, kotlinx.serialization, Hilt and Navigation 3 ship
# their own consumer rules, and the @Serializable DTOs and navigation keys are kept by the
# kotlinx.serialization rules.
