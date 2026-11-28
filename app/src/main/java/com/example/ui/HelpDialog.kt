package com.example.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CyanNeon
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private data class HelpEntry(val title: String, val body: String)

private val helpEntries = listOf(
    HelpEntry("Контейнер и формат", "Формат выходного файла. От него зависят доступные кодеки и расширение результата."),
    HelpEntry("Web Streaming (+faststart)", "Перемещает индекс moov в начало MP4/MOV: видео начинает воспроизводиться онлайн до полной загрузки."),
    HelpEntry("Оптимизация палитры GIF", "Использует palettegen и paletteuse: цвета ближе к оригиналу, но кодирование занимает больше времени."),
    HelpEntry("Видео кодек", "H.264/AVC универсален, H.265/HEVC сжимает лучше, VP9 используется в WebM, MediaCodec — аппаратный кодек, Stream Copy копирует поток без перекодирования."),
    HelpEntry("CRF (Постоянное качество)", "Постоянное качество: 0 — без потерь, 18–23 — обычно отлично, 51 — максимальное сжатие. Приложение само выбирает совместимый кодек и отключает аппаратное ускорение."),
    HelpEntry("Битрейт (ABR / CBR)", "Фиксированный битрейт в кбит/с: задаёт -b:v, -maxrate и -bufsize. Подходит для стриминга и стабильного размера файла."),
    HelpEntry("Копировать поток (Stream Copy)", "Копирует видео и аудио без перекодирования — почти мгновенно и без потерь, но точная обрезка недоступна."),
    HelpEntry("Аппаратное ускорение (MediaCodec)", "Использует GPU через Android MediaCodec быстрее, но несовместимо с CRF и частью фильтров; конфликты приложение разрешает автоматически."),
    HelpEntry("Коэффициент сжатия CRF (0 - 51)", "Чем меньше значение, тем выше качество и крупнее файл. Допустимый диапазон 0–51."),
    HelpEntry("Битрейт видео (kbps)", "Целевой битрейт видео в кбит/с при выборе режима ABR/CBR."),
    HelpEntry("Скорость кодирования (Preset)", "Баланс скорости и качества: ultrafast быстро, но крупнее; veryslow медленно, но сильнее сжимает."),
    HelpEntry("Оригинальное разрешение", "Размер кадра не изменяется."),
    HelpEntry("Вписать с сохранением пропорций (Fit)", "Вписывает видео в выбранный размер с полями, чтобы ничего не обрезать."),
    HelpEntry("Обрезать под пропорции (Crop)", "Обрезает лишнее для точного заполнения выбранного размера."),
    HelpEntry("Частота кадров (FPS)", "Частота кадров в секунду. Изменение скорости также меняет длительность результата."),
    HelpEntry("Пиксельный формат", "yuv420p обеспечивает максимальную совместимость, yuv420p10le даёт 10 бит и плавные градиенты, yuv444p сохраняет полный цвет."),
    HelpEntry("Аудио кодек", "AAC универсален, OPUS эффективен, FLAC и WAV без потерь, AC3 для DVD/AV, копирование потока — без перекодирования."),
    HelpEntry("Битрейт аудио", "Качество звука в кбит/с для кодеков с потерями (AAC, OPUS, MP3)."),
    HelpEntry("Частота дискретизации", "Частота дискретизации: 44,1 кГц — CD, 48 кГц — видео, 96 кГц — Hi-Res."),
    HelpEntry("Звуковые каналы", "Моно, стерео или объёмный звук 5.1; «Оригинальные каналы» ничего не меняет."),
    HelpEntry("Нормализация EBU R128 (loudnorm)", "Выравнивает громкость по вещательному стандарту EBU R128 без искажений."),
    HelpEntry("Скорость воспроизведения", "Ускорение или замедление через setpts и atempo; для 0,25× и 4× используется цепочка atempo."),
    HelpEntry("Поворот видео", "Поворот кадра на 90, 180 или 270 градусов."),
    HelpEntry("Контраст (eq contrast)", "Цветокоррекция через фильтр eq; требует выключенного аппаратного ускорения."),
    HelpEntry("Шумоподавление (hqdn3d)", "Фильтр hqdn3d удаляет шум, слегка смягчая детали."),
    HelpEntry("Увеличение резкости (unsharp)", "Фильтр unsharp подчёркивает границы и повышает резкость."),
    HelpEntry("Черно-белое видео (grayscale)", "Обесцвечивает видео через формат gray."),
    HelpEntry("Виньетка (vignette)", "Фильтр vignette затемняет края кадра."),
    HelpEntry("Реверс видео и аудио (reverse)", "Воспроизводит фрагмент задом наперёд; требует буферизации и может работать медленно."),
    HelpEntry("Текстовый водяной знак (drawtext)", "Добавляет текст поверх видео. Текст вводится только в этом поле: командную строку FFmpeg вручную редактировать нельзя."),
    HelpEntry("Шрифт водяного знака", "Шрифт для drawtext выбирается автоматически по символам: Noto Sans CJK для кириллицы, китайского и арабского, Roboto/Noto Serif для латыни. Если выбранный шрифт не содержит нужные символы, приложение заменит его."),
    HelpEntry("Позиция водяного знака", "Расположение текста: углы, центр, верх или низ по центру."),
    HelpEntry("Начало и конец отрезка", "Время начала и конца отрезка; видео и аудио обрезаются до заданного фрагмента."),
    HelpEntry("Точная обрезка (-ss после -i)", "Точная обрезка использует -ss после -i: медленнее, но точнее, особенно с несовместимыми кодеками."),
    HelpEntry("Очистить все метаданные (-map_metadata -1)", "Удаляет все теги из результата через -map_metadata -1."),
    HelpEntry("Метаданные файла", "Название, автор и год сохраняются в метаданных выходного файла."),
    HelpEntry("Дополнительные флаги FFmpeg", "Произвольные аргументы командной строки FFmpeg, добавляемые в конец команды. Анализатор подскажет, если они конфликтуют с другими настройками."),
    HelpEntry("Папка для вывода", "Папка, куда сохраняется результат. Если она не выбрана, файл пишется в папку исходника или в Movies/FFmpegStudio."),
    HelpEntry("Анализ команды", "Проверяет текущую команду FFmpeg и подсказывает, как исправить конфликтующие настройки. Подсказки выполняются кнопками в интерфейсе: команду нельзя редактировать вручную."),
    HelpEntry("Терминал", "Журнал выполнения команд FFmpeg, статистика кодирования и поле для ручного ввода команды."),
    HelpEntry("Все пресеты", "Готовые пресеты и сохранённые пользовательские настройки; кнопка + сохраняет текущие настройки как пресет."),
    HelpEntry("История", "Список завершённых заданий с размером файла и командой; отсюда можно поделиться, экспортировать или удалить результат."),
    HelpEntry("ЗАПУСТИТЬ КОДИРОВАНИЕ", "Запускает кодирование выбранного файла с текущими настройками. За один раз обрабатывается только один файл."),
)

@Composable
fun HelpDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSurface,
        title = {
            Text(text = tr("Справка"), color = TextPrimary, fontWeight = FontWeight.Bold)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = tr("Ниже описаны все настройки экрана кодирования и разделов меню."),
                    color = TextSecondary,
                    fontSize = 13.sp
                )
                Spacer(modifier = Modifier.height(10.dp))
                helpEntries.forEach { entry ->
                    Text(
                        text = tr(entry.title),
                        color = CyanNeon,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Text(
                        text = tr(entry.body),
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(text = tr("Закрыть"), color = CyanNeon, fontWeight = FontWeight.Bold)
            }
        }
    )
}
