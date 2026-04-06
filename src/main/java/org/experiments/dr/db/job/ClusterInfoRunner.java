package org.experiments.dr.db.job;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class ClusterInfoRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(ClusterInfoRunner.class);

    private final ClusterInfoRepository clusterInfoRepository;

    public ClusterInfoRunner(ClusterInfoRepository clusterInfoRepository) {
        this.clusterInfoRepository = clusterInfoRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        var info = clusterInfoRepository.queryClusterInfo();
        log.info("Server: {} | Role: {}", info.serverName(), info.replicaRole());
    }
}
