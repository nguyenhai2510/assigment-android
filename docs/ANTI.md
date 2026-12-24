# Hướng dẫn mở và chạy dự án QLSV trên Antigravity IDE (không cần Android Studio)

Tài liệu này hướng dẫn cách thiết lập và chạy ứng dụng Android **QLSV** trực tiếp trên **Antigravity IDE** bằng **Android CLI** và **Gradle Wrapper**, không cần mở Android Studio.

---

## 1. Thứ tự chạy dự án hằng ngày

1. **Mở thư mục dự án**
   - Trong Antigravity IDE, chọn **File → Open Folder...** và mở thư mục gốc của dự án (`qlsv`).
   - Đợi góc dưới bên trái hiện **`Java: Ready`**.

2. **Mở Terminal trong IDE**
   - Nhấn **`Ctrl + ~`** (hoặc menu **Terminal → New Terminal**).
   - Đảm bảo Terminal đang ở thư mục gốc dự án (`...\qlsv`).

3. **Khởi động máy ảo `Pixel_5`** *(chỉ chạy 1 lần lúc bắt đầu phiên làm việc)*
   ```powershell
   android emulator start Pixel_5
   ```
   - Chờ đến khi cửa sổ máy ảo hiện lên và Terminal báo `Virtual device successfully started`.

4. **Build, cài đặt và mở ứng dụng**
   ```powershell
   cd app
   android run
   ```
   - Lệnh này tự động build bản debug, cài lên máy ảo và mở màn hình đăng nhập (`LoginActivity`).
   - **Mỗi khi sửa code xong:** giữ nguyên máy ảo đang mở và chỉ cần chạy lại **`android run`**.

5. **Chạy kiểm thử** *(tùy chọn, chạy từ thư mục gốc `qlsv` — gõ `cd ..` nếu đang ở trong `app`)*
   ```powershell
   # Unit test (không cần bật máy ảo)
   .\gradlew.bat :app:testDebugUnitTest

   # UI test (cần máy ảo hoặc thiết bị đang chạy)
   .\gradlew.bat :app:connectedDebugAndroidTest
   ```

6. **Tắt máy ảo khi làm xong**
   ```powershell
   android emulator stop Pixel_5
   ```
   *(Hoặc bấm nút `X` đóng cửa sổ máy ảo).*

---

## 2. Cách chạy thay thế bằng Gradle + ADB (từ thư mục gốc)

Nếu không dùng `android run`, bạn có thể đứng ngay tại thư mục gốc dự án (`qlsv`) và chạy:

```powershell
.\gradlew.bat :app:installDebug
adb shell am start -n com.example.qlsv/.LoginActivity
```

Chỉ build kiểm tra lỗi biên dịch (không cần máy ảo):

```powershell
.\gradlew.bat :app:assembleDebug
```

---

## 3. Thiết lập môi trường lần đầu (chỉ làm 1 lần trên máy mới)

### 3.1. Yêu cầu sẵn có
- **JDK 21** (ví dụ: `C:\Program Files\Java\jdk-21.0.11`).
- **Android SDK** và máy ảo **AVD** (ví dụ `Pixel_5`). File `local.properties` ở thư mục gốc phải trỏ đúng `sdk.dir` (file này không đưa lên Git).
- Extension nên cài trong Antigravity IDE: **Extension Pack for Java** và **XML (Red Hat)**.

### 3.2. Cài đặt Android CLI (Windows)
Mở Command Prompt (`cmd`) và chạy:

```cmd
curl -fsSL https://dl.google.com/android/cli/latest/windows_x86_64/install.cmd -o "%TEMP%\i.cmd" && "%TEMP%\i.cmd"
android init
```

### 3.3. Cấu hình PowerShell `$PROFILE` (tránh lỗi không nhận lệnh `android`)
Chạy 1 lần trong PowerShell:

```powershell
New-Item -ItemType Directory -Force -Path (Split-Path $PROFILE) | Out-Null
Add-Content -Path $PROFILE -Value '$env:Path = "$env:USERPROFILE\AppData\AndroidCLI;$env:Path"'
Add-Content -Path $PROFILE -Value '$env:JAVA_HOME = "C:\Program Files\Java\jdk-21.0.11"'
. $PROFILE
```

*(Nếu PowerShell báo chặn chạy script, chạy `Set-ExecutionPolicy -Scope CurrentUser RemoteSigned -Force` rồi chạy lại `. $PROFILE`).*

### 3.4. Cấu hình `settings.json` trong Antigravity IDE
Mở **User Settings (JSON)** (`Ctrl + Shift + P` → `Preferences: Open User Settings (JSON)`) và đảm bảo có các mục sau (chỉnh đường dẫn nếu JDK hoặc username khác):

```json
{
  "java.jdt.ls.java.home": "C:\\Program Files\\Java\\jdk-21.0.11",
  "java.import.gradle.java.home": "C:\\Program Files\\Java\\jdk-21.0.11",
  "java.configuration.runtimes": [
    {
      "name": "JavaSE-21",
      "path": "C:\\Program Files\\Java\\jdk-21.0.11",
      "default": true
    }
  ],
  "terminal.integrated.env.windows": {
    "JAVA_HOME": "C:\\Program Files\\Java\\jdk-21.0.11",
    "PATH": "C:\\Users\\<TEN_USER>\\AppData\\AndroidCLI;C:\\Program Files\\Java\\jdk-21.0.11\\bin;${env:PATH}"
  }
}
```

Sau khi lưu (`Ctrl + S`), chạy `Ctrl + Shift + P` → **Developer: Reload Window**.

---

## 4. Xử lý các lỗi thường gặp

| Lỗi gặp phải | Nguyên nhân | Cách khắc phục |
| --- | --- | --- |
| `android : The term 'android' is not recognized` | Terminal mở trước khi cài CLI hoặc chưa nạp `PATH` mới. | Cấu hình `$PROFILE` ở mục 3.3 hoặc khởi động lại Antigravity IDE / Windows. |
| `Project ':' (variant 'debug') is not an Android application` | Chạy `android run` ở thư mục gốc thay vì thư mục module `app`. | Chạy `cd app` trước rồi mới chạy `android run`. |
| `jlink executable ... redhat.java ...\jre\...\bin\jlink.exe does not exist` | Gradle Daemon đang chạy ngầm bằng JRE đi kèm extension Java (thiếu `jlink.exe`). | Ở thư mục gốc chạy `.\gradlew.bat --stop`, cấu hình `settings.json` theo mục 3.4, sau đó chạy lại `cd app; android run`. |
| Gradle báo lỗi cache bất thường | Cache build cũ bị lệch. | Ở thư mục gốc chạy `.\gradlew.bat clean :app:assembleDebug`. |
