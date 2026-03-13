package com.fitnesss.activityservice.service;

import com.fitnesss.activityservice.dto.ActivityRequest;
import com.fitnesss.activityservice.dto.ActivityResponse;
import com.fitnesss.activityservice.model.Activity;
import com.fitnesss.activityservice.repository.ActivityRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;


@Service
@RequiredArgsConstructor
@Slf4j
public class ActivityService {

    private static final Logger logger = LoggerFactory.getLogger(ActivityService.class);

    private final ActivityRepository activityRepository;
    private final UserValidationService userValidationService;
    private final RabbitTemplate rabbitTemplate;

    @Value("${rabbitmq.exchange.name}")
    private String exchange;

    @Value("${rabbitmq.routing.key}")
    private String routingKey;

    public ActivityResponse trackActivity(ActivityRequest request) {
        try {
            logger.info("=== ACTIVITY TRACKING STARTED ===");
            logger.info("Request: {}", request);

            boolean isValidUser= userValidationService.validateUser(request.getUserId());
            if(!isValidUser){
                throw new RuntimeException("Invalid User ID: "+ request.getUserId());
            }

            Activity activity = Activity.builder()
                    .userId(request.getUserId())
                    .type(request.getType())
                    .caloriesBurned(request.getCaloriesBurned())
                    .duration(request.getDuration())
                    .startTime(request.getStartTime())
                    .additionalMetrics(request.getAdditionalMetrics())
                    .build();

            logger.info("Activity object created: {}", activity);
            System.out.println("Activity created here: " + activity);

            // Check repository availability
            logger.info("Repository available: {}", activityRepository != null);
            logger.info("Repository class: {}", activityRepository.getClass().getName());

            Activity savedActivity = activityRepository.save(activity);

            //Publish to rabbitMq for AI processing
            try{
                rabbitTemplate.convertAndSend(exchange, routingKey, savedActivity);
            }
            catch (Exception e){
                log.error("----> failed to publish activity to RabbitMQ----->", e);
            }
            System.out.println("Saved ID: " + savedActivity.getId());

            logger.info("Activity saved successfully!");
            logger.info("Saved Activity ID: {}", savedActivity.getId());
            logger.info("Saved Activity CreatedAt: {}", savedActivity.getCreatedAt());
            logger.info("Saved Activity UpdatedAt: {}", savedActivity.getUpdatedAt());
            logger.info("Full saved activity: {}", savedActivity);

            ActivityResponse response = mapToResponse(savedActivity);
            logger.info("Response mapped successfully");
            logger.info("=== ACTIVITY TRACKING COMPLETED ===");

            return response;

        } catch (Exception e) {
            logger.error("ERROR during activity tracking: {}", e.getMessage(), e);
            System.err.println("ERROR: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to save activity: " + e.getMessage(), e);
        }
    }

    private ActivityResponse mapToResponse(Activity savedActivity) {
        ActivityResponse activityResponse = new ActivityResponse();
        activityResponse.setId(savedActivity.getId());
        activityResponse.setUserId(savedActivity.getUserId());
        activityResponse.setType(savedActivity.getType());
        activityResponse.setDuration(savedActivity.getDuration());
        activityResponse.setCaloriesBurned(savedActivity.getCaloriesBurned());
        activityResponse.setStartTime(savedActivity.getStartTime());
        activityResponse.setAdditionalMetrics(savedActivity.getAdditionalMetrics());
        activityResponse.setCreatedAt(savedActivity.getCreatedAt());
        activityResponse.setUpdatedAt(savedActivity.getUpdatedAt());
        return activityResponse;

    }

    public List<ActivityResponse> getUserActivity(String userId) {
        List<Activity> activities = activityRepository.findByUserId(userId);
        return activities.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public ActivityResponse getActivityById(String activityId) {
        Optional<Activity> activity = activityRepository.findById(activityId);
        if(activity.isPresent()){
            return mapToResponse(activity.get());
        }
        else{
            throw new RuntimeException("Activity not found with id: " + activityId);
        }
    }
}
