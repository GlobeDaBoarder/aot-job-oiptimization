package org.experiments.dr.db.job;

import io.micronaut.context.annotation.Requires;
import io.micronaut.context.event.ApplicationEventListener;
import io.micronaut.context.event.StartupEvent;
import jakarta.inject.Singleton;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Singleton
@Requires(notEnv = "build")
public class ClusterInfoRunner implements ApplicationEventListener<StartupEvent> {

    private static final Logger log = LoggerFactory.getLogger(ClusterInfoRunner.class);

    private final ClusterInfoRepository clusterInfoRepository;

    public ClusterInfoRunner(ClusterInfoRepository clusterInfoRepository) {
        this.clusterInfoRepository = clusterInfoRepository;
    }

    @Override
    public void onApplicationEvent(StartupEvent event) {
        run();
    }

    public void run() {
        var info = clusterInfoRepository.queryClusterInfo();
        log.info("Server: {} | Role: {}", info.serverName(), info.replicaRole());
    }
}
