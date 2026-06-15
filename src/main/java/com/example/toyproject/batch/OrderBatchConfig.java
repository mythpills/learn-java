package com.example.toyproject.batch;

import com.example.toyproject.client.TaxClient;
import com.example.toyproject.model.Order;
import com.example.toyproject.repository.OrderRepository;
import org.springframework.batch.core.Job;
import org.springframework.batch.core.Step;
import org.springframework.batch.core.job.builder.JobBuilder;
import org.springframework.batch.core.repository.JobRepository;
import org.springframework.batch.core.step.builder.StepBuilder;
import org.springframework.batch.item.ItemProcessor;
import org.springframework.batch.item.ItemReader;
import org.springframework.batch.item.ItemWriter;
import org.springframework.batch.item.data.RepositoryItemReader;
import org.springframework.batch.item.data.builder.RepositoryItemReaderBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.PlatformTransactionManager;

import java.util.Collections;
import java.util.List;

@Configuration
public class OrderBatchConfig {

    private final OrderRepository orderRepository;
    private final TaxClient taxClient;

    public OrderBatchConfig(OrderRepository orderRepository, TaxClient taxClient) {
        this.orderRepository = orderRepository;
        this.taxClient = taxClient;
    }

    // 1. READER: Pulls PENDING orders from Oracle
    @Bean
    public RepositoryItemReader<Order> orderReader() {
        return new RepositoryItemReaderBuilder<Order>()
                .name("orderReader")
                .repository(orderRepository)
                .methodName("findByStatus") // Make sure to add: List<Order> findByStatus(String status, org.springframework.data.domain.Pageable pageable) in OrderRepository!
                .arguments(Collections.singletonList("PENDING"))
                .pageSize(10)
                .sorts(Collections.singletonMap("id", Sort.Direction.ASC))
                .build();
    }

    // 2. PROCESSOR: Calculates tax via Feign Client
    @Bean
    public ItemProcessor<Order, Order> orderProcessor() {
        return order -> {
            try {
                String mathQuestion = order.getPrice().toString() + "*0.20";
                String taxAmountText = taxClient.getTaxRate(mathQuestion);

                java.math.BigDecimal taxAmount = new java.math.BigDecimal(taxAmountText.trim());
                order.setPrice(order.getPrice().add(taxAmount));
                order.setStatus("PROCESSED");
            } catch (Exception e) {
                order.setStatus("FAILED_PROCESSING");
            }
            return order;
        };
    }

    // 3. WRITER: Saves chunks back to Oracle DB
    @Bean
    public ItemWriter<Order> orderWriter() {
        return chunk -> orderRepository.saveAll(chunk.getItems());
    }

    // 4. STEP: Combines Reader, Processor, and Writer into chunks of 10
    @Bean
    public Step enrichOrderStep(JobRepository jobRepository, PlatformTransactionManager transactionManager) {
        return new StepBuilder("enrichOrderStep", jobRepository)
                .<Order, Order>chunk(10, transactionManager)
                .reader(orderReader())
                .processor(orderProcessor())
                .writer(orderWriter())
                .build();
    }

    // 5. JOB: Executes the step
    @Bean
    public Job enrichOrderJob(JobRepository jobRepository, Step enrichOrderStep) {
        return new JobBuilder("enrichOrderJob", jobRepository)
                .start(enrichOrderStep)
                .build();
    }
}