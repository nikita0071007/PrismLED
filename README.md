# Prism LED 0.1
Android BLE RGB controller (Android 6+). Русский интерфейс, 25 режимов, включая 4 музыкальных и 2 режима флага России. Музыка анализируется через микрофон локально. Флаг — чередование белого, синего и красного на всей ленте, не отдельные зоны. Поддержка двух экспериментальных вариантов Lotus Lantern/ELK-BLEDOM, совместимость с конкретным устройством не подтверждена. Перед подключением закрыть Lotus Lantern. В Actions скачайте PrismLED-APK и распакуйте app-debug.apk.

## v0.2
Expanded BLE diagnostics, alternate power/color frames for Lotus Lantern, ELK-BLEDOB and BJ_LED, explicit write mode and channel selection, paced no-response writes. Actual Ozon controller is not yet identified; hardware test required. The diagnostics are local and copied only by the user. Sources: https://github.com/Rxflex/LotusLantern/blob/main/docs/PROTOCOL.md ; https://github.com/muntahics/ELK-BLEDOM ; https://github.com/dave-code-ruiz/elkbledom/blob/main/sniffing_ble_device.md
