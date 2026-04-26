package com.yby.estacionamento.util;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.yby.estacionamento.model.RegistroHistorico;
import org.springframework.stereotype.Component;

import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

@Component
public class PdfGeneratorUtil {

    public Path gerarRelatorio(LocalDate data, List<RegistroHistorico> historico, Path destino) {
        try {
            Files.createDirectories(destino.getParent());
            Document document = new Document();
            PdfWriter.getInstance(document, new FileOutputStream(destino.toFile()));
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
            Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 11);

            Paragraph titulo = new Paragraph("Meu Estacionamento - Histórico Diário", titleFont);
            titulo.setAlignment(Element.ALIGN_CENTER);
            document.add(titulo);
            document.add(new Paragraph("Organização: YBY STUDIOS GROUP", bodyFont));
            document.add(new Paragraph("Data do relatório: " + data, bodyFont));
            document.add(new Paragraph("Quantidade de registros: " + historico.size(), bodyFont));
            document.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(5);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{1.4f, 2f, 1.5f, 2.2f, 2.2f});

            addHeader(table, "Placa");
            addHeader(table, "Modelo");
            addHeader(table, "Cor");
            addHeader(table, "Entrada");
            addHeader(table, "Saída");

            for (RegistroHistorico registro : historico) {
                table.addCell(cell(registro.getPlaca()));
                table.addCell(cell(registro.getModelo()));
                table.addCell(cell(registro.getCor()));
                table.addCell(cell(DateTimeUtils.format(registro.getEntrada())));
                table.addCell(cell(DateTimeUtils.format(registro.getSaida())));
            }

            if (historico.isEmpty()) {
                PdfPCell empty = new PdfPCell(new Phrase("Nenhum registro no período", bodyFont));
                empty.setColspan(5);
                empty.setHorizontalAlignment(Element.ALIGN_CENTER);
                empty.setPadding(8f);
                table.addCell(empty);
            }

            document.add(table);
            document.close();
            return destino;
        } catch (Exception exception) {
            throw new IllegalStateException("Não foi possível gerar o PDF diário.", exception);
        }
    }

    private void addHeader(PdfPTable table, String text) {
        Font font = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11);
        PdfPCell header = new PdfPCell(new Phrase(text, font));
        header.setHorizontalAlignment(Element.ALIGN_CENTER);
        header.setPadding(6f);
        table.addCell(header);
    }

    private PdfPCell cell(String text) {
        Font font = FontFactory.getFont(FontFactory.HELVETICA, 10);
        PdfPCell cell = new PdfPCell(new Phrase(text == null || text.isBlank() ? "-" : text, font));
        cell.setPadding(6f);
        return cell;
    }
}
