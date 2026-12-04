plugins { id("com.android.application"); id("org.jetbrains.kotlin.android") }
android {
  namespace = "app.celldemo"
  compileSdk = 34
  ndkVersion = "26.1.10909125"
  defaultConfig {
    applicationId = "app.celldemo.widget"; minSdk = 26; targetSdk = 34
    versionCode = 1; versionName = "0.1.0"; testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    ndk { abiFilters += listOf("arm64-v8a") }
    externalNativeBuild { cmake { cppFlags += "-std=c++17 -O3"; arguments += "-DANDROID_STL=c++_shared" } }
  }
  externalNativeBuild { cmake { path = file("src/main/cpp/CMakeLists.txt"); version = "3.22.1" } }
  kotlinOptions { jvmTarget = "17" }
  compileOptions { sourceCompatibility = JavaVersion.VERSION_17; targetCompatibility = JavaVersion.VERSION_17 }
}
dependencies {
  implementation("androidx.core:core-ktx:1.13.1")
  androidTestImplementation("androidx.test:runner:1.5.2"); androidTestImplementation("androidx.test:core:1.5.0"); androidTestImplementation("androidx.test.ext:junit:1.1.5")
}
