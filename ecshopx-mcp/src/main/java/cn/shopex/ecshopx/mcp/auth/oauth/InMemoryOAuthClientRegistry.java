package cn.shopex.ecshopx.mcp.auth.oauth;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

@Component
public class InMemoryOAuthClientRegistry implements OAuthClientRegistry {

	private static final ObjectMapper MAPPER = new ObjectMapper();

	private final ConcurrentMap<String, OAuthClientRegistration> clients = new ConcurrentHashMap<>();

	private final Path storeFile;

	public InMemoryOAuthClientRegistry() {
		this(defaultStoreFile());
	}

	/** Ephemeral registry for unit tests (no disk persistence). */
	static InMemoryOAuthClientRegistry ephemeral() {
		return new InMemoryOAuthClientRegistry(null);
	}

	InMemoryOAuthClientRegistry(Path storeFile) {
		this.storeFile = storeFile;
		loadFromDisk();
	}

	@Override
	public OAuthClientRegistration register(List<String> redirectUris, String clientName,
			String tokenEndpointAuthMethod) {
		return putNew(UUID.randomUUID().toString(), redirectUris, clientName, tokenEndpointAuthMethod);
	}

	@Override
	public OAuthClientRegistration registerWithClientId(
			String clientId,
			List<String> redirectUris,
			String clientName,
			String tokenEndpointAuthMethod) {
		if (!StringUtils.hasText(clientId)) {
			throw new IllegalArgumentException("client_id is required");
		}
		OAuthClientRegistration existing = clients.get(clientId.trim());
		if (existing != null) {
			return existing;
		}
		return putNew(clientId.trim(), redirectUris, clientName, tokenEndpointAuthMethod);
	}

	@Override
	public Optional<OAuthClientRegistration> findByClientId(String clientId) {
		if (!StringUtils.hasText(clientId)) {
			return Optional.empty();
		}
		return Optional.ofNullable(clients.get(clientId.trim()));
	}

	private OAuthClientRegistration putNew(
			String clientId,
			List<String> redirectUris,
			String clientName,
			String tokenEndpointAuthMethod) {
		List<String> validated = RedirectUriPolicy.validateAll(redirectUris);
		String authMethod = (tokenEndpointAuthMethod == null || tokenEndpointAuthMethod.isBlank())
				? "none"
				: tokenEndpointAuthMethod;
		long issuedAt = System.currentTimeMillis() / 1000L;
		OAuthClientRegistration registration = new OAuthClientRegistration(
				clientId, validated, clientName, authMethod, issuedAt);
		clients.put(clientId, registration);
		persist();
		return registration;
	}

	private void loadFromDisk() {
		if (storeFile == null || !Files.isRegularFile(storeFile)) {
			return;
		}
		try {
			List<StoredClient> stored = MAPPER.readValue(storeFile.toFile(), new TypeReference<>() {
			});
			for (StoredClient row : stored) {
				if (row == null || !StringUtils.hasText(row.clientId) || row.redirectUris == null) {
					continue;
				}
				clients.put(row.clientId, new OAuthClientRegistration(
						row.clientId,
						List.copyOf(row.redirectUris),
						row.clientName,
						row.tokenEndpointAuthMethod == null ? "none" : row.tokenEndpointAuthMethod,
						row.clientIdIssuedAt));
			}
		}
		catch (IOException ignored) {
			// Keep empty registry if the store is unreadable.
		}
	}

	private void persist() {
		if (storeFile == null) {
			return;
		}
		try {
			Files.createDirectories(storeFile.getParent());
			List<StoredClient> rows = new ArrayList<>(clients.size());
			for (OAuthClientRegistration registration : clients.values()) {
				StoredClient row = new StoredClient();
				row.clientId = registration.clientId();
				row.redirectUris = registration.redirectUris();
				row.clientName = registration.clientName();
				row.tokenEndpointAuthMethod = registration.tokenEndpointAuthMethod();
				row.clientIdIssuedAt = registration.clientIdIssuedAt();
				rows.add(row);
			}
			Path tmp = storeFile.resolveSibling(storeFile.getFileName() + ".tmp");
			MAPPER.writerWithDefaultPrettyPrinter().writeValue(tmp.toFile(), rows);
			try {
				Files.move(tmp, storeFile, java.nio.file.StandardCopyOption.REPLACE_EXISTING,
						java.nio.file.StandardCopyOption.ATOMIC_MOVE);
			}
			catch (IOException ex) {
				Files.move(tmp, storeFile, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
			}
		}
		catch (IOException ignored) {
			// Authorization still works in-memory for this process.
		}
	}

	private static Path defaultStoreFile() {
		return Path.of(System.getProperty("user.home"), ".ecshopx", "mcp-oauth-clients.json");
	}

	private static final class StoredClient {
		public String clientId;
		public List<String> redirectUris;
		public String clientName;
		public String tokenEndpointAuthMethod;
		public long clientIdIssuedAt;
	}
}
