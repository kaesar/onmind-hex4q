package co.onmind.hex.infrastructure.storage;

import co.onmind.hex.application.ports.out.StorePort;
import co.onmind.hex.domain.models.StoreItem;
import com.azure.storage.blob.BlobContainerClient;
import com.azure.storage.blob.BlobServiceClient;
import com.azure.storage.blob.BlobServiceClientBuilder;
import io.smallrye.faulttolerance.api.ApplyGuard;
import jakarta.annotation.PostConstruct;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.jboss.logging.Logger;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@ApplicationScoped
public class BlobStoreAdapter implements StorePort {

    private static final Logger logger = Logger.getLogger(BlobStoreAdapter.class);

    @ConfigProperty(name = "app.blob.endpoint") String endpoint;
    @ConfigProperty(name = "app.blob.account") String account;
    @ConfigProperty(name = "app.blob.key") Optional<String> key;

    private BlobServiceClient blobServiceClient;

    @PostConstruct
    void init() {
        var builder = new BlobServiceClientBuilder()
                .endpoint(endpoint);
        
        String accountKey = key.orElse("");
        if (!accountKey.isBlank()) {
            builder.connectionString(String.format("DefaultEndpointsProtocol=http;AccountName=%s;AccountKey=%s;BlobEndpoint=%s;", 
                account, accountKey, endpoint));
        }
        
        this.blobServiceClient = builder.buildClient();
    }

    @Override
    @ApplyGuard("blob")
    public List<StoreItem> listItems(String container) {
        logger.debugf("Listing blobs for container: %s", container);
        BlobContainerClient containerClient = blobServiceClient.getBlobContainerClient(container);
        
        return containerClient.listBlobs().stream()
                .map(blobItem -> new StoreItem(
                        blobItem.getName(),
                        blobItem.getProperties().getContentLength(),
                        LocalDateTime.ofInstant(blobItem.getProperties().getLastModified().toInstant(), ZoneOffset.UTC),
                        blobItem.getProperties().getETag()
                ))
                .collect(Collectors.toList());
    }
}
