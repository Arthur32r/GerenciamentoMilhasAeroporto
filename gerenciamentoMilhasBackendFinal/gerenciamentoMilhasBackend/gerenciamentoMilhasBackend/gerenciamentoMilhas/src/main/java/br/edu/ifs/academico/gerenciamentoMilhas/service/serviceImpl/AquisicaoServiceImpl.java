package br.edu.ifs.academico.gerenciamentoMilhas.service.serviceImpl;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import br.edu.ifs.academico.gerenciamentoMilhas.Entity.Aquisicao;
import br.edu.ifs.academico.gerenciamentoMilhas.Entity.Cartao;
import br.edu.ifs.academico.gerenciamentoMilhas.Entity.StatusAquisicao;
import br.edu.ifs.academico.gerenciamentoMilhas.repository.AquisicaoRepository;
import br.edu.ifs.academico.gerenciamentoMilhas.repository.CartaoRepository;
import br.edu.ifs.academico.gerenciamentoMilhas.service.AquisicaoService;

@Service
public class AquisicaoServiceImpl implements AquisicaoService {

    @Autowired
    private AquisicaoRepository aquisicaoRepository;

    @Autowired
    private CartaoRepository cartaoRepository;

    // Define onde os arquivos serão salvos
    private final String PASTA_UPLOAD = "uploads/";

    @Override
    public Aquisicao registrarCompra(Aquisicao aquisicao, Long cartaoId, MultipartFile file) {
        // Busca o Cartão
        Cartao cartao = cartaoRepository.findById(cartaoId)
                .orElseThrow(() -> new RuntimeException("Cartão não encontrado!"));

        // Lógica de Salvar Arquivo (Se o usuário enviou um)
        if (file != null && !file.isEmpty()) {
            try {
                String nomeArquivo = UUID.randomUUID().toString() + "_" + file.getOriginalFilename();
                Path caminhoPasta = Paths.get(PASTA_UPLOAD);

                if (!Files.exists(caminhoPasta)) {
                    Files.createDirectories(caminhoPasta);
                }

                Path caminhoArquivo = caminhoPasta.resolve(nomeArquivo);
                Files.copy(file.getInputStream(), caminhoArquivo);

                aquisicao.setComprovanteUrl(PASTA_UPLOAD + nomeArquivo);

            } catch (IOException e) {
                throw new RuntimeException("Erro ao salvar arquivo", e);
            }
        }

        // Calcular Pontos
        Double fator = cartao.getFatorConversao() != null ? cartao.getFatorConversao() : 1.0;
        Double pontos = (aquisicao.getValor() * fator) * 0.5;
        aquisicao.setPontosEstimados(pontos);

        // Preencher dados automáticos
        aquisicao.setCartao(cartao);
        // Vincula o dono do cartão à compra para o Admin identificar na moderação
        aquisicao.setUsuario(cartao.getUsuario());
        aquisicao.setStatus(StatusAquisicao.PENDENTE);

        if (aquisicao.getDataCompra() == null) {
            aquisicao.setDataCompra(LocalDate.now(java.time.ZoneId.of("America/Sao_Paulo")));
        }

        return aquisicaoRepository.save(aquisicao);
    }

    @Override
    public List<Aquisicao> listarComprasPorCartao(Long cartaoId) {
        return aquisicaoRepository.findByCartaoId(cartaoId);
    }

    @Override
    public Aquisicao atualizarStatus(Long id, StatusAquisicao novoStatus) {
        // Busca a compra pelo ID
        Aquisicao aquisicao = aquisicaoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Aquisição não encontrada!"));

        // Atualiza o status
        aquisicao.setStatus(novoStatus);

        // Salva a alteração
        return aquisicaoRepository.save(aquisicao);
    }

    @Override
    public List<Aquisicao> listarPendentes() {
        return aquisicaoRepository.findByStatus(StatusAquisicao.PENDENTE);
    }
}