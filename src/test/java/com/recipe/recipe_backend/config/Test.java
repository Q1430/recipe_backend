package com.recipe.recipe_backend.config; // 你的包名

import io.minio.MinioClient;
import io.minio.messages.Bucket;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

@SpringBootTest
class MinioConnectionTest {

    @Autowired
    private MinioClient minioClient;

    @Test
    void testMinioConnect() {
        try {
            System.out.println("⏳ 正在尝试连接 MinIO...");

            // 尝试获取所有的存储桶列表
            List<Bucket> bucketList = minioClient.listBuckets();

            System.out.println("✅ MinIO 连接成功！");
            System.out.println("📦 当前拥有的存储桶数量: " + bucketList.size());

            // 打印出每个桶的名字
            for (Bucket bucket : bucketList) {
                System.out.println("   - " + bucket.name());
            }

        } catch (Exception e) {
            System.err.println("❌ MinIO 连接失败！原因如下：");
            e.printStackTrace();
        }
    }
}