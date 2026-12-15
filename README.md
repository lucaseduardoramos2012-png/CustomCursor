CustomCursor

An experimental Android project focused on global mouse cursor customization.

CustomCursor aims to allow users to customize the appearance of their physical mouse pointer when using a Bluetooth or USB-OTG mouse on Android devices.

The project explores different approaches to replacing the native Android mouse pointer while preserving normal mouse movement, clicks, scrolling, and system behavior.

---

🚧 Development Status

Status: Experimental — Looking for developers and contributors.

Global cursor replacement has not been successfully verified on Android 16 / HyperOS 3.

The project has explored Accessibility Services, overlay windows, Android PointerIcon APIs, Shizuku, and ADB-based approaches.

However, no confirmed solution currently meets all the project's requirements:

- Global cursor customization.
- Accurate native mouse positioning.
- Normal left and right mouse clicks.
- Normal scrolling and movement.
- Compatibility with Android 16 / HyperOS 3.
- No root access required.

The project remains open to research, testing, and collaboration.

---

🎯 Project Goals

The main objective is to create a customizable mouse pointer experience for Android.

Planned capabilities include:

- Custom cursor shapes.
- Adjustable cursor size.
- Custom fill and border colors.
- Adjustable opacity.
- Border thickness customization.
- Real-time cursor preview.
- Bluetooth and USB-OTG mouse support.
- System-wide cursor customization.
- Preservation of native mouse interactions.

---

🎨 Cursor Customization

The application includes a visual customization interface with six cursor designs:

1. Arrow
2. Hand
3. Crosshair
4. Circle
5. Diamond
6. Star

Users can experiment with different sizes, colors, borders, and opacity settings.

The visual preview allows users to see their customization before applying it.

Important: The preview and customization interface do not mean that global system cursor replacement is currently working.

---

🔬 Technical Research

Several Android technologies have been investigated during development.

1. Accessibility Services

Android Accessibility Services provide access to certain system events and allow applications to display accessibility overlays.

However, receiving mouse motion events through an accessibility service can interfere with normal event delivery.

A solution must preserve native mouse clicks and movement rather than intercepting them.

2. Android PointerIcon API

Android provides the "PointerIcon" API for customizing pointer appearance in supported contexts.

However, Android 16 does not expose the older global pointer replacement method through the public "IInputManager" interface.

The available APIs do not currently provide a verified system-wide replacement mechanism for this project.

3. Shizuku and ADB

Shizuku and ADB have also been investigated as possible ways to access additional Android system functionality.

However, having elevated shell access does not automatically restore APIs that are absent from the Android version being used.

A compatible and documented implementation still needs to be discovered.

4. Xiaomi HyperOS

The target device is the POCO X6 running Android 16 / HyperOS 3.

No documented Xiaomi-specific API for global mouse pointer replacement has been confirmed so far.

Further investigation into Xiaomi's framework and device-specific behavior would be valuable.

---

📱 Development Environment

Current target environment:

- Device: Xiaomi POCO X6
- Operating system: Android 16
- Interface: HyperOS 3
- Input devices: Bluetooth and USB-OTG mice
- Root: Not required by the project's intended approach

The project is developed with Android technologies, including Kotlin and Jetpack Compose.

---

🧩 Current Project Structure

The codebase includes components for:

- Main application interface.
- Cursor configuration model.
- ViewModel and state management.
- DataStore persistence.
- Cursor preview rendering.
- Accessibility service research.
- Overlay service implementation.
- Shizuku integration experiments.

Some components represent experimental or incomplete approaches and should not be considered verified system-wide cursor functionality.

---

🤝 Contributions Welcome

I'm looking for Android developers, researchers, and enthusiasts who may be able to help solve this challenge.

Experience with any of the following would be especially valuable:

- Android Framework internals.
- InputManager and InputFlinger.
- PointerIcon implementation.
- Android 15 and Android 16 internals.
- Accessibility Services.
- Shizuku and Binder.
- ADB and system-level Android development.
- Xiaomi MIUI / HyperOS framework modifications.

What I'm Looking For

A technically verified approach that allows an application to replace the native mouse pointer globally while preserving:

- Native mouse movement.
- Left and right clicks.
- Mouse wheel scrolling.
- Normal interaction with Android applications.
- Compatibility with Android 16 / HyperOS 3.
- Operation without root access.

If you have a possible solution, documentation, relevant source code, or a device on which you can test an approach, your contribution would be appreciated.

---

⚠️ Important Notes

This project is experimental.

Some previously investigated methods were based on older Android APIs and may not work on newer Android versions.

A successful build does not guarantee that global cursor replacement works on a physical device.

No unsupported API, undocumented Xiaomi feature, or unverified workaround should be considered a confirmed solution.

---

📌 Final Note

CustomCursor started as an attempt to bring desktop-like mouse cursor customization to Android.

Although Android's restrictions have made this more challenging than expected, the project is still available for anyone interested in investigating the problem.

The goal is simple: a truly customizable Android mouse cursor without sacrificing native mouse functionality.

Thank you to everyone willing to investigate, test, and contribute.

Let's see if we can make it possible.
