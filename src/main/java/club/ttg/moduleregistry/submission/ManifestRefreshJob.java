package club.ttg.moduleregistry.submission;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * Раз в {@code manifest-refresh.interval} перечитывает манифесты модулей
 * каталога: автор выпустил новую версию — каталог покажет её сам.
 */
@Component
@ConditionalOnProperty(name = "manifest-refresh.enabled", havingValue = "true", matchIfMissing = true)
public class ManifestRefreshJob {

    private static final Logger log = LoggerFactory.getLogger(ManifestRefreshJob.class);

    private final SubmissionService submissions;

    public ManifestRefreshJob(SubmissionService submissions) {
        this.submissions = submissions;
    }

    @Scheduled(
            initialDelayString = "${manifest-refresh.initial-delay:1m}",
            fixedDelayString = "${manifest-refresh.interval:15m}"
    )
    public void refresh() {
        int refreshed = submissions.refreshApprovedManifests();
        if (refreshed > 0) {
            log.info("Обновлены манифесты модулей каталога: {}", refreshed);
        }
    }
}
