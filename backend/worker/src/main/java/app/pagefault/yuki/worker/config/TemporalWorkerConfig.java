package app.pagefault.yuki.worker.config;

import app.pagefault.yuki.agent.context.ContextItemCodec;
import app.pagefault.yuki.domain.agent.AgentRunRepository;
import app.pagefault.yuki.domain.agent.ContextRepository;
import app.pagefault.yuki.domain.assistant.AssistantRepository;
import app.pagefault.yuki.domain.assistant.AssistantScheduleRepository;
import app.pagefault.yuki.worker.dispatch.AssistantWorkflowDispatcher;
import app.pagefault.yuki.worker.dispatch.TemporalAssistantDispatcher;
import app.pagefault.yuki.worker.observability.OtelTemporalContextPropagator;
import app.pagefault.yuki.worker.schedule.ScheduleSyncPort;
import app.pagefault.yuki.worker.schedule.TemporalScheduleManager;
import app.pagefault.yuki.worker.temporal.AssistantLoopActivities;
import app.pagefault.yuki.worker.temporal.AssistantLoopWorkflowImpl;
import app.pagefault.yuki.worker.temporal.AssistantWorkflowIds;
import app.pagefault.yuki.worker.temporal.ScheduleTriggerActivities;
import app.pagefault.yuki.worker.temporal.ScheduleTriggerActivitiesImpl;
import app.pagefault.yuki.worker.temporal.ScheduleTriggerWorkflowImpl;
import app.pagefault.yuki.worker.temporal.SubAgentWorkflowImpl;
import io.micrometer.tracing.Tracer;
import io.temporal.client.WorkflowClient;
import io.temporal.client.WorkflowClientOptions;
import io.temporal.client.schedules.ScheduleClient;
import io.temporal.client.schedules.ScheduleClientOptions;
import io.temporal.serviceclient.WorkflowServiceStubs;
import io.temporal.serviceclient.WorkflowServiceStubsOptions;
import io.temporal.worker.Worker;
import io.temporal.worker.WorkerFactory;
import jakarta.annotation.PreDestroy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;
import java.util.List;

@Configuration
@ConditionalOnProperty(name = "yuki.temporal.enabled", havingValue = "true", matchIfMissing = true)
public class TemporalWorkerConfig {

    private static final Logger log = LoggerFactory.getLogger(TemporalWorkerConfig.class);

    private WorkerFactory workerFactory;
    private WorkflowServiceStubs serviceStubs;

    @Bean
    public WorkflowServiceStubs workflowServiceStubs(
            @Value("${yuki.temporal.address:localhost:7233}") String address) {
        this.serviceStubs = WorkflowServiceStubs.newServiceStubs(
                WorkflowServiceStubsOptions.newBuilder().setTarget(address).build());
        return this.serviceStubs;
    }

    @Bean
    public WorkflowClient workflowClient(
            WorkflowServiceStubs stubs,
            ObjectProvider<Tracer> tracerProvider,
            @Value("${yuki.temporal.namespace:default}") String namespace) {
        return WorkflowClient.newInstance(
                stubs,
                WorkflowClientOptions.newBuilder()
                        .setNamespace(namespace)
                        .setContextPropagators(List.of(
                                new OtelTemporalContextPropagator(tracerProvider.getIfAvailable())))
                        .build());
    }

    @Bean
    public ScheduleClient scheduleClient(
            WorkflowServiceStubs stubs,
            @Value("${yuki.temporal.namespace:default}") String namespace) {
        return ScheduleClient.newInstance(
                stubs,
                ScheduleClientOptions.newBuilder().setNamespace(namespace).build());
    }

    @Bean
    public AssistantWorkflowDispatcher assistantWorkflowDispatcher(WorkflowClient client) {
        return new TemporalAssistantDispatcher(client);
    }

    @Bean
    public ScheduleSyncPort scheduleSyncPort(
            ScheduleClient scheduleClient,
            AssistantScheduleRepository scheduleRepository) {
        return new TemporalScheduleManager(scheduleClient, scheduleRepository);
    }

    @Bean
    public ScheduleTriggerActivities scheduleTriggerActivities(
            AssistantScheduleRepository schedules,
            AssistantRepository assistants,
            AgentRunRepository runs,
            ContextRepository contexts,
            AssistantWorkflowDispatcher dispatcher,
            ContextItemCodec codec,
            Clock clock) {
        return new ScheduleTriggerActivitiesImpl(schedules, assistants, runs, contexts, dispatcher, codec, clock);
    }

    @Bean
    public WorkerFactory temporalWorkerFactory(
            WorkflowClient client,
            AssistantLoopActivities assistantLoopActivities,
            ScheduleTriggerActivities scheduleTriggerActivities,
            @Value("${yuki.temporal.auto-start:true}") boolean autoStart) {
        this.workerFactory = WorkerFactory.newInstance(client);
        Worker worker = workerFactory.newWorker(AssistantWorkflowIds.TASK_QUEUE);
        worker.registerWorkflowImplementationTypes(
                AssistantLoopWorkflowImpl.class,
                ScheduleTriggerWorkflowImpl.class,
                SubAgentWorkflowImpl.class);
        worker.registerActivitiesImplementations(assistantLoopActivities, scheduleTriggerActivities);
        if (autoStart) {
            workerFactory.start();
            log.info("Temporal Worker started on task queue {}", AssistantWorkflowIds.TASK_QUEUE);
        }
        return this.workerFactory;
    }

    @PreDestroy
    public void shutdown() {
        if (workerFactory != null) {
            workerFactory.shutdown();
        }
        if (serviceStubs != null) {
            serviceStubs.shutdown();
        }
    }
}
