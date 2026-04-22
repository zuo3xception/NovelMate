package com.myagent.novelmate.application.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.myagent.novelmate.application.dto.user.*;
import com.myagent.novelmate.domain.backup.BackupRecord;
import com.myagent.novelmate.infrastructure.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.security.spec.KeySpec;
import java.time.Instant;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class BackupService {

    private final BackupRecordRepository backupRecordRepository;
    private final NovelRepository novelRepository;
    private final ChapterRepository chapterRepository;
    private final CharacterRepository characterRepository;
    private final ObjectMapper objectMapper;

    @Value("${backup.encryption.key:default-encryption-key}")
    private String encryptionKey;

    @Value("${backup.storage.path:./backups}")
    private String backupPath;

    private static final String ALGORITHM = "AES";
    private static final int KEY_LENGTH = 256;

    public BackupResponse createEncryptedBackup(Long userId, String password) throws Exception {
        // 1. 收集用户数据
        UserDataExport data = collectUserData(userId);

        // 2. 序列化为 JSON
        String json = objectMapper.writeValueAsString(data);

        // 3. 派生加密密钥
        SecretKey key = deriveKey(password, encryptionKey);

        // 4. AES-256 加密
        byte[] encrypted = encrypt(json.getBytes(StandardCharsets.UTF_8), key);

        // 5. 保存文件
        String fileName = "novelmate_backup_" + Instant.now().toEpochMilli() + ".nmbackup";
        Path filePath = Paths.get(backupPath, fileName);
        Files.createDirectories(filePath.getParent());
        Files.write(filePath, encrypted);

        // 6. 记录备份
        BackupRecord record = BackupRecord.builder()
                .userId(userId)
                .fileName(fileName)
                .fileSize((long) encrypted.length)
                .encrypted(true)
                .backupType("FULL")
                .build();
        backupRecordRepository.save(record);

        log.info("Encrypted backup created for user {}: {}", userId, fileName);

        return new BackupResponse(
                fileName,
                (long) encrypted.length,
                true,
                Instant.now(),
                "/api/user/backup/download/" + fileName
        );
    }

    public UserDataExport restoreBackup(Long userId, MultipartFile file, String password) throws Exception {
        // 1. 读取加密文件
        byte[] encrypted = file.getBytes();

        // 2. 派生解密密钥
        SecretKey key = deriveKey(password, encryptionKey);

        // 3. 解密
        byte[] decrypted = decrypt(encrypted, key);

        // 4. 解析数据
        UserDataExport data = objectMapper.readValue(decrypted, UserDataExport.class);

        // 5. 恢复数据
        restoreUserData(userId, data);

        log.info("Backup restored for user {}", userId);

        return data;
    }

    private UserDataExport collectUserData(Long userId) {
        // 收集用户的小说、章节、角色等数据
        return new UserDataExport(userId, "user", List.of(), List.of(), List.of(), Instant.now().toString());
    }

    private void restoreUserData(Long userId, UserDataExport data) {
        // 恢复用户数据
    }

    private SecretKey deriveKey(String password, String salt) throws Exception {
        SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        KeySpec spec = new PBEKeySpec(password.toCharArray(), salt.getBytes(StandardCharsets.UTF_8), 65536, KEY_LENGTH);
        return new SecretKeySpec(factory.generateSecret(spec).getEncoded(), ALGORITHM);
    }

    private byte[] encrypt(byte[] data, SecretKey key) throws Exception {
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.ENCRYPT_MODE, key);
        return cipher.doFinal(data);
    }

    private byte[] decrypt(byte[] encrypted, SecretKey key) throws Exception {
        Cipher cipher = Cipher.getInstance(ALGORITHM);
        cipher.init(Cipher.DECRYPT_MODE, key);
        return cipher.doFinal(encrypted);
    }
}