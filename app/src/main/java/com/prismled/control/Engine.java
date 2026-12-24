// ===== Редактируемый пользовательский режим =====
// Меняйте цвета здесь (HEX: 0xRRGGBB)
static int[] CUSTOM_COLORS = {
    0xff0000, // красный
    0xff8000, // оранжевый
    0xffff00, // жёлтый
    0x00ff00, // зелёный
    0x00ffff, // голубой
    0x0000ff  // синий
};
static int CUSTOM_DELAY_MS = 1500; // скорость смены цветов (мс)

// Запуск режима: отправляет цвета по очереди в потоке
static Thread customThread;

static void startCustomMode(java.util.function.Consumer<byte[]> sender) {
    stopCustomMode();
    customThread = new Thread(() -> {
        while (!Thread.currentThread().isInterrupted()) {
            for (int c : CUSTOM_COLORS) {
                sender.accept(mrColor(c, 0)); // order=0 — порядок RGB
                try {
                    Thread.sleep(CUSTOM_DELAY_MS);
                } catch (InterruptedException e) {
                    return;
                }
            }
        }
    });
    customThread.start();
}

static void stopCustomMode() {
    if (customThread != null) {
        customThread.interrupt();
        customThread = null;
    }
}
