name: Build APK
on: [push, workflow_dispatch]
jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - run: unzip -o xxxxxxxx.zip
      - name: Fix versions
        working-directory: DARK-DOLPHIN
        run: |
          sed -i 's/2\.2\.20-2\.0\.4/2.3.14/; s/2\.2\.20/2.4.21/g; s/8\.11\.1/8.13.2/' build.gradle.kts
          sed -i 's/2\.7\.2/2.8.5/g; /kotlinOptions/d' app/build.gradle.kts
          echo 'kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }' >> app/build.gradle.kts
      - uses: actions/setup-java@v4
        with:
          distribution: temurin
          java-version: 17
      - uses: gradle/actions/setup-gradle@v4
        with:
          gradle-version: "8.14.3"
      - run: gradle assembleDebug
        working-directory: DARK-DOLPHIN
      - uses: actions/upload-artifact@v4
        with:
          name: dark-dolphin-apk
          path: DARK-DOLPHIN/app/build/outputs/apk/debug/app-debug.apk
