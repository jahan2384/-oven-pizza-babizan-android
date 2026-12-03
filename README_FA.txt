OVEN PIZZA BABIZAN - نسخه اندروید
================
Package: com.babizan.ovenpizza
Display Name: OVEN PIZZA BABIZAN

این همان 3 صفحه طرح خودت است (P1 CONNECT + پاور، P2 دما/زمان، P3 تایم پخت) با عکس فر و لوگو.

فرق اندروید با آیفون:
- اندروید اجازه می‌دهد اپ خودش به وای‌فای BABIZAN وصل شود.
- با زدن دکمه «اتصال به وای‌فای BABIZAN» بار اول وصل می‌شود، از دفعه بعد خودش وصل می‌ماند.
- خروجی مستقیم APK می‌گیری و بدون پلی‌استور با بارکد پخش می‌کنی.

روش ساخت (5 دقیقه با Android Studio):
1. Android Studio (آخرین نسخه) را نصب کن
2. File > Open > همین پوشه OVEN-PIZZA-BABIZAN-android را باز کن
3. بگذار Gradle Sync تمام شود
4. گوشی اندروید را با کابل وصل کن، USB Debugging را روشن کن و Run بزن
5. برای فایل نصب: Build > Generate Signed App Bundle / APK > APK > یک key بساز > خروجی app-release.apk

بدون کامپیوتر (با Codemagic از همین ویندوز):
1. محتویات این پوشه را در GitHub بگذار (ریپو oven-pizza-babizan-android)
2. در codemagic.io ثبت‌نام کن، ریپو را وصل کن، نوع Android انتخاب کن
3. Start build بزن، خروجی APK می‌گیری

پخش با بارکد (مخصوص اندروید، خیلی راحت):
- فایل app-release.apk را بگذار روی سایتت، مثلا https://sitet.com/BABIZAN.apk
- آدرسش را بده تا QR نصبش را بسازم
- مشتری: اسکن > دانلود > Install > باز کردن OVEN PIZZA BABIZAN > دکمه اتصال به BABIZAN

تا قبل از APK:
- روی اندروید مثل آیفون لازم نیست TestFlight. همان فایل BABIZAN-app.html را با Chrome باز کن > منو > Add to Home screen. آیکون فر می‌آید و مثل اپ تمام‌صفحه باز می‌شود.

اتصال:
SSID: BABIZAN
PASS: 12345678
آدرس: http://192.168.4.1
APIها: /api/status , /start , /stop , /set?temp=&time= , /lamp?state= , /mute?state=
