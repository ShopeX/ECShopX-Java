package cn.shopex.ecshopx.espier.storage;

import static org.junit.jupiter.api.Assertions.*;

import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

class FileStorageServiceTest {

	@Nested
	@DisplayName("Local Driver 测试")
	class LocalDriverTest {

		@TempDir
		Path tempDir;

		private FileStorageService service;

		@BeforeEach
		void setUp() {
			StorageProperties props = new StorageProperties();
			props.setDriver("local");
			props.setProjectName("test-project");
			StorageProperties.Local local = new StorageProperties.Local();
			local.setRoot(tempDir.toString());
			local.setUrl("http://localhost:18080/storage");
			props.setLocal(local);

			StorageFactory factory = new StorageFactory(props);
			service = new FileStorageService(factory, new org.springframework.context.support.StaticMessageSource());
		}

		@Test
		@DisplayName("getUploadToken 返回 local 驱动信息")
		void testGetUploadToken() {
			Map<String, Object> result = service.getUploadToken("image", 1L, "item", "test.png");
			assertEquals("local", result.get("driver"));
			@SuppressWarnings("unchecked")
			Map<String, Object> token = (Map<String, Object>) result.get("token");
			assertNotNull(token.get("domain"));
			assertNotNull(token.get("key"));
			String key = (String) token.get("key");
			assertTrue(key.startsWith("test-project/image/1/"), "key 应以 project/image/companyId/ 开头");
			assertTrue(key.contains("/item/"), "key 应包含 group");
			assertFalse(key.contains("test.png"), "对象键不得包含用户文件名");
			assertStorageKeyLeafIsDigestPlusUuid(key);
		}

		@Test
		@DisplayName("upload 字节数组成功写入本地文件系统")
		void testUploadBytes() {
			byte[] content = "hello storage".getBytes(StandardCharsets.UTF_8);
			Map<String, Object> result = service.upload("file", 1L, null, "readme.txt", content);
			assertEquals("local", result.get("driver"));

			@SuppressWarnings("unchecked")
			Map<String, Object> token = (Map<String, Object>) result.get("token");
			String key = (String) token.get("key");
			assertNotNull(key);

			Path written = tempDir.resolve(key);
			assertTrue(Files.exists(written), "文件应写入到本地磁盘");
			try {
				String actual = Files.readString(written);
				assertEquals("hello storage", actual);
			} catch (IOException e) {
				fail("读取写入文件失败: " + e.getMessage());
			}
		}

		@Test
		@DisplayName("put / get / delete 基本文件操作")
		void testPutGetDelete() {
			byte[] data = "abc123".getBytes(StandardCharsets.UTF_8);
			service.put("file", "test/demo.txt", data);

			Path target = tempDir.resolve("test/demo.txt");
			assertTrue(Files.exists(target));

			byte[] read = service.get("file", "test/demo.txt");
			assertArrayEquals(data, read);

			service.delete("file", "test/demo.txt");
			assertFalse(Files.exists(target));
		}

		@Test
		@DisplayName("url 返回正确的 HTTP 地址")
		void testUrl() {
			String url = service.url("image", "test-project/image/1/2025/01/01/abc.png");
			assertEquals("http://localhost:18080/storage/test-project/image/1/2025/01/01/abc.png", url);
		}

		@Test
		@DisplayName("不支持的文件类型应抛异常")
		void testUnsupportedFileType() {
			ResourceException ex = assertThrows(ResourceException.class, () ->
					service.getUploadToken("unknown", 1L, null, null));
			assertEquals("不支持的文件存储类型unknown", ex.getMessage());
		}

		@Test
		@DisplayName("getUploadToken 缺失 filetype 抛 ResourceException")
		void testGetUploadTokenNullFileType() {
			ResourceException ex = assertThrows(ResourceException.class, () ->
					service.getUploadToken(null, 1L, null, null));
			assertEquals("不支持的文件存储类型", ex.getMessage());
		}

		@Test
		@DisplayName("getUploadToken 仅空白 filetype 抛 ResourceException")
		void testGetUploadTokenWhitespaceOnlyFileType() {
			ResourceException ex = assertThrows(ResourceException.class, () ->
					service.getUploadToken("   ", 1L, null, null));
			assertEquals("不支持的文件存储类型", ex.getMessage());
		}

		@Test
		@DisplayName("getUploadToken filetype 前后空白 trim 后合法")
		void testGetUploadTokenTrimmedFileType() {
			Map<String, Object> result = service.getUploadToken(" image ", 1L, "item", "test.png");
			assertEquals("local", result.get("driver"));
			@SuppressWarnings("unchecked")
			Map<String, Object> token = (Map<String, Object>) result.get("token");
			String key = (String) token.get("key");
			assertTrue(key.startsWith("test-project/image/1/"), "trim 后应按 image 盘解析");
			assertTrue(key.contains("/item/"));
			assertFalse(key.contains("test.png"));
			assertStorageKeyLeafIsDigestPlusUuid(key);
		}

		@Test
		@DisplayName("buildUploadKey 格式正确且忽略用户文件名")
		void testBuildUploadKey() {
			String key = service.buildUploadKey("image", 1L, "item", "photo.jpg");
			assertTrue(key.startsWith("test-project/image/1/"));
			assertTrue(key.contains("/item/"));
			assertFalse(key.contains("photo.jpg"));
			assertStorageKeyLeafIsDigestPlusUuid(key);
		}

		@Test
		@DisplayName("buildUploadKey 无 group 时不包含 group 目录")
		void testBuildUploadKeyNoGroup() {
			String key = service.buildUploadKey("file", 2L, null, "data.xlsx");
			assertTrue(key.startsWith("test-project/file/2/"));
			assertFalse(key.contains("data.xlsx"));
			assertFalse(key.contains("//"));
			assertStorageKeyLeafIsDigestPlusUuid(key);
		}

		@Test
		@DisplayName("buildUploadKey 拒绝目录穿越 group")
		void testBuildUploadKeyRejectsTraversalGroup() {
			assertThrows(
					BadRequestException.class,
					() -> service.buildUploadKey("image", 1L, "../etc", "photo.jpg"));
			assertThrows(
					BadRequestException.class,
					() -> service.buildUploadKey("image", 1L, "..", "photo.jpg"));
			assertThrows(
					BadRequestException.class,
					() -> service.buildUploadKey("image", 1L, "..%2fetc", "photo.jpg"));
		}

		@Test
		@DisplayName("buildUploadKey 接受任意 filename（不进入对象键）")
		void testBuildUploadKeyIgnoresUnsafeOrUnicodeFilename() {
			String chinese = service.buildUploadKey("image", 1L, "item", "undefined.会员中心icon.jpg");
			assertFalse(chinese.contains("会员中心"));
			assertFalse(chinese.contains("undefined"));
			assertStorageKeyLeafIsDigestPlusUuid(chinese);

			String traversal = service.buildUploadKey("image", 1L, "item", "a/../../x.jpg");
			assertFalse(traversal.contains(".."));
			assertStorageKeyLeafIsDigestPlusUuid(traversal);

			String absolute = service.buildUploadKey("image", 1L, "item", "/tmp/x");
			assertFalse(absolute.contains("/tmp/"));
			assertStorageKeyLeafIsDigestPlusUuid(absolute);
		}

		/** 末段为 md5(32) + UUID 无连字符(32)。 */
		private static void assertStorageKeyLeafIsDigestPlusUuid(String key) {
			String leaf = key.substring(key.lastIndexOf('/') + 1);
			assertTrue(leaf.matches("[a-f0-9]{64}"), "leaf=" + leaf);
		}

		@Test
		@DisplayName("uploadeImage 拒绝 0 字节 multipart（内容校验）")
		void testUploadeImageRejectsZeroBytes() {
			MockMultipartFile file = new MockMultipartFile(
					"images", "empty.png", "image/png", new byte[0]);
			assertThrows(ResourceException.class, () -> service.uploadeImage("image", 1L, "item", file));
		}

		@Test
		@DisplayName("uploadImportLocalRelativePath 拒绝 group 穿越与伪造内容")
		void testUploadImportLocalRejectsTraversalAndForgedContent() throws IOException {
			assertThrows(
					BadRequestException.class,
					() ->
							service.uploadImportLocalRelativePath(
									"image",
									1L,
									"../",
									new MockMultipartFile("images", "a.png", "image/png", minimalPng())));

			byte[] clean = minimalPng();
			byte[] polluted = java.util.Arrays.copyOf(clean, clean.length + 12);
			System.arraycopy("TRAILER-JUNK".getBytes(StandardCharsets.UTF_8), 0, polluted, clean.length, 12);
			MockMultipartFile forged =
					new MockMultipartFile("images", "a.png", "image/png", polluted);
			String key = service.uploadImportLocalRelativePath("image", 1L, "safe", forged);
			byte[] written = Files.readAllBytes(tempDir.resolve(key));
			assertFalse(new String(written, StandardCharsets.ISO_8859_1).contains("TRAILER-JUNK"));
		}

		private static byte[] minimalPng() throws IOException {
			java.awt.image.BufferedImage image =
					new java.awt.image.BufferedImage(1, 1, java.awt.image.BufferedImage.TYPE_INT_RGB);
			java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
			javax.imageio.ImageIO.write(image, "png", baos);
			return baos.toByteArray();
		}
	}

	@Nested
	@DisplayName("OSS Driver 基本构造测试")
	class OssDriverBasicTest {

		@Test
		@DisplayName("OssStorageDriver 构造与 driverName")
		void testOssDriverName() {
			OssStorageDriver driver = new OssStorageDriver(
					"testAK", "testSK",
					"https://oss-cn-shanghai.aliyuncs.com",
					"test-bucket", false, "");
			assertEquals("oss", driver.driverName());
		}

		@Test
		@DisplayName("OssStorageDriver url 非 CNAME 模式")
		void testOssUrlNoCname() {
			OssStorageDriver driver = new OssStorageDriver(
					"testAK", "testSK",
					"https://oss-cn-shanghai.aliyuncs.com",
					"my-bucket", false, "");
			String url = driver.url("image/1/2025/01/01/test.png");
			assertEquals("https://my-bucket.oss-cn-shanghai.aliyuncs.com/image/1/2025/01/01/test.png", url);
		}

		@Test
		@DisplayName("OssStorageDriver url CNAME 模式")
		void testOssUrlWithCname() {
			OssStorageDriver driver = new OssStorageDriver(
					"testAK", "testSK",
					"https://oss-cn-shanghai.aliyuncs.com",
					"my-bucket", true, "https://cdn.example.com");
			String url = driver.url("image/1/2025/01/01/test.png");
			assertEquals("https://cdn.example.com/image/1/2025/01/01/test.png", url);
		}

		@Test
		@DisplayName("StorageFactory 创建 OSS driver 分 fileType")
		void testFactoryCreatesOssDriverPerFileType() {
			StorageProperties props = new StorageProperties();
			props.setDriver("oss");
			props.setProjectName("test");
			StorageProperties.Oss oss = new StorageProperties.Oss();
			oss.setAccessKey("ak");
			oss.setSecretKey("sk");

			StorageProperties.Oss.DiskEndpoint fileDisk = new StorageProperties.Oss.DiskEndpoint();
			fileDisk.setEndpoint("https://oss-cn-shanghai.aliyuncs.com");
			fileDisk.setBucket("file-bucket");
			oss.setFile(fileDisk);

			StorageProperties.Oss.DiskEndpoint imageDisk = new StorageProperties.Oss.DiskEndpoint();
			imageDisk.setEndpoint("https://oss-cn-shanghai.aliyuncs.com");
			imageDisk.setBucket("image-bucket");
			oss.setImage(imageDisk);

			StorageProperties.Oss.DiskEndpoint videoDisk = new StorageProperties.Oss.DiskEndpoint();
			videoDisk.setEndpoint("https://oss-cn-shanghai.aliyuncs.com");
			videoDisk.setBucket("video-bucket");
			oss.setVideo(videoDisk);

			props.setOss(oss);

			StorageFactory factory = new StorageFactory(props);

			StorageDriver fileDrv = factory.disk("file");
			StorageDriver imageDrv = factory.disk("image");
			assertNotSame(fileDrv, imageDrv, "不同 fileType 应得到不同 driver 实例");
			assertEquals("oss", fileDrv.driverName());
			assertEquals("oss", imageDrv.driverName());

			assertTrue(fileDrv.url("a.txt").contains("file-bucket"));
			assertTrue(imageDrv.url("b.png").contains("image-bucket"));
		}
	}

	@Nested
	@DisplayName("Qiniu Driver 测试")
	class QiniuDriverTest {

		@Test
		@DisplayName("region 缺失时异常文案含 filetype")
		void testQiniuRegionMissingMessage() {
			QiniuStorageDriver driver = new QiniuStorageDriver("ak", "sk", "bucket", "https://cdn.example.com", null);
			LinkedHashMap<String, Object> token = new LinkedHashMap<>();
			ResourceException ex = assertThrows(ResourceException.class, () ->
					driver.fillQiniuUploadTokenFields(token, "path/key.png", "file"));
			assertEquals("file配置文件错误", ex.getMessage());
		}
	}
}
