package com.resumebuilder.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.io.*;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * MinIO / S3 兼容对象存储服务（零外部依赖）。
 * 
 * <p>直接使用 Java 11+ HttpClient 实现 S3 协议：
 * <ul>
 *   <li>PUT   → 上传文件</li>
 *   <li>HEAD  → 检查 Bucket 是否存在</li>
 *   <li>DELETE → 删除文件</li>
 *   <li>GET (Presigned) → 生成预签名访问 URL</li>
 * </ul>
 * 
 * <p>存储路径：resumes/{userId}/{resumeId}/original.pdf
 * <p>预签名有效期：30 分钟
 * 
 * <p>MinIO 启动命令（Docker）：
 * <pre>docker run -d -p 9000:9000 -p 9001:9001 --name minio \
 *   -e MINIO_ROOT_USER=minioadmin \
 *   -e MINIO_ROOT_PASSWORD=minioadmin \
 *   minio/minio server /data --console-address ":9001"</pre>
 * 
 * @author Lion
 * @since V2.0
 */
@Slf4j
@Service
public class FileStorageService {

    /** MinIO 服务器地址（不含路径，如 http://localhost:9000） */
    private final String endpoint;
    private final String accessKey;
    private final String secretKey;
    private final String bucketName;
    private final HttpClient httpClient;

    public FileStorageService(
            @Value("${minio.endpoint}") String endpoint,
            @Value("${minio.access-key}") String accessKey,
            @Value("${minio.secret-key}") String secretKey,
            @Value("${minio.bucket-name}") String bucketName) {
        // 去掉末尾斜杠
        this.endpoint = endpoint.replaceAll("/+$", "");
        this.accessKey = accessKey;
        this.secretKey = secretKey;
        this.bucketName = bucketName;
        this.httpClient = HttpClient.newHttpClient();
        log.info("[FileStorage] 初始化完成，endpoint={}, bucket={}", this.endpoint, this.bucketName);
    }

    // ================================================================
    // 公共 API（业务层调用）
    // ================================================================

    /**
     * 上传简历 PDF 到 MinIO。
     *
     * @param file     MultipartFile
     * @param userId   用户ID（路径隔离）
     * @param resumeId 简历ID
     * @return MinIO 对象路径
     */
    public String uploadResumePdf(MultipartFile file, Long userId, Long resumeId) {
        String objectName = buildObjectName(userId, resumeId, "original.pdf");
        ensureBucketExists();
        uploadObject(objectName, file);
        log.info("[FileStorage] 上传成功: {}, size={}", objectName, file.getSize());
        return objectName;
    }

    /**
     * 生成预签名预览 URL（30分钟有效期）。
     * 浏览器直接打开可内嵌预览 PDF。
     */
    public String generatePreviewUrl(String objectName) {
        return buildPresignedUrl(objectName, 30);
    }

    /**
     * 生成预签名下载 URL（30分钟有效期）。
     * 浏览器打开触发下载（中文文件名自动编码）。
     */
    public String generateDownloadUrl(String objectName, String fileName) {
        String url = buildPresignedUrl(objectName, 30);
        try {
            String encoded = URLEncoder.encode(fileName, StandardCharsets.UTF_8)
                    .replace("+", "%20");
            // 追加 Content-Disposition 响应头，告诉浏览器触发下载
            return url + "&response-content-disposition=attachment%3B%20filename%3D%22" + encoded + "%22";
        } catch (Exception e) {
            log.warn("[FileStorage] 文件名编码失败: {}", e.getMessage());
            return url;
        }
    }

    /**
     * 删除简历 PDF 文件。
     * 失败时不抛异常（文件可能不存在）。
     */
    public void deleteResumePdf(Long userId, Long resumeId) {
        String objectName = buildObjectName(userId, resumeId, "original.pdf");
        deleteObject(objectName);
    }

    /**
     * 构建 MinIO 对象路径。
     * 格式：resumes/{userId}/{resumeId}/{filename}
     */
    public String buildObjectName(Long userId, Long resumeId, String filename) {
        return String.format("resumes/%d/%d/%s", userId, resumeId, filename);
    }

    // ================================================================
    // 私有方法：S3 协议实现
    // ================================================================

    /**
     * HEAD /{bucket} — 检查 Bucket 是否存在，不存在则创建。
     */
    private void ensureBucketExists() {
        try {
            int status = s3Request("HEAD", "/" + bucketName, null, 0, null);
            if (status == 404) {
                int createStatus = s3Request("PUT", "/" + bucketName, null, 0, null);
                if (createStatus != 200 && createStatus != 409) {
                    throw new RuntimeException("创建 Bucket 失败，HTTP " + createStatus);
                }
                log.info("[FileStorage] 创建 Bucket 成功: {}", bucketName);
            } else if (status != 200) {
                log.warn("[FileStorage] Bucket HEAD 返回异常: {}", status);
            }
        } catch (Exception e) {
            log.error("[FileStorage] Bucket 初始化失败: {}", e.getMessage());
            throw new RuntimeException("MinIO Bucket 初始化失败: " + e.getMessage(), e);
        }
    }

    /**
     * PUT /{bucket}/{object} — 上传文件。
     */
    private void uploadObject(String objectName, MultipartFile file) {
        String path = "/" + bucketName + "/" + objectName;
        try {
            int status = s3Request("PUT", path, file.getInputStream(),
                    file.getSize(), "application/pdf");
            if (status != 200) {
                throw new RuntimeException("上传文件失败，HTTP " + status);
            }
        } catch (IOException e) {
            throw new RuntimeException("文件上传IO异常: " + e.getMessage(), e);
        }
    }

    /**
     * DELETE /{bucket}/{object} — 删除文件。
     */
    private void deleteObject(String objectName) {
        String path = "/" + bucketName + "/" + objectName;
        try {
            int status = s3Request("DELETE", path, null, 0, null);
            if (status != 204 && status != 404) {
                log.warn("[FileStorage] 删除文件返回 {}: {}", status, objectName);
            } else {
                log.info("[FileStorage] 删除文件成功: {}", objectName);
            }
        } catch (IOException e) {
            log.warn("[FileStorage] 删除文件失败（忽略）: {}, error={}", objectName, e.getMessage());
        }
    }

    // ================================================================
    // 预签名 URL 实现（AWS Signature V4）
    // ================================================================

    /**
     * 构建预签名 URL（AWS Signature V4 签名）。
     * 
     * <p>MinIO 完全兼容 AWS S3 API，签名算法相同。
     * 生成的 URL 可直接通过浏览器访问，无需额外认证。
     */
    private String buildPresignedUrl(String objectName, int expiryMinutes) {
        try {
            String region = "us-east-1";
            String host = endpoint.replace("https://", "").replace("http://", "");
            String uriPath = "/" + bucketName + "/" + objectName;

            SimpleDateFormat isoFormat = new SimpleDateFormat("yyyyMMdd'T'HHmmss'Z'");
            isoFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
            String amzDate = isoFormat.format(new Date());
            String dateStamp = amzDate.substring(0, 8);

            // 构造查询参数
            Map<String, String> signedQuery = new TreeMap<>();
            signedQuery.put("X-Amz-Algorithm", "AWS4-HMAC-SHA256");
            signedQuery.put("X-Amz-Credential", accessKey + "/" + dateStamp + "/" + region + "/s3/aws4_request");
            signedQuery.put("X-Amz-Date", amzDate);
            signedQuery.put("X-Amz-Expires", String.valueOf(expiryMinutes * 60));
            signedQuery.put("X-Amz-SignedHeaders", "host");

            // ========== 步骤1：规范请求字符串 ==========
            StringBuilder canonicalUri = new StringBuilder("/").append(bucketName).append("/").append(objectName);
            StringBuilder canonicalQuerystr = new StringBuilder();
            for (Map.Entry<String, String> e : signedQuery.entrySet()) {
                if (canonicalQuerystr.length() > 0) canonicalQuerystr.append("&");
                canonicalQuerystr.append(e.getKey()).append("=").append(e.getValue());
            }

            // ========== 步骤2：计算签名 ==========
            String signedHeaders = "host";
            String payloadHash = "UNSIGNED-PAYLOAD";

            String canonicalHeaders = "host:" + host + "\n";
            String canonicalRequest = "GET\n" + canonicalUri + "\n" + canonicalQuerystr + "\n" +
                    canonicalHeaders + "\n" + signedHeaders + "\n" + payloadHash;
            String algorithm = "AWS4-HMAC-SHA256";
            String credentialScope = dateStamp + "/" + region + "/s3/aws4_request";
            String stringToSign = algorithm + "\n" + amzDate + "\n" + credentialScope + "\n" + sha256(canonicalRequest);

            // 签名密钥链：AWS4 + secretKey → date → region → service → signing key
            byte[] kSecret = ("AWS4" + secretKey).getBytes(StandardCharsets.UTF_8);
            byte[] kDate = hmacSha256(kSecret, dateStamp);
            byte[] kRegion = hmacSha256(kDate, region);
            byte[] kService = hmacSha256(kRegion, "s3");
            byte[] kSigning = hmacSha256(kService, "aws4_request");
            String signature = bytesToHex(hmacSha256(kSigning, stringToSign));

            // ========== 步骤3：组装最终 URL ==========
            StringBuilder url = new StringBuilder(endpoint)
                    .append(canonicalUri)
                    .append("?")
                    .append(canonicalQuerystr)
                    .append("&X-Amz-Signature=")
                    .append(signature);

            return url.toString();

        } catch (Exception e) {
            log.error("[FileStorage] 生成预签名URL失败: {}", e.getMessage(), e);
            throw new RuntimeException("生成访问链接失败: " + e.getMessage(), e);
        }
    }

    // ================================================================
    // S3 请求（PUT / DELETE / HEAD）
    // ================================================================

    /**
     * 发送经过 AWS Signature V4 签名的 S3 请求。
     *
     * @param method       HTTP 方法
     * @param path         请求路径（不含 host，如 /mybucket/myfile.pdf）
     * @param data         请求体（PUT 时），PUT/DELETE/HEAD 传 null
     * @param contentLength 内容长度（PUT 时）
     * @param contentType   Content-Type（PUT 时）
     * @return HTTP 状态码
     */
    private int s3Request(String method, String path,
                         InputStream data, long contentLength,
                         String contentType) throws IOException {

        String host = endpoint.replace("https://", "").replace("http://", "");

        SimpleDateFormat isoFormat = new SimpleDateFormat("yyyyMMdd'T'HHmmss'Z'");
        isoFormat.setTimeZone(TimeZone.getTimeZone("UTC"));
        String amzDate = isoFormat.format(new Date());
        String dateStamp = amzDate.substring(0, 8);
        String region = "us-east-1";

        // ========== 计算签名 ==========
        // 先将 InputStream 读入内存（签名需要先计算 payload hash）
        byte[] bodyBytes = null;
        InputStream bodyForRequest = null;
        String payloadHash;

        if (data != null) {
            bodyBytes = data.readAllBytes();
            payloadHash = sha256(new String(bodyBytes, StandardCharsets.UTF_8));
            bodyForRequest = new ByteArrayInputStream(bodyBytes);
        } else {
            payloadHash = sha256("");
        }

        final InputStream requestBody = bodyForRequest;

        String signedHeaders = "content-type;host;x-amz-content-sha256;x-amz-date";
        String canonicalHeaders = (
                "content-type:" + (contentType != null ? contentType : "") + "\n" +
                "host:" + host + "\n" +
                "x-amz-content-sha256:" + payloadHash + "\n" +
                "x-amz-date:" + amzDate + "\n"
        );

        String canonicalRequest = method + "\n" +
                path + "\n" +
                "\n" +
                canonicalHeaders + "\n" +
                signedHeaders + "\n" +
                payloadHash;

        String algorithm = "AWS4-HMAC-SHA256";
        String credentialScope = dateStamp + "/" + region + "/s3/aws4_request";
        String stringToSign = algorithm + "\n" + amzDate + "\n" + credentialScope + "\n" + sha256(canonicalRequest);

        byte[] kSecret = ("AWS4" + secretKey).getBytes(StandardCharsets.UTF_8);
        byte[] kDate = hmacSha256(kSecret, dateStamp);
        byte[] kRegion = hmacSha256(kDate, region);
        byte[] kService = hmacSha256(kRegion, "s3");
        byte[] kSigning = hmacSha256(kService, "aws4_request");
        String signature = bytesToHex(hmacSha256(kSigning, stringToSign));

        String authorization = algorithm + " " +
                "Credential=" + accessKey + "/" + credentialScope + ", " +
                "SignedHeaders=" + signedHeaders + ", " +
                "Signature=" + signature;

        // ========== 发送请求 ==========
        URI uri = URI.create(endpoint + path);
        HttpRequest.Builder reqBuilder = HttpRequest.newBuilder()
                .uri(uri)
                .header("Host", host)
                .header("x-amz-date", amzDate)
                .header("x-amz-content-sha256", payloadHash)
                .header("Authorization", authorization);

        if (method.equals("PUT") || method.equals("POST")) {
            reqBuilder.method(method, HttpRequest.BodyPublishers.ofByteArray(
                    bodyBytes != null ? bodyBytes : new byte[0]));
        } else {
            reqBuilder.method(method, HttpRequest.BodyPublishers.noBody());
        }

        if (contentType != null) reqBuilder.header("Content-Type", contentType);
        if (contentLength > 0) reqBuilder.header("Content-Length", String.valueOf(contentLength));

        try {
            HttpResponse<Void> response = httpClient.send(reqBuilder.build(),
                    HttpResponse.BodyHandlers.discarding());
            return response.statusCode();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IOException("请求被中断", e);
        }
    }

    // ================================================================
    // 签名工具
    // ================================================================

    private static String sha256(String data) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(data.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(hash);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static byte[] hmacSha256(byte[] key, String data) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(key, "HmacSHA256"));
            return mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) sb.append(String.format("%02x", b));
        return sb.toString();
    }
}
