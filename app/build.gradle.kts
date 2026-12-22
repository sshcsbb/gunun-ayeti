plugins { id("com.android.application") }

android {
    namespace = "org.gununayeti.widget"
    compileSdk = 36

    defaultConfig {
        // DİKKAT: Mağazada yayınlandıktan sonra bu kimlik bir daha değiştirilemez.
        applicationId = "io.github.sshcsbb.gununayeti"
        minSdk = 26
        targetSdk = 36
        versionCode = 2
        versionName = "0.2.0"
    }
    buildTypes {
        release {
            // Aynı kaynaktan hep aynı APK çıksın (F-Droid tekrarlanabilir derleme)
            vcsInfo.include = false
            isMinifyEnabled = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
    }
    // F-Droid: APK içine Google'ın şifreli bağımlılık bloğunu koyma.
    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
    }
}
