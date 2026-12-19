package co.onmind.hex.transverse.logging;

import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.ext.Provider;
import org.jboss.logging.Logger;
import org.jboss.logging.MDC;

import java.io.IOException;
import java.util.UUID;

@Provider
public class LoggingFilter implements ContainerRequestFilter, ContainerResponseFilter {

    private static final Logger logger = Logger.getLogger(LoggingFilter.class);
    private static final String REQUEST_ID_KEY = "requestId";
    private static final String START_TIME_KEY = "startTime";

    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        String requestId = UUID.randomUUID().toString().substring(0, 8);
        MDC.put(REQUEST_ID_KEY, requestId);
        requestContext.setProperty(START_TIME_KEY, System.currentTimeMillis());

        logger.infof("Incoming request: %s %s - RequestId: %s - Thread: %s",
                requestContext.getMethod(),
                requestContext.getUriInfo().getPath(),
                requestId,
                Thread.currentThread().getName());
    }

    @Override
    public void filter(ContainerRequestContext requestContext, ContainerResponseContext responseContext) throws IOException {
        try {
            Long startTime = (Long) requestContext.getProperty(START_TIME_KEY);
            long duration = startTime != null ? System.currentTimeMillis() - startTime : 0;
            String requestId = (String) MDC.get(REQUEST_ID_KEY);

            logger.infof("Outgoing response: %s %s - Status: %d - Duration: %dms - RequestId: %s",
                    requestContext.getMethod(),
                    requestContext.getUriInfo().getPath(),
                    responseContext.getStatus(),
                    duration,
                    requestId);
        } finally {
            MDC.remove(REQUEST_ID_KEY);
        }
    }
}
