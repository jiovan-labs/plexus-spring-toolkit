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

package com.jiovan.plexus.spring.toolkit.util;


import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Nullable;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.time.DurationUtils;
import com.jiovan.plexus.common.toolkit.util.CollectionPlainWraps;
import com.jiovan.plexus.common.toolkit.util.ListPlainWraps;
import com.jiovan.plexus.common.toolkit.util.MapPlainWraps;
import com.jiovan.plexus.common.toolkit.util.StringUtilsWraps;
import com.jiovan.plexus.spring.toolkit.enumeration.MinioAccessType;
import com.jiovan.plexus.spring.toolkit.property.MinioProperties;
import io.minio.BucketExistsArgs;
import io.minio.GetBucketPolicyArgs;
import io.minio.MakeBucketArgs;
import io.minio.MinioClient;
import io.minio.SetBucketPolicyArgs;


/**
 * Utilities for {@link io.minio.MinioClient}
 *
 * @author David Hsing
 *
 * @see io.minio.MinioClient
 */
@SuppressWarnings({"unused", "BooleanMethodIsAlwaysInverted", "UnusedReturnValue"})
public abstract class MinioConfigWraps {
    /**
     * Build a configured MinIO client. Bucket creation and access setup are skipped when no bucket is configured.
     *
     * @param properties The properties, may be {@code null}
     *
     * @return The configured MinIO client
     *
     * @throws Exception If the operation fails
     */
    @Nonnull
    public static MinioClient minioClient(@Nonnull MinioProperties properties) throws Exception {
        MinioClient.Builder clientBuilder = MinioClient.builder();
        clientBuilder.endpoint(properties.getEndpoint(), ObjectUtils.getIfNull(properties.getPort(), 9000), BooleanUtils.isTrue(properties.getSslEnabled()));
        if (StringUtils.isNotBlank(properties.getAccessKey()) || StringUtils.isNotBlank(properties.getSecretKey())) {
            clientBuilder.credentials(properties.getAccessKey(), properties.getSecretKey());
        }
        if (StringUtils.isNotBlank(properties.getRegion())) {
            clientBuilder.region(properties.getRegion());
        }
        long connectTimeout = DurationUtils.isPositive(properties.getConnectTimeout()) ? properties.getConnectTimeout().toMillis() : 0L;
        long writeTimeout = DurationUtils.isPositive(properties.getWriteTimeout()) ? properties.getWriteTimeout().toMillis() : 0L;
        long readTimeout = DurationUtils.isPositive(properties.getReadTimeout()) ? properties.getReadTimeout().toMillis() : 0L;
        MinioClient minioClient = clientBuilder.build();
        minioClient.setTimeout(connectTimeout, writeTimeout, readTimeout);
        if (StringUtils.isNoneBlank(properties.getUserAgentName(), properties.getUserAgentVersion())) {
            minioClient.setAppInfo(properties.getUserAgentName(), properties.getUserAgentVersion());
        }
        if (BooleanUtils.isTrue(properties.getDualStackEnabled())) {
            minioClient.enableDualStackEndpoint();
        } else {
            minioClient.disableDualStackEndpoint();
        }
        if (BooleanUtils.isTrue(properties.getVirtualStyleEnabled())) {
            minioClient.enableVirtualStyleEndpoint();
        } else {
            minioClient.disableVirtualStyleEndpoint();
        }
        MinioProperties.DefaultBucket defaultBucket = properties.getDefaultBucket();
        if (defaultBucket != null && StringUtils.isNotBlank(defaultBucket.getBucketName())) {
            String bucketName = defaultBucket.getBucketName();
            if (BooleanUtils.isTrue(defaultBucket.getAutoCreate()) && !isBucketExist(minioClient, bucketName)) {
                makeBucket(minioClient, bucketName, properties.getRegion());
            }
            if (defaultBucket.getAccessControl() != null && isBucketExist(minioClient, bucketName)) {
                setBucketAccess(minioClient, bucketName, defaultBucket.getAccessControl());
            }
        }
        return minioClient;
    }

    /**
     * Return whether the configured bucket exists.
     *
     * @param client The MinIO client, may be {@code null}
     * @param bucket The bucket name, may be {@code null} or blank
     *
     * @return Whether the condition holds, {@code false} if the bucket name is blank
     *
     * @throws Exception If the operation fails
     */
    public static boolean isBucketExist(@Nonnull MinioClient client, @Nullable String bucket) throws Exception {
        if (StringUtils.isBlank(bucket)) {
            return false;
        }
        BucketExistsArgs existsArgs = BucketExistsArgs.builder().bucket(bucket).build();
        return client.bucketExists(existsArgs);
    }

    /**
     * Return whether the configured bucket is publicly accessible.
     *
     * @param client The MinIO client, may be {@code null}
     * @param bucket The bucket name, may be {@code null} or blank
     *
     * @return Whether the condition holds, {@code false} if the bucket name is blank
     */
    @SuppressWarnings("unchecked")
    public static boolean isBucketPublic(@Nonnull MinioClient client, @Nullable String bucket) {
        if (StringUtils.isBlank(bucket)) {
            return false;
        }
        try {
            GetBucketPolicyArgs policyArgs = GetBucketPolicyArgs.builder().bucket(bucket).build();
            String policyJson = client.getBucketPolicy(policyArgs);
            if (StringUtils.isBlank(policyJson)) {
                return false;
            }
            Map<String, Object> policyMap = JsonParserWraps.parseJsonToMap(policyJson);
            if (MapPlainWraps.isEmpty(policyMap)) {
                return false;
            }
            List<Map<String, Object>> statements = (List<Map<String, Object>>) policyMap.get("Statement");
            if (ListPlainWraps.isEmpty(statements)) {
                return false;
            }
            for (Map<String, Object> statement : statements) {
                if (!StringUtilsWraps.equalsIgnoreCase((String) statement.get("Effect"), "Allow")) {    // $NON-NLS-1$ // $NON-NLS-2$
                    continue;
                }
                if (!CollectionPlainWraps.containsString((List<String>) statement.get("Action"), "s3:GetObject")) {    // $NON-NLS-1$ // $NON-NLS-2$
                    continue;
                }
                if (!CollectionPlainWraps.containsString((List<String>) statement.get("Resource"), "arn:aws:s3:::" + bucket + "/*")) {    // $NON-NLS-1$ // $NON-NLS-2$ // $NON-NLS-3$
                    continue;
                }
                if (statement.get("Principal") instanceof String || statement.get("Principal") instanceof Map) {
                    if (statement.get("Principal") instanceof String alias && alias.equals("*")) {
                        return true;
                    }
                    Map<String, Object> principal = (Map<String, Object>) statement.get("Principal");    // $NON-NLS-1$
                    List<?> aws = (principal == null) ? null : (List<?>) principal.get("AWS");    // $NON-NLS-1$
                    if (StringUtilsWraps.equals(Objects.toString(ListPlainWraps.getFirst(aws)), "*")) {    // $NON-NLS-1$
                        return true;
                    }
                }
            }
        } catch (Exception ignored) {
        }
        return false;
    }

    /**
     * Create the configured bucket.
     *
     * @param client The MinIO client, may be {@code null}
     * @param bucket The bucket name, may be {@code null} or blank
     * @param region The region, may be {@code null} or blank
     *
     * @throws Exception If the operation fails
     */
    public static void makeBucket(@Nonnull MinioClient client, @Nullable String bucket, @Nullable String region) throws Exception {
        if (StringUtils.isBlank(bucket)) {
            return;
        }
        MakeBucketArgs.Builder argsBuilder = MakeBucketArgs.builder().bucket(bucket);
        StringUtilsWraps.ifNotBlank(region, argsBuilder::region);
        client.makeBucket(argsBuilder.objectLock(true).build());
    }

    /**
     * Set the access policy of the configured bucket.
     *
     * @param client The MinIO client, may be {@code null}
     * @param bucket The bucket name, may be {@code null} or blank
     * @param access The access type
     *
     * @throws Exception If the operation fails
     */
    public static void setBucketAccess(@Nonnull MinioClient client, @Nullable String bucket, @Nonnull MinioAccessType access) throws Exception {
        if (StringUtils.isBlank(bucket)) {
            return;
        }
        Map<String, Object> readonlyPolicy = new HashMap<>();
        // Fixed version, only "2012-10-17" and "2008-10-17" available
        readonlyPolicy.put("Version", "2012-10-17");    // $NON-NLS-1$ // $NON-NLS-2$
        Map<String, Object> policyStatement = new HashMap<>();
        switch (access) {
            case DEFAULT:
                policyStatement.put("Effect", "Allow");    // $NON-NLS-1$ // $NON-NLS-2$
                policyStatement.put("Principal", Collections.singletonMap("AWS", Collections.singletonList("arn:aws:iam::owner-account-id:root")));    // $NON-NLS-1$ // $NON-NLS-2$ // $NON-NLS-3$
                policyStatement.put("Action", Set.of("s3:GetBucketLocation", "s3:ListBucket", "s3:ListBucketMultipartUploads", "s3:GetObject", "s3:PutObject", "s3:DeleteObject"));    // $NON-NLS-1$ // $NON-NLS-2$ $NON-NLS-3$ // $NON-NLS-4$ // $NON-NLS-5$ // $NON-NLS-6$ // $NON-NLS-7$
                policyStatement.put("Resource", Set.of("arn:aws:s3:::" + bucket, "arn:aws:s3:::" + bucket + "/*"));    // $NON-NLS-1$ // $NON-NLS-2$ // $NON-NLS-3$ // $NON-NLS-4$
                break;
            case PRIVATE:
                policyStatement.put("Effect", "Deny");    // $NON-NLS-1$ // $NON-NLS-2$
                policyStatement.put("Principal", Collections.singletonMap("AWS", Collections.singletonList("*")));    // $NON-NLS-1$ // $NON-NLS-2$ // $NON-NLS-3$
                policyStatement.put("Action", Collections.singletonList("s3:GetObject"));    // $NON-NLS-1$ // $NON-NLS-2$
                policyStatement.put("Resource", Collections.singletonList("arn:aws:s3:::" + bucket + "/*"));    // $NON-NLS-1$ // $NON-NLS-2$ // $NON-NLS-3$
                break;
            case PUBLIC_READ:
            case PUBLIC_READ_WRITE:
                Set<String> publicActions = (access == MinioAccessType.PUBLIC_READ) ? Set.of("s3:GetObject") : Set.of("s3:GetObject", "s3:PutObject", "s3:DeleteObject");    // $NON-NLS-1$ // $NON-NLS-2$ // $NON-NLS-3$ // $NON-NLS-4$
                policyStatement.put("Effect", "Allow");    // $NON-NLS-1$ // $NON-NLS-2$
                policyStatement.put("Principal", Collections.singletonMap("AWS", Collections.singletonList("*")));    // $NON-NLS-1$ // $NON-NLS-2$ // $NON-NLS-3$
                policyStatement.put("Action", publicActions);    // $NON-NLS-1$
                policyStatement.put("Resource", Collections.singletonList("arn:aws:s3:::" + bucket + "/*"));    // $NON-NLS-1$ // $NON-NLS-2$ // $NON-NLS-3$
                break;
            case AUTHENTICATED_READ:
            case AUTHENTICATED_READ_WRITE:
                Set<String> authActions = (access == MinioAccessType.AUTHENTICATED_READ) ? Set.of("s3:GetObject") : Set.of("s3:GetObject", "s3:PutObject", "s3:DeleteObject");    // $NON-NLS-1$ // $NON-NLS-2$ // $NON-NLS-3$ // $NON-NLS-4$
                policyStatement.put("Effect", "Allow");    // $NON-NLS-1$ // $NON-NLS-2$
                policyStatement.put("Principal", Collections.singletonMap("AWS", Collections.singletonList("*")));    // $NON-NLS-1$ // $NON-NLS-2$ // $NON-NLS-3$
                policyStatement.put("Action", authActions);    // $NON-NLS-1$ // $NON-NLS-2$
                policyStatement.put("Resource", Collections.singletonList("arn:aws:s3:::" + bucket + "/*"));    // $NON-NLS-1$ // $NON-NLS-2$ // $NON-NLS-3$
                policyStatement.put("Condition", Collections.singletonMap("StringEquals", Collections.singletonMap("s3:ExistingObjectTag/Authentication", "required")));    // $NON-NLS-1$ // $NON-NLS-2$ // $NON-NLS-3$ // $NON-NLS-4$
                break;
            default:
                break;
        }
        if (MapPlainWraps.isEmpty(policyStatement)) {
            return;
        }
        readonlyPolicy.put("Statement", Collections.singletonList(policyStatement));    // $NON-NLS-1$
        String readonlyJson = JsonParserWraps.toJsonString(readonlyPolicy);
        if (StringUtils.isBlank(readonlyJson)) {
            return;
        }
        SetBucketPolicyArgs policyArgs = SetBucketPolicyArgs.builder().bucket(bucket).config(readonlyJson).build();
        client.setBucketPolicy(policyArgs);
    }
}
