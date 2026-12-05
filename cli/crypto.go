package main

import (
	"crypto/aes"
	"crypto/cipher"
	"encoding/hex"
	"fmt"
	"os"
	"strings"
)

const (
	encFormatVersion byte = 0x01
	gcmIVLength           = 12
	gcmTagLength          = 16
)

// decryptConfig decrypts an AES-256-GCM encrypted config blob.
// Format: [version(1)][iv(12)][ciphertext+tag(variable)]
func decryptConfig(data []byte) (string, error) {
	keyHex := strings.TrimSpace(os.Getenv("SLIPNET_CONFIG_KEY"))
	if keyHex == "" {
		return "", fmt.Errorf("set SLIPNET_CONFIG_KEY at runtime to import encrypted configs")
	}
	if len(keyHex) != 64 {
		return "", fmt.Errorf("SLIPNET_CONFIG_KEY must contain 64 hex digits")
	}
	key, err := hex.DecodeString(keyHex)
	if err != nil {
		return "", fmt.Errorf("SLIPNET_CONFIG_KEY must contain 64 hex digits")
	}
	defer clear(key)

	if len(data) == 0 || data[0] != encFormatVersion {
		return "", fmt.Errorf("unsupported encrypted format version")
	}

	minLength := 1 + gcmIVLength + gcmTagLength
	if len(data) < minLength {
		return "", fmt.Errorf("encrypted data too short")
	}

	iv := data[1 : 1+gcmIVLength]
	ciphertext := data[1+gcmIVLength:]

	block, err := aes.NewCipher(key)
	if err != nil {
		return "", fmt.Errorf("failed to create cipher: %v", err)
	}

	gcm, err := cipher.NewGCM(block)
	if err != nil {
		return "", fmt.Errorf("failed to create GCM: %v", err)
	}

	plaintext, err := gcm.Open(nil, iv, ciphertext, nil)
	if err != nil {
		return "", fmt.Errorf("decryption failed (wrong key or corrupted data)")
	}

	return string(plaintext), nil
}
