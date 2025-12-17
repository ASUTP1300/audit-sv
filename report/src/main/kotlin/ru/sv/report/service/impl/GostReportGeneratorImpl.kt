package ru.sv.report.service.impl

import org.apache.poi.xwpf.usermodel.*
import org.apache.poi.wp.usermodel.HeaderFooterType
import org.openxmlformats.schemas.wordprocessingml.x2006.main.CTSectPr
import org.openxmlformats.schemas.wordprocessingml.x2006.main.STStyleType
import ru.sv.report.dto.AuditDto
import ru.sv.report.service.GostReportGenerator
import java.io.ByteArrayOutputStream
import java.math.BigInteger
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

class GostReportGeneratorImpl : GostReportGenerator {

    override fun generate(dto: AuditDto): ByteArray {
        val doc = XWPFDocument()

        applyGostPageSetup(doc)

        val styles = doc.createStyles()
        val styleTitle = createStyle(styles, "GOST_Title", fontSize = 14, bold = true, align = ParagraphAlignment.CENTER)
        val styleH1 = createStyle(styles, "GOST_H1", fontSize = 14, bold = true, align = ParagraphAlignment.LEFT)
        val styleText = createStyle(styles, "GOST_Text", fontSize = 14, bold = false, firstLineCm = 1.25, align = ParagraphAlignment.LEFT)
        val styleSmall = createStyle(styles, "GOST_Small", fontSize = 12, bold = false, firstLineCm = 1.25, align = ParagraphAlignment.LEFT)

        // Титульник (упрощённый ГОСТ-вид)
        addParagraph(doc, styleTitle, "ОТЧЁТ\nо результатах оценки конфигурационных рисков\nвеб-ресурса")
        addParagraph(doc, styleText,
            "Сайт: ${dto.targetUrl}\n" +
                    "Хост: ${dto.host}\n" +
                    "Дата проверки: ${formatDt(dto.updatedAt)}\n" +
                    "Итоговая оценка: ${dto.score}/100\n" +
                    "Уровень риска: ${dto.riskLevel}\n"
        )

        // 1
        addParagraph(doc, styleH1, "1 Область и цель проверки")
        addParagraph(doc, styleText,
            "Настоящий отчёт подготовлен в целях оценки текущего состояния конфигурации безопасности веб-ресурса " +
                    "и выявления факторов, которые могут привести к несанкционированному доступу и утечке информации. " +
                    "Проверка выполнена без вмешательства в работу сайта."
        )

        // 2
        addParagraph(doc, styleH1, "2 Нормативные ссылки")
        addBulletsGost(doc, listOf(
            "Федеральный закон №152-ФЗ «О персональных данных» (ст. 19).",
            "Федеральный закон №149-ФЗ «Об информации, информационных технологиях и о защите информации» (ст. 16).",
            "КоАП РФ, ст. 13.11 (нарушение законодательства РФ в области персональных данных)."
        ), fontSize = 14)

        // 3
        addParagraph(doc, styleH1, "3 Результаты проверки")
        addFindingsTableGost(doc, dto)

        // 4
        addParagraph(doc, styleH1, "4 Анализ рисков и соответствие требованиям законодательства")
        val ports = dto.findings
            .filter { it.code == "PORT-OPEN" }
            .mapNotNull { Regex("(\\d+)\\s*$").find(it.title)?.groupValues?.get(1)?.toIntOrNull() }
            .distinct().sorted()

        addParagraph(doc, styleText,
            "Выявлены открытые сетевые сервисы (порты: ${ports.joinToString(", ")}). " +
                    "При отсутствии ограничений доступа и надлежащей настройки данные факторы повышают риск компрометации " +
                    "и могут рассматриваться как недостаточные меры защиты информации в контексте требований 152-ФЗ (ст. 19) и 149-ФЗ (ст. 16)."
        )

        // 5
        addParagraph(doc, styleH1, "5 Рекомендации")
        addBulletsGost(doc, listOf(
            "Ограничить доступ к сетевым сервисам и закрыть неиспользуемые порты (приоритет: 23/Telnet, 21/FTP, 3306/5432/БД, 8080 при отсутствии необходимости).",
            "Настроить SPF и DMARC для домена (с поэтапным ужесточением политики) для снижения риска подмены писем и фишинга.",
            "Добавить базовые заголовки безопасности HTTP (HSTS, CSP, X-Frame-Options и/или frame-ancestors, X-Content-Type-Options).",
            "Организовать ведение журналов и резервное копирование."
        ), fontSize = 14)

        // 6
        addParagraph(doc, styleH1, "6 Заключение")
        addParagraph(doc, styleText,
            "По результатам проверки прямые признаки утечки данных не установлены, " +
                    "однако выявлены факторы, повышающие риск компрометации веб-ресурса. " +
                    "Реализация рекомендованных мер позволит снизить уровень риска и повысить соответствие требованиям законодательства РФ."
        )

        addParagraph(doc, styleH1, "Дисклеймер")
        addParagraph(doc, styleSmall,
            "Настоящий отчёт носит аналитический характер и не является тестированием на проникновение. " +
                    "Отчёт не подтверждает факт утечки данных. Юридическая оценка применимости норм законодательства " +
                    "требует отдельной консультации."
        )

        addPageNumbers(doc)

        return ByteArrayOutputStream().use { os ->
            doc.write(os)
            os.toByteArray()
        }
    }

    private fun addPageNumbers(doc: XWPFDocument) {
        val footer = doc.createFooter(HeaderFooterType.DEFAULT)
        val p = footer.createParagraph()
        p.alignment = ParagraphAlignment.RIGHT

        val run = p.createRun()
        p.ctp.addNewFldSimple().instr = "PAGE"
        p.alignment = ParagraphAlignment.CENTER

    }

    private fun applyGostPageSetup(doc: XWPFDocument) {
        val sectPr: CTSectPr = doc.document.body.addNewSectPr()
        // Word использует twips (1/20 pt). 1 cm ≈ 567 twips.
        // Поля по ГОСТ-типовой: Л 30мм, П 10мм, В/Н 20мм
        val marginLeft = cmToTwips(3.0)
        val marginRight = cmToTwips(1.0)
        val marginTop = cmToTwips(2.0)
        val marginBottom = cmToTwips(2.0)

        val pgMar = sectPr.addNewPgMar()
        pgMar.left = BigInteger.valueOf(marginLeft.toLong())
        pgMar.right = BigInteger.valueOf(marginRight.toLong())
        pgMar.top = BigInteger.valueOf(marginTop.toLong())
        pgMar.bottom = BigInteger.valueOf(marginBottom.toLong())
    }

    private fun createStyle(
        styles: XWPFStyles,
        styleId: String,
        fontSize: Int,
        bold: Boolean,
        align: ParagraphAlignment,
        firstLineCm: Double? = null
    ): String {
        val ctStyle = org.openxmlformats.schemas.wordprocessingml.x2006.main.CTStyle.Factory.newInstance()
        ctStyle.styleId = styleId

        val style = XWPFStyle(ctStyle)
        style.type = STStyleType.PARAGRAPH

        // Name
        ctStyle.addNewName().`val` = styleId

        // Run props
        val rPr = ctStyle.addNewRPr()
        rPr.addNewRFonts().apply {
            ascii = "Times New Roman"
            hAnsi = "Times New Roman"
            cs = "Times New Roman"
        }
        rPr.addNewSz().`val` = BigInteger.valueOf((fontSize * 2).toLong()) // half-points
//        if (bold) rPr.addNewB().`val` = org.openxmlformats.schemas.wordprocessingml.x2006.main.TRUE

        // Paragraph props
        val pPr = ctStyle.addNewPPr()
        pPr.addNewJc().`val` = when (align) {
            ParagraphAlignment.CENTER -> org.openxmlformats.schemas.wordprocessingml.x2006.main.STJc.CENTER
            ParagraphAlignment.RIGHT -> org.openxmlformats.schemas.wordprocessingml.x2006.main.STJc.RIGHT
            else -> org.openxmlformats.schemas.wordprocessingml.x2006.main.STJc.LEFT
        }

        // First line indent: 1.25 cm
        if (firstLineCm != null) {
            val ind = pPr.addNewInd()
            ind.firstLine = BigInteger.valueOf(cmToTwips(firstLineCm).toLong())
        }

        styles.addStyle(style)
        return styleId
    }

    private fun addParagraph(doc: XWPFDocument, styleId: String, text: String) {
        val p = doc.createParagraph()
        p.style = styleId
        p.alignment = ParagraphAlignment.LEFT
        val run = p.createRun()
        run.fontFamily = "Times New Roman"
        // размер и т.п. берётся из стиля; здесь только текст:
        text.split("\n").forEachIndexed { i, line ->
            if (i > 0) run.addBreak()
            run.setText(line)
        }
    }

    private fun addBulletsGost(doc: XWPFDocument, items: List<String>, fontSize: Int) {
        val numbering = doc.createNumbering()
        val abstractNum = XWPFAbstractNum(org.openxmlformats.schemas.wordprocessingml.x2006.main.CTAbstractNum.Factory.newInstance().apply {
            abstractNumId = BigInteger.valueOf(0)
            addNewLvl().apply {
                ilvl = BigInteger.ZERO
                addNewNumFmt().`val` = org.openxmlformats.schemas.wordprocessingml.x2006.main.STNumberFormat.BULLET
                addNewLvlText().`val` = "•"
                addNewPPr().addNewInd().apply {
                    left = BigInteger.valueOf(cmToTwips(1.25).toLong())
                    hanging = BigInteger.valueOf(cmToTwips(0.63).toLong())
                }
                addNewRPr().addNewRFonts().apply {
                    ascii = "Times New Roman"; hAnsi = "Times New Roman"; cs = "Times New Roman"
                }
            }
        })
        val absId = numbering.addAbstractNum(abstractNum)
        val numId = numbering.addNum(absId)

        items.forEach { item ->
            val p = doc.createParagraph()
            p.numID = numId
            p.alignment = ParagraphAlignment.LEFT
            // ГОСТ-абзацный стиль тут не применяем, у списков своя геометрия
            val r = p.createRun()
            r.fontFamily = "Times New Roman"
            r.fontSize = fontSize
            r.setText(item)
        }
    }

    private fun addFindingsTableGost(doc: XWPFDocument, dto: AuditDto) {
        val table = doc.createTable(1, 4)
        table.tableAlignment = TableRowAlign.CENTER

        fun setCellText(cell: XWPFTableCell, text: String, bold: Boolean = false) {
            cell.removeParagraph(0)
            val p = cell.addParagraph()
            p.alignment = ParagraphAlignment.LEFT
            val r = p.createRun()
            r.fontFamily = "Times New Roman"
            r.fontSize = 12
            r.isBold = bold
            r.setText(text)
        }

        val header = table.getRow(0).tableCells
        setCellText(header[0], "Категория", true)
        setCellText(header[1], "Серьёзность", true)
        setCellText(header[2], "Код", true)
        setCellText(header[3], "Описание", true)

        dto.findings.forEach { f ->
            val row = table.createRow()
            setCellText(row.getCell(0), f.category)
            setCellText(row.getCell(1), f.severity.name)
            setCellText(row.getCell(2), f.code)
            setCellText(row.getCell(3), f.title)
        }
    }

    private fun formatDt(iso: String): String =
        runCatching { OffsetDateTime.parse(iso).format(DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm")) }
            .getOrElse { iso }

    private fun cmToTwips(cm: Double): Int = (cm * 567.0).roundToInt()
}