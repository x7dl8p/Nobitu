---
name: shizuku-integration
description: Use when building an Android app that needs elevated privileges via Shizuku (ADB/root-level APIs without full root). Covers setup, permission flow, Binder API calls, and User Services.
---

# Shizuku Integration Skill

## When to use this skill

- App needs shell/system-level permissions (record calls, write secure settings, install APKs, etc.)
- Device is non-rooted but has ADB or Shizuku running
- Need to bypass Google Dialer / system restrictions on Android 12+

## Dependencies (app/build.gradle)

```groovy
def shizuku_version = '13.1.5'
implementation "dev.rikka.shizuku:api:$shizuku_version"
implementation "dev.rikka.shizuku:provider:$shizuku_version"
```

## AndroidManifest.xml

Inside `<application>`:

```xml
<provider
    android:name="rikka.shizuku.ShizukuProvider"
    android:authorities="${applicationId}.shizuku"
    android:multiprocess="false"
    android:enabled="true"
    android:exported="true"
    android:permission="android.permission.INTERACT_ACROSS_USERS_FULL" />
```

Inside `<manifest>`:

```xml
<uses-permission android:name="dev.rikka.shizuku.REQUEST_PERMISSION" />
```

## Permission flow (Kotlin)

```kotlin
// 1. Check if Shizuku is alive
if (!Shizuku.pingBinder()) return // not running

// 2. Check permission
val granted = Shizuku.checkSelfPermission() == PackageManager.PERMISSION_GRANTED

// 3. Request if needed
if (!granted) Shizuku.requestPermission(REQUEST_CODE)

// 4. Listen for result
Shizuku.addRequestPermissionResultListener { requestCode, grantResult ->
    val ok = grantResult == PackageManager.PERMISSION_GRANTED
}
```

## Binder API call pattern

```kotlin
val ipm = IPackageManager.Stub.asInterface(
    ShizukuBinderWrapper(SystemServiceHelper.getSystemService("package"))
)
ipm.grantRuntimePermission(packageName, permission, userId)
```

## User Service pattern (for sustained elevated logic)

**AIDL** (`IMyService.aidl`):

```aidl
interface IMyService {
    void destroy() = 16777114;
    void doPrivilegedWork() = 1;
}
```

**Implementation**:

```kotlin
class MyUserService : IMyService.Stub() {
    override fun destroy() = System.exit(0)
    override fun doPrivilegedWork() { /* runs as UID 2000 shell */ }
}
```

**Bind/Unbind**:

```kotlin
val args = Shizuku.UserServiceArgs(ComponentName(BuildConfig.APPLICATION_ID, MyUserService::class.java.name))
    .processNameSuffix("my_service")
    .debuggable(BuildConfig.DEBUG)
    .version(BuildConfig.VERSION_CODE)

Shizuku.bindUserService(args, connection)
Shizuku.unbindUserService(args, connection, true)
```

## Key rules

- Always call `Shizuku.pingBinder()` before any API call
- User Service runs in separate process — communicate only via AIDL
- `destroy()` method ID must be `16777114` exactly
- Shizuku v10+ required for User Services
- On Android 14, ADB-started Shizuku resets on reboot — handle gracefully
