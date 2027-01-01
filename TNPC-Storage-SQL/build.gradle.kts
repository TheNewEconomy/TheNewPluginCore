dependencies {
    compileOnly(project(":TNPC-API"))
    implementation(libs.easysql.api)
    implementation(libs.easysql.impl)
    implementation(libs.easysql.hikaricp)
}
