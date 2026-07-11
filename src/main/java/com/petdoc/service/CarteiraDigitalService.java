package com.petdoc.service;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import com.openhtmltopdf.svgsupport.BatikSVGDrawer;
import com.petdoc.dto.api.pet.CarteiraDigitalDTO;
import com.petdoc.model.Pet;
import com.petdoc.model.Vacina;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StreamUtils;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.List;

/**
 * Service responsavel pela geraracao de PDF
 */
@Service
public class CarteiraDigitalService {

    private static final String TEMPLATE_CARTEIRA_DIGITAL = "carteira/carteira-digital";
    private static final String LOGO_PETDOC = "static/images/petdoc-logo_compressed2.png";

    private final TemplateEngine templateEngine;

    public CarteiraDigitalService(TemplateEngine templateEngine) {
        this.templateEngine = templateEngine;
    }

    public byte[] gerarCarteiraPDF(Pet pet, List<Vacina> vacinas, String tutorNome) {
        CarteiraDigitalDTO carteira = CarteiraDigitalDTO.fromPet(pet, vacinas, tutorNome);
        Context contexto = montarContextoCarteira(carteira);
        String html = renderizarCarteira(contexto);

        return converterHtmlParaPdf(html);
    }

    private Context montarContextoCarteira(CarteiraDigitalDTO carteira) {
        Context contexto = new Context();
        contexto.setVariable("carteira", carteira);
        contexto.setVariable("logoPetDoc", carregarImagemBase64(LOGO_PETDOC));
        return contexto;
    }

    private String renderizarCarteira(Context contexto) {
        return templateEngine.process(TEMPLATE_CARTEIRA_DIGITAL, contexto);
    }

    /**
     * Carrega uma imagem do Classpath (resources) e converte para string Base64 pronta para HTML.
     */
    private String carregarImagemBase64(String caminhoResource) {
        try {
            ClassPathResource resource = new ClassPathResource(caminhoResource);
            if (resource.exists()) {
                byte[] imageBytes = StreamUtils.copyToByteArray(resource.getInputStream());
                String base64 = Base64.getEncoder().encodeToString(imageBytes);
                String mimeType = caminhoResource.endsWith(".jpg") || caminhoResource.endsWith(".jpeg") ? "image/jpeg" : "image/png";
                return "data:" + mimeType + ";base64," + base64;
            }
        } catch (IOException e) {
        }
        return "";
    }

    private byte[] converterHtmlParaPdf(String html) {
        try (ByteArrayOutputStream os = new ByteArrayOutputStream()) {
            PdfRendererBuilder builder = new PdfRendererBuilder();

            builder.useFastMode();

            builder.useSVGDrawer(new BatikSVGDrawer());
            builder.withHtmlContent(html, "/");
            builder.toStream(os);
            builder.run();
            return os.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Erro ao gerar PDF da carteira digital: " + e.getMessage(), e);
        }
    }
}
