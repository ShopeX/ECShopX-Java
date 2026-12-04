package cn.shopex.ecshopx.mcp.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;

import java.time.Duration;

@Data
@ConfigurationProperties(prefix = "ecx.mcp")
public class McpProperties {

	private String apiBaseUrl = "http://127.0.0.1:8080";

	private String mcpPath = "/api/mcp";

	private String publicBaseUrl = "";

	private Duration connectTimeout = Duration.ofSeconds(5);

	private Duration readTimeout = Duration.ofSeconds(30);

	private int couponGrantMaxRecipients = 50;

	private Dcr dcr = new Dcr();

	private User user = new User();

	@Data
	public static class User {

		private String path = "/api/mcp-user";

		private String extPath = "/api/mcp-user-ext";

		private String authorizeUrl = "";

		/**
		 * Tenant id passed to H5 member login ({@code company_id} query).
		 * Local demo H5 ({@code h5-ecshopx-java.shopex123.com}) uses {@code 38}.
		 */
		private long companyId = 38L;
	}

	@Data
	public static class Dcr {

		private int rateLimitPerMinute = 30;

		private boolean trustForwardedHeaders = false;
	}
}