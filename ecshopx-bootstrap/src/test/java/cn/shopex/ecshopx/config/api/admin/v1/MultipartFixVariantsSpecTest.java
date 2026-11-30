package cn.shopex.ecshopx.config.api.admin.v1;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import cn.shopex.ecshopx.bootstrap.config.OpenApiConfig;
import cn.shopex.ecshopx.common.web.FlexibleBody;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceTransactionManagerAutoConfiguration;
import org.springframework.boot.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.autoconfigure.security.servlet.UserDetailsServiceAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/** 独立样例：在真实 springdoc 全管线里对比 multipart + @FlexibleBody 的修复变体。 */
@SpringBootTest(
		classes = MultipartFixVariantsSpecTest.MiniConfig.class,
		webEnvironment = SpringBootTest.WebEnvironment.MOCK,
		properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class MultipartFixVariantsSpecTest {

	@Configuration
	@EnableAutoConfiguration(
			exclude = {
				DataSourceAutoConfiguration.class,
				DataSourceTransactionManagerAutoConfiguration.class,
				HibernateJpaAutoConfiguration.class,
				SecurityAutoConfiguration.class,
				UserDetailsServiceAutoConfiguration.class
			})
	@Import(OpenApiConfig.class)
	static class MiniConfig {
		@Bean
		SampleMultipartController sampleMultipartController() {
			return new SampleMultipartController();
		}
	}

	@Autowired MockMvc mockMvc;

	@Test
	void printVariants() throws Exception {
		String json =
				mockMvc
						.perform(get("/v3/api-docs/admin"))
						.andExpect(status().isOk())
						.andReturn()
						.getResponse()
						.getContentAsString();
		JsonNode root = new ObjectMapper().readTree(json);
		for (String path : new String[] {"/v0", "/v1", "/v2", "/v3", "/v4", "/v5", "/v6", "/v7", "/v8"}) {
			JsonNode op = root.path("paths").path("/api/v1/sample" + path).path("post");
			JsonNode content = op.path("requestBody").path("content");
			System.out.println("=== variant " + path + " ===");
			content.fieldNames().forEachRemaining(mt -> {
				JsonNode media = content.path(mt);
				System.out.println("  mediaType=" + mt + " schema=" + media.path("schema").toString());
			});
		}
	}
}

@RestController
@RequestMapping("/api/v1/sample")
class SampleMultipartController {

	@Schema(name = "SampleJsonBody")
	static class JsonBodyDoc {
		@Schema(description = "名称")
		public String name;

		@Schema(description = "地区")
		public String area;
	}

	@Schema(name = "SampleFullBody")
	static class FullDoc {
		@Schema(description = "名称")
		public String name;

		@Schema(description = "地区")
		public String area;

		@Schema(description = "附件", type = "string", format = "binary")
		public String attach_file;

		@Schema(description = "确认函", type = "string", format = "binary")
		public String confirm_letter_file;
	}

	// V0 原始：application/json 桥梁 + @RequestPart 带 @Parameter（复现 bug）
	@PostMapping("/v0")
	public void v0(
			@RequestBody(content = @Content(mediaType = "application/json", schema = @Schema(implementation = JsonBodyDoc.class)))
					@FlexibleBody Map<String, Object> body,
			@Parameter(schema = @Schema(type = "string", format = "binary")) @RequestPart("attach_file") MultipartFile a,
			@Parameter(schema = @Schema(type = "string", format = "binary")) @RequestPart("confirm_letter_file") MultipartFile c) {}

	// V1：multipart 桥梁 + 全量 schema + @RequestPart @Parameter(hidden=true)
	@PostMapping("/v1")
	public void v1(
			@RequestBody(content = @Content(mediaType = "multipart/form-data", schema = @Schema(implementation = FullDoc.class)))
					@FlexibleBody Map<String, Object> body,
			@Parameter(hidden = true) @RequestPart("attach_file") MultipartFile a,
			@Parameter(hidden = true) @RequestPart("confirm_letter_file") MultipartFile c) {}

	// V2：multipart 桥梁 + 全量 schema + @RequestPart 无注解
	@PostMapping("/v2")
	public void v2(
			@RequestBody(content = @Content(mediaType = "multipart/form-data", schema = @Schema(implementation = FullDoc.class)))
					@FlexibleBody Map<String, Object> body,
			@RequestPart("attach_file") MultipartFile a,
			@RequestPart("confirm_letter_file") MultipartFile c) {}

	// V3：application/json 桥梁 + @RequestPart @Parameter(hidden=true)
	@PostMapping("/v3")
	public void v3(
			@RequestBody(content = @Content(mediaType = "application/json", schema = @Schema(implementation = JsonBodyDoc.class)))
					@FlexibleBody Map<String, Object> body,
			@Parameter(hidden = true) @RequestPart("attach_file") MultipartFile a,
			@Parameter(hidden = true) @RequestPart("confirm_letter_file") MultipartFile c) {}

	// V4：操作级 requestBody(multipart 全量) + Map 与 parts 都 hidden
	@Operation(requestBody = @RequestBody(content = @Content(mediaType = "multipart/form-data", schema = @Schema(implementation = FullDoc.class))))
	@PostMapping("/v4")
	public void v4(
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body,
			@Parameter(hidden = true) @RequestPart("attach_file") MultipartFile a,
			@Parameter(hidden = true) @RequestPart("confirm_letter_file") MultipartFile c) {}

	// V5：操作级 requestBody(multipart 全量) + Map hidden + parts 不 hidden
	@Operation(requestBody = @RequestBody(content = @Content(mediaType = "multipart/form-data", schema = @Schema(implementation = FullDoc.class))))
	@PostMapping("/v5")
	public void v5(
			@Parameter(hidden = true) @FlexibleBody Map<String, Object> body,
			@RequestPart("attach_file") MultipartFile a,
			@RequestPart("confirm_letter_file") MultipartFile c) {}

	// V6：操作级 requestBody(multipart 全量) + 都不 hidden
	@Operation(requestBody = @RequestBody(content = @Content(mediaType = "multipart/form-data", schema = @Schema(implementation = FullDoc.class))))
	@PostMapping("/v6")
	public void v6(
			@FlexibleBody Map<String, Object> body,
			@RequestPart("attach_file") MultipartFile a,
			@RequestPart("confirm_letter_file") MultipartFile c) {}

	// V7：纯 JSON @FlexibleBody（无 @RequestPart）+ 参数级 swagger @RequestBody
	@PostMapping("/v7")
	public void v7(
			@RequestBody(content = @Content(mediaType = "application/json", schema = @Schema(implementation = JsonBodyDoc.class)))
					@FlexibleBody Map<String, Object> body) {}

	// V8：纯 JSON @FlexibleBody + 操作级 requestBody + Map hidden
	@Operation(requestBody = @RequestBody(content = @Content(mediaType = "application/json", schema = @Schema(implementation = JsonBodyDoc.class))))
	@PostMapping("/v8")
	public void v8(@Parameter(hidden = true) @FlexibleBody Map<String, Object> body) {}
}