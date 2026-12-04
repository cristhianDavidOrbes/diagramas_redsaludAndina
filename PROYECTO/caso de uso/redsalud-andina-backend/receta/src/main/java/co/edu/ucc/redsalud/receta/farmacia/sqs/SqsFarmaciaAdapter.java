package co.edu.ucc.redsalud.receta.farmacia.sqs;

import co.edu.ucc.redsalud.receta.farmacia.DespachoFarmaciaPort;
import co.edu.ucc.redsalud.receta.prescripcion.EstadoFarmacia;
import co.edu.ucc.redsalud.receta.prescripcion.RecetaMedica;
import software.amazon.awssdk.services.sqs.SqsAsyncClient;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;

public class SqsFarmaciaAdapter implements DespachoFarmaciaPort {

    private final SqsAsyncClient sqs;
    private final String queueUrl;

    public SqsFarmaciaAdapter(SqsAsyncClient sqs, String queueUrl) {
        this.sqs = sqs;
        this.queueUrl = queueUrl;
    }

    @Override
    public EstadoFarmacia publicarEnColaFarmacia(RecetaMedica r) {
        SendMessageRequest req = SendMessageRequest.builder()
                .queueUrl(queueUrl)
                .messageGroupId(r.recetaId())
                .messageDeduplicationId(r.firma().hashSha256())
                .messageBody(r.recetaId() + "|" + r.pacienteId() + "|" + r.medicamentos())
                .build();
        sqs.sendMessage(req).join();
        return EstadoFarmacia.ENVIADA;
    }
}
