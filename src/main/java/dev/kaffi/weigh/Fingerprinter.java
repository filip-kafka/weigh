package dev.kaffi.weigh;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.DigestInputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

public class Fingerprinter {
    public static FileFingerprint fingerprint(Path path, long size) {
        MessageDigest digest;
        try {
            digest = MessageDigest.getInstance("SHA-256");
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 is always available", e);
        }

        try (InputStream in = Files.newInputStream(path);
             DigestInputStream din = new DigestInputStream(in, digest)) {
            byte[] buffer = new byte[8196];
            while(din.read(buffer) != -1) {
                // reading updates the digest
            }
        } catch (IOException e) {
            throw new WeighException("Could not hash: " + path, e);
        }

        return new FileFingerprint(size, HexFormat.of().formatHex(digest.digest()));
    }
}
