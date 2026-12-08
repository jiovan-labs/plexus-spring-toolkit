/*
 * Copyright (c) 2026 Jiovan Ltd. All rights reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.jiovan.plexus.spring.toolkit.property;


import java.io.Serializable;
import java.time.Duration;
import java.time.temporal.ChronoUnit;
import org.springframework.boot.convert.DurationUnit;
import com.jiovan.plexus.spring.toolkit.enumeration.MinioAccessType;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;


/**
 * Properties of {@link io.minio.MinioClient}
 *
 * @author David Hsing
 */
@Getter
@Setter
@ToString
@SuppressWarnings("unused")
public class MinioProperties implements Serializable {
    /**
     * Endpoint host, is a domain name, IPv4 or IPv6 address, such as
     * <pre>
     *     s3.amazonaws.com
     *     localhost
     *     127.0.0.1
     * </pre>
     */
    private String endpoint;

    /**
     * Endpoint port, range in [1, 65535]
     * <p>
     * Default is 9000
     */
    private Integer port = 9000;

    /**
     * Indicates the protocol to access endpoint, using HTTPS or HTTP
     */
    private Boolean sslEnabled;

    /**
     * Endpoint region
     */
    private String region;

    /**
     * Access key to access endpoint
     */
    private String accessKey;

    /**
     * Secret key to access endpoint
     */
    private String secretKey;

    /**
     * The domain of endpoint for accessing files
     * <p>
     * For example: {@code "https://cdn.example.com"}
     */
    private String domain;

    /**
     * Indicates whether the file url should be presigned
     * <p>
     * Default is {@code true}. When set to {@code false} the url is returned without any signature,
     * the expiration no longer takes effect, and the bucket must allow anonymous
     * {@code s3:GetObject} access, which is typically the case when the endpoint is published
     * through a reverse proxy that performs its own authentication
     */
    private Boolean presignUrlEnabled = true;

    /**
     * Name for user agent
     */
    private String userAgentName;

    /**
     * Version for user agent
     */
    private String userAgentVersion;

    /**
     * Connect timeout to access endpoint
     */
    private Duration connectTimeout = Duration.ofSeconds(10L);

    /**
     * Read timeout to access endpoint
     * <p>
     * If a duration suffix is not specified, seconds will be used
     */
    @DurationUnit(value = ChronoUnit.SECONDS)
    private Duration readTimeout = Duration.ofSeconds(30L);

    /**
     * Write timeout to access endpoint
     * <p>
     * If a duration suffix is not specified, seconds will be used
     */
    @DurationUnit(value = ChronoUnit.SECONDS)
    private Duration writeTimeout = Duration.ofSeconds(30L);

    /**
     * Enables dual-stack endpoint for Amazon S3 endpoint
     */
    private Boolean dualStackEnabled;

    /**
     * Enables virtual-style endpoint
     */
    private Boolean virtualStyleEnabled;

    /**
     * Default bucket for endpoint
     * <p>
     * Optional. If not set, the bucket will not be created or configured automatically
     */
    private DefaultBucket defaultBucket;


    /**
     * Settings of the default bucket for the endpoint
     */
    @Getter
    @Setter
    @ToString
    public static class DefaultBucket implements Serializable {
        /**
         * Bucket name
         */
        private String bucketName;

        /**
         * Indicates whether to automatically create the bucket if not exists
         * <p>
         * Default is {@code true}
         */
        private Boolean autoCreate = true;

        /**
         * The canned access control for accessing files
         * <p>
         * For example: "private", "public-read", "public-read-write"
         */
        private MinioAccessType accessControl = MinioAccessType.PRIVATE;
    }
}
