package org.experiments.dr.db.job;

import io.micronaut.runtime.Micronaut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class Application {

    private static final Logger log = LoggerFactory.getLogger(Application.class);

    public static void main(String[] args) {
        long start = System.nanoTime();
        Micronaut.build(args).banner(false).mainClass(Application.class).start();
        log.info("Started in {}s", String.format("%.3f", (System.nanoTime() - start) / 1_000_000_000.0));
    }
}
