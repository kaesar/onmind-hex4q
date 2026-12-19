package co.onmind.hex.infrastructure.webclients.adapter;

import co.onmind.hex.application.dto.AbcRequest;
import co.onmind.hex.application.dto.AbcResponse;
import co.onmind.hex.application.ports.out.AbcPort;
import co.onmind.hex.infrastructure.webclients.client.AbcClient;
import io.smallrye.faulttolerance.api.ApplyGuard;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.jboss.logging.Logger;

@ApplicationScoped
public class AbcAdapter implements AbcPort {

    private static final Logger logger = Logger.getLogger(AbcAdapter.class);

    private final AbcClient abcClient;

    public AbcAdapter(@RestClient AbcClient abcClient) {
        this.abcClient = abcClient;
    }

    @Override
    @ApplyGuard("abc")
    public AbcResponse sheet(String show, String from, String some) {
        AbcRequest request = AbcRequest.builder()
                .what("find")
                .from(from != null ? from : "xykit")
                .some(some != null ? some : "sheet")
                .show(show != null ? show : "kit01 sheetid, kit02 name, kit03 title, kit05 model")
                .build();
        logger.debugf("XDB sheet request: show=%s", request.show());
        return abcClient.post(request);
    }

    @Override
    @ApplyGuard("abc")
    public AbcResponse exec(AbcRequest request) {
        logger.debugf("XDB exec request: what=%s", request.what());
        return abcClient.post(request);
    }
}
