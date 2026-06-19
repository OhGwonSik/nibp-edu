package egovframework.common.file.config;

import java.util.Map;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Component
@ConfigurationProperties(prefix = "file")
public class FileConfig {
	private String dir;
	private int defaultMaxFileSizeMb;
	private int defaultMaxFileCount;
	private Map<String, String> extensionGroups;
	private String allowedExtensions;
	private String allowedMimeTypes;
	private Map<String, String> categoryDirectories;
	private FileStorageType storageType = FileStorageType.LOCAL;
	private String tempDir;
	private String publicBaseUrl;
	private SftpProperties sftp = new SftpProperties();

	public String getDir() {
		return dir;
	}

	public void setDir(String dir) {
		this.dir = dir;
	}

	public int getDefaultMaxFileSizeMb() {
		return defaultMaxFileSizeMb;
	}

	public void setDefaultMaxFileSizeMb(int defaultMaxFileSizeMb) {
		this.defaultMaxFileSizeMb = defaultMaxFileSizeMb;
	}

	public int getDefaultMaxFileCount() {
		return defaultMaxFileCount;
	}

	public void setDefaultMaxFileCount(int defaultMaxFileCount) {
		this.defaultMaxFileCount = defaultMaxFileCount;
	}

	public Map<String, String> getExtensionGroups() {
		return extensionGroups;
	}

	public void setExtensionGroups(Map<String, String> extensionGroups) {
		this.extensionGroups = extensionGroups;
	}

	public String getAllowedExtensions() {
		return allowedExtensions;
	}

	public void setAllowedExtensions(String allowedExtensions) {
		this.allowedExtensions = allowedExtensions;
	}

	public String getAllowedMimeTypes() {
		return allowedMimeTypes;
	}

	public void setAllowedMimeTypes(String allowedMimeTypes) {
		this.allowedMimeTypes = allowedMimeTypes;
	}

	public Map<String, String> getCategoryDirectories() {
		return categoryDirectories;
	}

	public void setCategoryDirectories(Map<String, String> categoryDirectories) {
		this.categoryDirectories = categoryDirectories;
	}

	public FileStorageType getStorageType() {
		return storageType;
	}

	public void setStorageType(FileStorageType storageType) {
		this.storageType = storageType;
	}

	public String getTempDir() {
		return tempDir;
	}

	public void setTempDir(String tempDir) {
		this.tempDir = tempDir;
	}

	public String getPublicBaseUrl() {
		return publicBaseUrl;
	}

	public void setPublicBaseUrl(String publicBaseUrl) {
		this.publicBaseUrl = publicBaseUrl;
	}

	public SftpProperties getSftp() {
		return sftp;
	}

	public void setSftp(SftpProperties sftp) {
		this.sftp = sftp;
	}

	public static class SftpProperties {
		private String host;
		private int port = 22;
		private String username;
		private String password;
		private String privateKey;
		private String passphrase;
		private String baseDir;
		private boolean skipHostKeyChecking = true;

		public String getHost() {
			return host;
		}

		public void setHost(String host) {
			this.host = host;
		}

		public int getPort() {
			return port;
		}

		public void setPort(int port) {
			this.port = port;
		}

		public String getUsername() {
			return username;
		}

		public void setUsername(String username) {
			this.username = username;
		}

		public String getPassword() {
			return password;
		}

		public void setPassword(String password) {
			this.password = password;
		}

		public String getPrivateKey() {
			return privateKey;
		}

		public void setPrivateKey(String privateKey) {
			this.privateKey = privateKey;
		}

		public String getPassphrase() {
			return passphrase;
		}

		public void setPassphrase(String passphrase) {
			this.passphrase = passphrase;
		}

		public String getBaseDir() {
			return baseDir;
		}

		public void setBaseDir(String baseDir) {
			this.baseDir = baseDir;
		}

		public boolean isSkipHostKeyChecking() {
			return skipHostKeyChecking;
		}

		public void setSkipHostKeyChecking(boolean skipHostKeyChecking) {
			this.skipHostKeyChecking = skipHostKeyChecking;
		}
	}
}
