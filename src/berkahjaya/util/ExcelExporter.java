package berkahjaya.util;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * ExcelExporter — pure Java, zero dependencies.
 * Menghasilkan file .xlsx valid (Office Open XML / SpreadsheetML).
 */
public class ExcelExporter {

    /** Baris header + data rows (Object[][]) → file .xlsx */
    public static void export(File file, String sheetName,
                              String[] headers, Object[][] rows,
                              String reportTitle) throws IOException {

        try (ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(file))) {

            // ── [Content_Types].xml ─────────────────────────────────────────
            writeEntry(zos, "[Content_Types].xml",
                "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                "<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">" +
                "<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>" +
                "<Default Extension=\"xml\"  ContentType=\"application/xml\"/>" +
                "<Override PartName=\"/xl/workbook.xml\"   ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/>" +
                "<Override PartName=\"/xl/worksheets/sheet1.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>" +
                "<Override PartName=\"/xl/styles.xml\"    ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml\"/>" +
                "</Types>");

            // ── _rels/.rels ─────────────────────────────────────────────────
            writeEntry(zos, "_rels/.rels",
                "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">" +
                "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"xl/workbook.xml\"/>" +
                "</Relationships>");

            // ── xl/_rels/workbook.xml.rels ──────────────────────────────────
            writeEntry(zos, "xl/_rels/workbook.xml.rels",
                "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">" +
                "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet1.xml\"/>" +
                "<Relationship Id=\"rId2\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles\"    Target=\"styles.xml\"/>" +
                "</Relationships>");

            // ── xl/workbook.xml ─────────────────────────────────────────────
            writeEntry(zos, "xl/workbook.xml",
                "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
                "<workbook xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\" " +
                "          xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\">" +
                "<sheets><sheet name=\"" + xmlEsc(sheetName) + "\" sheetId=\"1\" r:id=\"rId1\"/></sheets>" +
                "</workbook>");

            // ── xl/styles.xml ───────────────────────────────────────────────
            writeEntry(zos, "xl/styles.xml", buildStyles());

            // ── xl/worksheets/sheet1.xml ─────────────────────────────────────
            writeEntry(zos, "xl/worksheets/sheet1.xml",
                buildSheet(reportTitle, headers, rows));
        }
    }

    // ── STYLES ───────────────────────────────────────────────────────────────
    private static String buildStyles() {
        return "<?xml version=\"1.0\" encoding=\"UTF-8\"?>" +
        "<styleSheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">" +
        // Fonts: 0=normal, 1=bold, 2=title-bold-bigger
        "<fonts count=\"3\">" +
          "<font><sz val=\"11\"/><name val=\"Calibri\"/></font>" +
          "<font><b/><sz val=\"11\"/><name val=\"Calibri\"/></font>" +
          "<font><b/><sz val=\"13\"/><name val=\"Calibri\"/></font>" +
        "</fonts>" +
        // Fills: 0=none, 1=gray125, 2=header-dark, 3=title-lime
        "<fills count=\"4\">" +
          "<fill><patternFill patternType=\"none\"/></fill>" +
          "<fill><patternFill patternType=\"gray125\"/></fill>" +
          "<fill><patternFill patternType=\"solid\"><fgColor rgb=\"FF1A1A26\"/></patternFill></fill>" +
          "<fill><patternFill patternType=\"solid\"><fgColor rgb=\"FF1F2A14\"/></patternFill></fill>" +
        "</fills>" +
        // Borders: 0=none, 1=thin-all
        "<borders count=\"2\">" +
          "<border><left/><right/><top/><bottom/><diagonal/></border>" +
          "<border>" +
            "<left   style=\"thin\"><color rgb=\"FF2A2A3A\"/></left>" +
            "<right  style=\"thin\"><color rgb=\"FF2A2A3A\"/></right>" +
            "<top    style=\"thin\"><color rgb=\"FF2A2A3A\"/></top>" +
            "<bottom style=\"thin\"><color rgb=\"FF2A2A3A\"/></bottom>" +
          "</border>" +
        "</borders>" +
        "<cellStyleXfs count=\"1\"><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\"/></cellStyleXfs>" +
        // CellXfs: 0=normal, 1=bold, 2=header, 3=title, 4=money, 5=center-bold
        "<cellXfs count=\"6\">" +
          // 0 normal
          "<xf numFmtId=\"0\"  fontId=\"0\" fillId=\"0\" borderId=\"1\" xfId=\"0\" applyBorder=\"1\"/>" +
          // 1 bold
          "<xf numFmtId=\"0\"  fontId=\"1\" fillId=\"0\" borderId=\"1\" xfId=\"0\" applyFont=\"1\" applyBorder=\"1\"/>" +
          // 2 header: bold white on dark
          "<xf numFmtId=\"0\"  fontId=\"1\" fillId=\"2\" borderId=\"1\" xfId=\"0\" applyFont=\"1\" applyFill=\"1\" applyBorder=\"1\">" +
            "<alignment horizontal=\"center\"/></xf>" +
          // 3 title: big bold lime bg
          "<xf numFmtId=\"0\"  fontId=\"2\" fillId=\"3\" borderId=\"0\" xfId=\"0\" applyFont=\"1\" applyFill=\"1\"/>" +
          // 4 money: right-align, currency format
          "<xf numFmtId=\"4\"  fontId=\"0\" fillId=\"0\" borderId=\"1\" xfId=\"0\" applyBorder=\"1\" applyNumberFormat=\"1\">" +
            "<alignment horizontal=\"right\"/></xf>" +
          // 5 center
          "<xf numFmtId=\"0\"  fontId=\"0\" fillId=\"0\" borderId=\"1\" xfId=\"0\" applyBorder=\"1\">" +
            "<alignment horizontal=\"center\"/></xf>" +
        "</cellXfs>" +
        "</styleSheet>";
    }

    // ── SHEET ─────────────────────────────────────────────────────────────────
    private static String buildSheet(String title, String[] headers, Object[][] rows) {
        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>");
        sb.append("<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">");

        // Column widths
        sb.append("<cols>");
        int[] widths = columnWidths(headers, rows);
        for (int i = 0; i < headers.length; i++)
            sb.append("<col min=\"").append(i+1).append("\" max=\"").append(i+1)
              .append("\" width=\"").append(widths[i]).append("\" customWidth=\"1\"/>");
        sb.append("</cols>");

        sb.append("<sheetData>");

        // Row 1: Title
        sb.append("<row r=\"1\">");
        sb.append(cell("A1", title, 3));   // style 3 = title
        // Merge hint (just fill first col, mergeCell below)
        sb.append("</row>");

        // Row 2: blank spacer
        sb.append("<row r=\"2\"></row>");

        // Row 3: headers
        sb.append("<row r=\"3\">");
        for (int c = 0; c < headers.length; c++)
            sb.append(cell(colName(c)+"3", headers[c], 2));  // style 2 = header
        sb.append("</row>");

        // Data rows starting at row 4
        for (int r = 0; r < rows.length; r++) {
            int rowNum = r + 4;
            sb.append("<row r=\"").append(rowNum).append("\">");
            for (int c = 0; c < rows[r].length; c++) {
                Object val = rows[r][c];
                String ref = colName(c) + rowNum;
                if (val instanceof Double || val instanceof Float) {
                    sb.append(numCell(ref, ((Number)val).doubleValue(), 4)); // style 4 = money
                } else if (val instanceof Integer || val instanceof Long) {
                    sb.append(numCell(ref, ((Number)val).doubleValue(), 5)); // style 5 = center
                } else {
                    sb.append(cell(ref, val == null ? "" : val.toString(), 0));
                }
            }
            sb.append("</row>");
        }

        // Summary row
        if (rows.length > 0) {
            // Find money columns (Double values in first data row)
            int sumRow = rows.length + 4;
            sb.append("<row r=\"").append(sumRow).append("\">");
            sb.append(cell("A"+sumRow, "TOTAL: "+rows.length+" transaksi", 1));
            // Sum last 3 money columns if they exist
            for (int c = 1; c < headers.length; c++) {
                boolean isMoney = rows[0][c] instanceof Double;
                if (isMoney) {
                    String startRef = colName(c)+"4";
                    String endRef   = colName(c)+(sumRow-1);
                    sb.append("<c r=\"").append(colName(c)).append(sumRow)
                      .append("\" s=\"4\"><f>SUM(").append(startRef).append(":").append(endRef).append(")</f></c>");
                } else {
                    sb.append(cell(colName(c)+sumRow, "", 0));
                }
            }
            sb.append("</row>");
        }

        sb.append("</sheetData>");

        // Merge title row across all columns
        sb.append("<mergeCells count=\"1\">");
        sb.append("<mergeCell ref=\"A1:").append(colName(headers.length-1)).append("1\"/>");
        sb.append("</mergeCells>");

        sb.append("</worksheet>");
        return sb.toString();
    }

    // ── Cell builders ─────────────────────────────────────────────────────────
    private static String cell(String ref, String value, int style) {
        return "<c r=\""+ref+"\" t=\"inlineStr\" s=\""+style+"\"><is><t>"
            + xmlEsc(value) + "</t></is></c>";
    }

    private static String numCell(String ref, double value, int style) {
        return "<c r=\""+ref+"\" s=\""+style+"\"><v>"+value+"</v></c>";
    }

    // ── Column naming A..Z, AA..AZ etc ────────────────────────────────────────
    private static String colName(int idx) {
        StringBuilder s = new StringBuilder();
        idx++;
        while (idx > 0) {
            int rem = (idx - 1) % 26;
            s.insert(0, (char)('A' + rem));
            idx = (idx - 1) / 26;
        }
        return s.toString();
    }

    // ── Auto column widths ─────────────────────────────────────────────────────
    private static int[] columnWidths(String[] headers, Object[][] rows) {
        int[] w = new int[headers.length];
        for (int c = 0; c < headers.length; c++) {
            w[c] = headers[c].length() + 4;
            for (Object[] row : rows) {
                if (c < row.length && row[c] != null) {
                    int len = row[c].toString().length() + 2;
                    if (len > w[c]) w[c] = len;
                }
            }
            if (w[c] > 40) w[c] = 40;
            if (w[c] < 10) w[c] = 10;
        }
        return w;
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    private static void writeEntry(ZipOutputStream zos, String name, String content) throws IOException {
        zos.putNextEntry(new ZipEntry(name));
        byte[] bytes = content.getBytes(StandardCharsets.UTF_8);
        zos.write(bytes, 0, bytes.length);
        zos.closeEntry();
    }

    private static String xmlEsc(String s) {
        if (s == null) return "";
        return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;")
                .replace("\"","&quot;").replace("'","&apos;");
    }
}
