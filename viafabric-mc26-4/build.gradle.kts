dependencies {
    minecraft("com.mojang:minecraft:26.4-rc-1")

    implementation(fabricApi.module("fabric-api-base", "0.168.1+26.4"))
    implementation(fabricApi.module("fabric-resource-loader-v0", "0.168.1+26.4"))
    implementation(fabricApi.module("fabric-command-api-v2", "0.168.1+26.4"))
    implementation(fabricApi.module("fabric-lifecycle-events-v1", "0.168.1+26.4"))
    implementation(fabricApi.module("fabric-screen-api-v1", "0.168.1+26.4"))
    implementation(fabricApi.module("fabric-registry-sync-v0", "0.168.1+26.4"))
    implementation(fabricApi.module("fabric-permission-api-v1", "0.168.1+26.4"))
    compileOnly("com.terraformersmc:modmenu:22.0.0-alpha.4")
}
