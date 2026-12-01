# Prism LED 0.1
Android BLE RGB controller (Android 6+). Русский интерфейс, 25 режимов, включая 4 музыкальных и 2 режима флага России. Музыка анализируется через микрофон локально. Флаг — чередование белого, синего и красного на всей ленте, не отдельные зоны. Поддержка двух экспериментальных вариантов Lotus Lantern/ELK-BLEDOM, совместимость с конкретным устройством не подтверждена. Перед подключением закрыть Lotus Lantern. В Actions скачайте PrismLED-APK и распакуйте app-debug.apk.

## v0.2
Expanded BLE diagnostics, alternate power/color frames for Lotus Lantern, ELK-BLEDOB and BJ_LED, explicit write mode and channel selection, paced no-response writes. Actual Ozon controller is not yet identified; hardware test required. The diagnostics are local and copied only by the user. Sources: https://github.com/Rxflex/LotusLantern/blob/main/docs/PROTOCOL.md ; https://github.com/muntahics/ELK-BLEDOM ; https://github.com/dave-code-ruiz/elkbledom/blob/main/sniffing_ble_device.md

## 0.3 — MR Star
Uses the MR Star BC/55 framing and exact FFF0/FFF3 service/characteristic, with separate HSV color and brightness commands. Shows only GATT--DEMO; asks the user to confirm the MAC. The three-step color calibration determines the physical RGB permutation locally without rewriting controller configuration. 25 app-generated whole-strip effects, four microphone-based modes, two sequential flag modes. No per-pixel support claimed. Firmware color mapping and live music remain to be tested on hardware. References: https://github.com/Luiscrespo-bot/Tira-led/blob/main/Solucion ; https://github.com/witchbladeq/MR-Star-OpenRGB .

## 0.4
MR Star 1.0.0 supplied APK: inspected classes.dex (ModeFragment.sendModeByIndex, ModeFragment$1 speed, direction callback, MicroPhoneFragment) and resources.arsc (cmode1..117). Native effects use BC 06 02 hi lo 55, speed 08, direction 07, microphone 0F/11. Russian labels independently translated; firmware may implement fewer effects. Native mode suspends phone RGB stream. Custom flag normalizes brightness across transitions; queue alternates hue and brightness when both pending. Hardware test required. No original APK or artwork redistributed.

Exact 140 RGB entries from ColorUtils.COLOR_LIST_140 in supplied APK are exposed as a palette picker; original orange #FF7D00. Mic sensitivity 0x12 from MicroPhoneFragment$1. Device-side effects use controller's current channel order, software RGB permutation only applies to custom colors. No changes to LED count or persistent controller wiring settings.
