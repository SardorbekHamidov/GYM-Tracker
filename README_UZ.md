# GYM Tracker — yangilangan loyiha

Ushbu arxiv foydalanuvchi yuborgan `GYM-Tracker-main.zip` asosida tayyorlandi. 12 kunlik mashg‘ulot rejasi va mavjud loyiha tuzilmasi saqlangan.

## Kiritilgan yangilanishlar
- Dark va Light rang sxemalari qayta sozlandi; ikkala rejimda ham matn kontrasti yaxshilandi.
- Shaffof, nozik chegarali, gradient fonli Glass uslubidagi kartalar qo‘shildi.
- Vazn endi har bir mashq uchun emas, butun mashg‘ulotdan oldin va keyin kiritiladi.
- Mashg‘ulot tugaganda ikki o‘lchov farqi kg ko‘rinishida chiqariladi. Bu qisqa muddatli o‘lchov farqi bo‘lib, yog‘ yo‘qotilishi/o‘sishini anglatmaydi.
- Har mashq kartasida alohida sekundomer, set hisoblagichi va setlar orasida 90 soniyalik dam olish taymeri bor.
- `app/src/main/assets/GYM_Tracker_Mashqlar_Rasmlari/` ichidagi rasmlar mashq nomlariga moslashtirildi.
- Mashg‘ulot boshlanish/tugash vaqti, umumiy davomiylik va yakuniy surat saqlanadi.

## Muhim cheklovlar
- Liquid Glass ko‘rinishi Compose’da yaratilgan shaffof qatlam, gradient va nozik borderlar orqali berilgan. Bu iOS/macOS darajasidagi haqiqiy backdrop blur emas.
- Google akkaunt orqali haqiqiy ro‘yxatdan o‘tish hali ulanmagan. Firebase loyihasi, Android app konfiguratsiyasi, SHA fingerprint va `google-services.json` talab qilinadi. Firebase loyihasi bo‘lmagani uchun bu arxivda Google login tugmasi soxta ishlaydigan qilib qo‘yilmagan; Profil bo‘limida sozlash kerakligi ko‘rsatiladi.
- Mashq rasmlari faqat mos keladigan 22 ta PNG uchun avtomatik bog‘langan. Ayrim yordamchi mashqlar uchun mos alohida rasm bo‘lmasa, rasm ko‘rsatilmaydi.
- Android build bu muhitda bajarilmadi: Gradle executable/Android SDK mavjud emas. Shuning uchun arxivni “100% xatosiz” yoki build sinovidan o‘tgan deb kafolatlab bo‘lmaydi.
- Loyihada Gradle Wrapper (`gradlew`) dastlabki ZIP ichida yo‘q edi; Codemagic workflow mavjud `gradle` buyruğidan foydalanadi.

## Build
Codemagic’da `main` branch uchun mavjud `android-debug` workflow’ni ishga tushiring. Build xato bersa, Codemagic logidagi birinchi Kotlin/Gradle error qatorlarini yuboring.
