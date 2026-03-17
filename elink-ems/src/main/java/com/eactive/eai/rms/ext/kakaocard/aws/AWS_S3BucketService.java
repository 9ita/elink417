package com.eactive.eai.rms.ext.kakaocard.aws;

import com.eactive.eai.rms.common.vo.GridResponse;
import org.apache.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.ResponseBytes;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.*;
import software.amazon.awssdk.core.ResponseInputStream;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AWS_S3BucketService {

    protected final Logger logger = Logger.getLogger(getClass());

    @Autowired
    private S3Client s3Client;

    public GridResponse<Map<String, Object>> bucketFileList(String bucketName, String prefix) {

        GridResponse<Map<String, Object>> result = new GridResponse<>();
        List<Map<String, Object>> resultContent = new ArrayList<>();

        try {

            ListObjectsV2Request listObjectsReqManual = ListObjectsV2Request.builder()
                    .bucket(bucketName)
                    .maxKeys(1000)
                    .prefix(prefix)
                    .build();

            boolean done = false;
            while (!done) {
                ListObjectsV2Response listObjResponse = s3Client.listObjectsV2(listObjectsReqManual);

                for (S3Object content : listObjResponse.contents()) {
                    Map<String, Object> row = new HashMap<>();
                    row.put("eTag", content.eTag());
                    row.put("key", content.key());
                    row.put("size", content.size());
                    row.put("storageClassAsString", content.storageClassAsString());
                    row.put("lastModifiedLong", content.lastModified().toEpochMilli());
                    resultContent.add(row);
                }

                if (listObjResponse.nextContinuationToken() == null) {
                    done = true;
                }

                listObjectsReqManual = ListObjectsV2Request.builder()
                        .bucket(bucketName)
                        .continuationToken(listObjResponse.nextContinuationToken())
                        .build();
            }

        } catch (Exception e) {
            logger.error(e);
            throw new RuntimeException(e);
        }

        result.setTotal(resultContent.size());
        result.setRecords(resultContent.size());
        result.setRows(resultContent);

        return result;
    }

    public ResponseInputStream<GetObjectResponse> getFileStream(String bucketName, String objectKey) {
        GetObjectRequest getObjectRequest = GetObjectRequest.builder().bucket(bucketName).key(objectKey).build();
        ResponseInputStream<GetObjectResponse> resStream = s3Client.getObject(getObjectRequest);
        return resStream;
    }

    public String getFileAuth(String bucketName, String objectKey) {
        GetObjectAclRequest getObjectAclRequest = GetObjectAclRequest.builder()
                .bucket(bucketName)
                .key(objectKey)
                .build();

        GetObjectAclResponse getObjectAclResponse = s3Client.getObjectAcl(getObjectAclRequest);
        List<Grant> grants = getObjectAclResponse.grants();

        StringBuilder sb = new StringBuilder();

        grants.forEach(grant -> {
            sb.append("Grantee: ").append(grant.grantee().toString());
            sb.append(System.lineSeparator());
            sb.append("Permission: ").append(grant.permission().toString());
            sb.append(System.lineSeparator());
        });

        return sb.toString();
    }
}
