# Set Up Virtual Robot on macOS
Last updated December 6, 2026

These steps apply when opening the team’s [virtual_robot_FTC-36963 fork](https://github.com/GraphicEngineer/virtual_robot_FTC-36963) in Android Studio or IntelliJ. It is a fork of the upstream [Beta8397/virtual_robot project](https://github.com/Beta8397/virtual_robot), and can be used as the team copy if you choose to work from the fork. JavaFX is installed in a user-level `dev` folder, separate from the project, so it can be reused by other projects.

## 1. Check your Mac and install Liberica JDK 17

1. Click the Apple menu  and choose **About This Mac**. Check whether the chip or processor says **Apple** (Apple silicon) or **Intel**.
2. Open [BellSoft Liberica JDK downloads](https://bell-sw.com/pages/downloads/). Choose **JDK 17** for macOS and the matching architecture: **ARM 64-bit** for Apple silicon or **x86 64-bit** for Intel. Download and open the installer, then follow its steps.
3. In Android Studio or IntelliJ, open **File → Project Structure → Project**. Set **Project SDK** to **Liberica JDK 17**. If it is not listed, choose **Add JDK from disk** and select the JDK 17 installation.

Java 17 creates class files with version **61**. The project and JavaFX libraries need to use Java 17 together.

## 2. Download and install the JavaFX SDK

The verified team setup uses OpenJFX **17.0.21**. Download the JavaFX SDK for macOS from [Gluon](https://gluonhq.com/products/javafx/), choosing **aarch64** for Apple silicon or **x64** for Intel. Keep JavaFX at version 17 to match the project’s JDK.

1. In Finder, open **Downloads** and double-click the downloaded archive to extract it.
2. In Finder, choose **Go → Home**. Create a folder named `dev` if you do not already have one.
3. Move the extracted `javafx-sdk-17.0.21` folder into `dev`. Inside it, confirm there is a `lib` folder containing the JavaFX libraries.

The expected location is `/Users/<your-username>/dev/javafx-sdk-17.0.21/lib`. Replace `<your-username>` with your macOS account name. Keep the complete JavaFX SDK folder together.

> **Why this matters** `~/dev` is a personal workspace for development tools you may reuse across projects. Keeping the JavaFX SDK there avoids tying it to one checkout or copying the same library into every project. Each student has their own `dev` folder inside their Home folder.

## 3. Check the JavaFX library and module settings

The fork already includes a **JavaFX** library definition and connects it to the `Controller` and `virtual_robot` modules.

1. In Android Studio or IntelliJ, open **File → Project Structure → Libraries** and confirm **JavaFX** points to the `lib` folder inside your SDK.
2. Open **Project Structure → Modules**. Check **Dependencies** for `Controller` and `virtual_robot` and confirm **JavaFX** appears in each list.
3. If the library is missing or unresolved, confirm its class and native library locations point to your local `~/dev/javafx-sdk-17.0.21/lib` folder. If JavaFX is missing from a module’s dependency list, add it there. These IDE settings are tracked by the fork, so tell a mentor if they need a shared correction.

> **Why this matters** A library is reusable code, such as JavaFX. A module is one part of a larger project. Adding JavaFX to a module’s dependencies tells the IDE that the module can use that library when it compiles and runs.

> **Version check** The team has verified JavaFX 17.0.21 with Liberica JDK 17. JavaFX 17 LTS ended in October 2026. Before moving to JDK 25, mentors should validate the project and choose a compatible JavaFX release.

The shared JavaFX library and **Main** run configuration use `$USER_HOME$/dev/javafx-sdk-17.0.21/lib`. The `$USER_HOME$` setting resolves to each student’s own Home folder. Keep the path lowercase `dev` in both settings.

## 4. Check the Main run configuration

The fork already includes a **Main** run configuration with Liberica 17 and the JavaFX runtime options.

1. Open **Run → Edit Configurations…** and select **Main**.
2. Confirm the JRE is **Liberica 17** and the VM options point to your JavaFX SDK `lib` folder and include `--add-modules javafx.controls,javafx.fxml`.
3. If the configuration is missing or points to another location, set the module path to your own JavaFX `lib` folder, replacing `<your-username>` with your macOS account name. Avoid saving a personal absolute path into the shared run configuration:

   ```text
   --module-path "/Users/<your-username>/dev/javafx-sdk-17.0.21/lib" --add-modules javafx.controls,javafx.fxml
   ```

The path in VM options must point to the same JavaFX SDK `lib` folder you added to the IDE library.

> **Why this matters** The IDE library helps the project compile against JavaFX. The run configuration supplies JavaFX’s module path when Java starts the app. Keeping launch options here makes them easy to understand and adjust for each computer.

## 5. Use the Biobuzz setup in the fork

The fork includes `Controller/src/virtual_robot/games/Biobuzz.java`. Its `Controller/src/virtual_robot/config/Config.java` already selects `new Biobuzz()` and uses the stock field image `/virtual_robot/assets/biobuzz648.bmp`. Students using the fork do not need to add the class or edit the game or background settings. Do not add the custom `biobuzz_field.png`.

> **Why this matters** Developers keep app settings together in configuration so they can see and change choices such as the background image or selected game in one place. Here, the configuration selects `Biobuzz()`, whose game behavior and physics are defined in the class Sid created.

If you want to test with a physical controller, find the controller setting in the `Config` source and set it to `false` to enable the plugged-in USB controller. Mac students may need a USB-to-USB-C adapter to connect the team controller. Restore the shared setting before committing other changes.

## 6. Run the simulator

1. Return to Android Studio or IntelliJ. Select **Main** in the project and click **Run ▶**.
2. The run configuration should load JavaFX from the SDK `lib` folder in your `dev` directory. A successful setup opens the simulator window with the Biobuzz game and field.
3. If the error says `javafx.fxml` is missing, check that the VM options include `javafx.fxml` and that the module path points to the JavaFX SDK `lib` folder. Also confirm the JavaFX library is added to the project modules.
4. If you see an unsupported class-file version error, check that the Project SDK is Liberica JDK 17 and that the JavaFX SDK is version 17. Then rebuild the project and run **Main** again.

## Mentor PR checklist

- [ ] Keep `Controller/src/virtual_robot/games/Biobuzz.java` and the `new Biobuzz()` setting in `Controller/src/virtual_robot/config/Config.java` in the team fork.
- [ ] Keep the stock `/virtual_robot/assets/biobuzz648.bmp` background. Do not include the unused custom `biobuzz_field.png`.
- [ ] Keep the JavaFX IDE library, module dependencies, and shared **Main** run configuration in the fork. Use `$USER_HOME$` and matching `dev` capitalization in both library and runtime paths.
- [ ] Confirm the project SDK and language level use Java 17. The current IntelliJ project metadata sets `JDK_17`, while the compiler settings do not declare a separate bytecode target.
- [ ] Use the team README as the student entry point and preserve the upstream README separately as reference documentation.
- [ ] Leave each student’s downloaded JavaFX SDK and personal absolute paths out of PRs. They live in that student’s `~/dev/` folder and IDE settings.
- [ ] Include this setup guide in the team fork so students can install the JavaFX SDK and verify their local paths.
