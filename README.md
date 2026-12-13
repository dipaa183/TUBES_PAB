JALANKAN XAMPP

Ingat adb reverse harus diulang setiap emulator dinyalakan ulang. Simpan dua perintahnya di catatan: $adb = ... lalu & $adb reverse tcp:3000 tcp:3000.
Jangan commit LAPTOP_IP dan alamat localhost kalau teman-temanmu memakai cara lain. Sebelum git add, cek dulu ApiConfig.kt.

1. command prompt: administratoor
netsh advfirewall firewall add rule name="Ikiloh API" dir=in action=allow protocol=TCP localport=3000 profile=any

& "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" reverse tcp:3000 tcp:3000


--- JALANKAN DEVICE EMULATOR---

2. CEK HOST DI POWERSHELL:
Itu dijalankan di PowerShell di laptopmu, bukan di emulator dan bukan di Android Studio. Perintah itu yang akan "menyuruh" emulator melakukan tesnya.

Cara membukanya

VS Code: menu Terminal → New Terminal. Pastikan tab terminalnya bertuliskan powershell.
Android Studio: klik tab Terminal di bagian paling bawah jendela (ikon kotak hitam >_).
Windows: tekan tombol Windows, ketik powershell, Enter.

Folder tempat terminal terbuka tidak berpengaruh, jadi tidak perlu cd ke mana pun.

Urutannya

Tempel dan jalankan satu per satu, tekan Enter setiap selesai:

powershell
$adb = "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe"
powershell
& $adb devices
powershell
& $adb reverse tcp:3000 tcp:3000
powershell
& $adb reverse --list
powershell
& $adb shell "printf 'GET / HTTP/1.0\r\n\r\n' | nc -w 3 localhost 3000"

Hal yang perlu diperhatikan:

Pastikan emulator sedang menyala dan backend sedang jalan (npm run dev di terminal lain).
Baris pertama ($adb = ...) hanya menyimpan lokasi adb supaya perintah lainnya pendek. Tidak ada keluaran apa-apa, itu normal.
Variabel $adb hilang kalau terminalnya ditutup. Kalau membuka terminal baru, jalankan baris pertama lagi.


Lalu ubah sementara bagian emulator di ApiConfig.kt:
val BASE_URL: String
    get() = if (isEmulator()) "http://localhost:3000/" else "http://$LAPTOP_IP:3000/"

RERUN
