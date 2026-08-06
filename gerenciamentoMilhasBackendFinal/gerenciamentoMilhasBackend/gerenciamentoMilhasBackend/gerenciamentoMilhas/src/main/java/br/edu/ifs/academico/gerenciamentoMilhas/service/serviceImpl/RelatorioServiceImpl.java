package br.edu.ifs.academico.gerenciamentoMilhas.service.serviceImpl;

import java.io.ByteArrayOutputStream;
import java.io.PrintWriter;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import br.edu.ifs.academico.gerenciamentoMilhas.Entity.Aquisicao;
import br.edu.ifs.academico.gerenciamentoMilhas.Entity.StatusAquisicao;
import br.edu.ifs.academico.gerenciamentoMilhas.repository.AquisicaoRepository;
import br.edu.ifs.academico.gerenciamentoMilhas.service.AquisicaoService;
import br.edu.ifs.academico.gerenciamentoMilhas.service.CartaoService;
import br.edu.ifs.academico.gerenciamentoMilhas.service.RelatorioService;

@Service
public class RelatorioServiceImpl implements RelatorioService {

    @Autowired
    private CartaoService cartaoService;

    @Autowired
    private AquisicaoService aquisicaoService;

    @Autowired
    private AquisicaoRepository aquisicaoRepository;

    private List<Aquisicao> buscarTodasCompras(String emailUsuario) {
        // Busca apenas o que foi APROVADO para o usuário logado
        return aquisicaoRepository.findByCartaoUsuarioEmailAndStatus(emailUsuario, StatusAquisicao.APROVADO);
    }

    @Override
    public List<Aquisicao> listarComprasAprovadas(String emailUsuario) {
        return buscarTodasCompras(emailUsuario); // Já filtra por APROVADO
    }

    @Override
    public byte[] gerarRelatorioCsv(String emailUsuario) {
        List<Aquisicao> compras = buscarTodasCompras(emailUsuario);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintWriter writer = new PrintWriter(out);

        // Cabeçalho
        writer.println("Data,Descricao,Valor(R$),Pontos,Cartao,Status");

        // Formatador
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        for (Aquisicao a : compras) {
            writer.printf("%s,%s,%.2f,%.0f,%s,%s\n",
                    a.getDataCompra() != null ? a.getDataCompra().format(formatter) : "",
                    a.getDescricao(),
                    a.getValor(),
                    a.getPontosEstimados(),
                    a.getCartao().getNomePersonalizado(),
                    a.getStatus());
        }
        writer.flush();
        return out.toByteArray();
    }

    @Override
    public byte[] gerarRelatorioPdf(String emailUsuario) {
        List<Aquisicao> compras = buscarTodasCompras(emailUsuario);
        Document document = new Document();
        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            PdfWriter.getInstance(document, out);
            document.open();

            // Título
            Font fontTitle = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
            Paragraph title = new Paragraph("Extrato Geral de Milhas", fontTitle);
            title.setAlignment(Element.ALIGN_CENTER);
            document.add(title);
            document.add(new Paragraph(" "));

            // Tabela (5 colunas)
            PdfPTable table = new PdfPTable(5);
            table.setWidthPercentage(100);

            // Cabeçalhos
            addTableHeader(table, "Data");
            addTableHeader(table, "Descrição");
            addTableHeader(table, "Valor");
            addTableHeader(table, "Pontos");
            addTableHeader(table, "Cartão");

            // Formatador
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");

            // Dados
            for (Aquisicao a : compras) {
                table.addCell(a.getDataCompra() != null ? a.getDataCompra().format(formatter) : "");
                table.addCell(a.getDescricao());
                table.addCell(String.format("R$ %.2f", a.getValor()));

                Double pontos = a.getPontosEstimados() != null ? a.getPontosEstimados() : 0.0;
                table.addCell(String.format("%.0f", pontos));

                table.addCell(a.getCartao().getNomePersonalizado());
            }

            document.add(table);
            document.close();

        } catch (Exception e) {
            e.printStackTrace();
        }

        return out.toByteArray();
    }

    private void addTableHeader(PdfPTable table, String headerTitle) {
        PdfPCell header = new PdfPCell();
        header.setPhrase(new Phrase(headerTitle));
        header.setBackgroundColor(java.awt.Color.LIGHT_GRAY);
        header.setHorizontalAlignment(Element.ALIGN_CENTER);
        table.addCell(header);
    }
}
