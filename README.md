# Bluetooth Timer (Android / Shizuku)

Невеликий Android Studio проєкт: одноразовий таймер 1–1440 хвилин, запам'ятовування останньої тривалості та вимкнення Bluetooth командою `svc bluetooth disable` через Shizuku. Root не потрібен.

## Важливо
- Це вихідний Android Studio проєкт, не зібраний APK. Для збірки потрібні Android Studio/Android SDK і Gradle; у середовищі створення немає Android SDK/Gradle, тому готовий APK тут зібрати не вдалося.
- Встановити Shizuku з офіційного джерела та запустити його через Wireless debugging. Після перезавантаження Android зазвичай потрібно знову запускати Shizuku.
- Дозволь Bluetooth Timer доступ Shizuku в діалозі Shizuku.
- HyperOS може обмежувати фонові процеси. Для надійнішої роботи вимкни для Bluetooth Timer обмеження батареї та дозволь автозапуск, якщо цей пункт доступний.
- Таймер використовує точний alarm, якщо Android надає доступ; інакше використовує alarm із можливою затримкою в режимі Doze.

## Збірка APK
1. Відкрий папку `BluetoothTimer` в Android Studio.
2. Дочекайся Gradle Sync.
3. Вибери **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
4. APK з'явиться в `app/build/outputs/apk/debug/app-debug.apk`.

## Перевірка
Переконайся, що Shizuku активний, відкрий застосунок, натисни «Перевірити Shizuku», надай дозвіл, введи хвилини та запусти таймер.
