package com.primewave.ott.video.service;

import com.primewave.ott.video.dto.TranscodingMessage;
import com.primewave.ott.video.entity.VideoAsset;
import com.primewave.ott.video.entity.VideoStatus;
import com.primewave.ott.video.repository.VideoAssetRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.mediaconvert.MediaConvertClient;
import software.amazon.awssdk.services.mediaconvert.model.*;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class TranscodingService {

    private final MediaConvertClient mediaConvertClient;
    private final VideoAssetRepository videoAssetRepository;

    @Value("${aws.s3.bucket-name}")
    private String inputBucket;

    @Value("${aws.mediaconvert.output-bucket}")
    private String outputBucket;

    @Value("${aws.mediaconvert.role-arn}")
    private String roleArn;

    @Value("${aws.cloudfront.domain}")
    private String cloudfrontDomain;

    public void startTranscoding(TranscodingMessage message) {
        VideoAsset asset = videoAssetRepository.findById(message.getVideoAssetId())
            .orElseThrow(() -> new RuntimeException("VideoAsset not found: " + message.getVideoAssetId()));

        asset.setStatus(VideoStatus.TRANSCODING);
        videoAssetRepository.save(asset);

        String inputS3Uri = "s3://" + inputBucket + "/" + message.getRawS3Key();

        String outputFolder = message.getContentId() != null
            ? "hls/content/" + message.getContentId() + "/"
            : "hls/episode/" + message.getEpisodeId() + "/";

        String outputS3Uri = "s3://" + outputBucket + "/" + outputFolder;

        try {
            CreateJobRequest jobRequest = buildTranscodingJob(inputS3Uri, outputS3Uri);
            CreateJobResponse jobResponse = mediaConvertClient.createJob(jobRequest);
            String jobId = jobResponse.job().id();

            asset.setMediaconvertJobId(jobId);
            videoAssetRepository.save(asset);

            log.info("MediaConvert job created: {} for videoAssetId: {}", jobId, asset.getId());

            // In production, job completion is handled via AWS EventBridge →
            // SNS/SQS webhook → /api/video/webhook/transcoding-complete
            // For dev, you can poll or manually mark as READY (see webhook endpoint below)

        } catch (Exception e) {
            log.error("MediaConvert job creation failed for videoAssetId: {}", asset.getId(), e);
            asset.setStatus(VideoStatus.FAILED);
            videoAssetRepository.save(asset);
            throw e;
        }
    }

    private CreateJobRequest buildTranscodingJob(String inputUri, String outputUri) {
        return CreateJobRequest.builder()
            .role(roleArn)
            .settings(JobSettings.builder()
            .inputs(Input.builder()
            .fileInput(inputUri)
            .audioSelectors(java.util.Map.of( "Audio Selector 1",
                                    
            AudioSelector.builder()
            .defaultSelection(AudioDefaultSelection.DEFAULT).build()))
                                            
                            
            .build())
            .outputGroups(OutputGroup.builder()
            .name("Apple HLS")
            .outputGroupSettings(OutputGroupSettings.builder()
            .type(OutputGroupType.HLS_GROUP_SETTINGS)
            .hlsGroupSettings(HlsGroupSettings.builder()
            .destination(outputUri)
            .segmentLength(6)
            .minSegmentLength(0)
            .build())
            .build())
            .outputs(buildHlsOutputs())
            .build())
            .build())
            .build();
    }

    private List<Output> buildHlsOutputs() {
        // Three quality renditions: 1080p, 720p, 360p (adaptive bitrate)
        return List.of(
            buildHlsOutput("1080p", 1920, 1080, 5000000),
            buildHlsOutput("720p",  1280, 720,  3000000),
            buildHlsOutput("360p",  640,  360,  800000)
        );
    }

    private Output buildHlsOutput(String nameModifier, int width, int height, int bitrate) {
        return Output.builder()
                .nameModifier("_" + nameModifier)
                .containerSettings(ContainerSettings.builder()
                        .container(ContainerType.M3_U8)
                        .build())
                .videoDescription(VideoDescription.builder()
                        .width(width)
                        .height(height)
                        .codecSettings(VideoCodecSettings.builder()
                                .codec(VideoCodec.H_264)
                                .h264Settings(H264Settings.builder()
                                        .bitrate(bitrate)
                                        .rateControlMode(H264RateControlMode.CBR)
                                        .build())
                                .build())
                        .build())
                .audioDescriptions(AudioDescription.builder()
                        .codecSettings(AudioCodecSettings.builder()
                                .codec(AudioCodec.AAC)
                                .aacSettings(AacSettings.builder()
                                        .bitrate(96000)
                                        .sampleRate(48000)
                                        .build())
                                .build())
                        .build())
                .build();
    }
}