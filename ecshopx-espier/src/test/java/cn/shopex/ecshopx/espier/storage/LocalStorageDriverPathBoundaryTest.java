package cn.shopex.ecshopx.espier.storage;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LocalStorageDriverPathBoundaryTest {

	@TempDir
	Path tempDir;

	private LocalStorageDriver driver;

	@BeforeEach
	void setUp() {
		driver = new LocalStorageDriver(tempDir.toString(), "http://localhost/storage");
	}

	@Test
	void putGetDelete_whenRelativeKey_succeedsInsideRoot() throws Exception {
		byte[] body = "ok".getBytes(StandardCharsets.UTF_8);
		driver.put("image/1/a.png", body);

		assertTrue(driver.exists("image/1/a.png"));
		assertArrayEquals(body, driver.get("image/1/a.png"));
		assertTrue(Files.exists(tempDir.resolve("image/1/a.png")));

		driver.delete("image/1/a.png");
		assertFalse(driver.exists("image/1/a.png"));
	}

	@Test
	void put_whenParentTraversal_rejects() {
		assertThrows(StorageException.class, () -> driver.put("../outside.txt", new byte[] {1}));
		assertFalse(Files.exists(tempDir.getParent().resolve("outside.txt")));
	}

	@Test
	void get_whenParentTraversal_rejects() {
		assertThrows(StorageException.class, () -> driver.get("../../etc/passwd"));
	}

	@Test
	void delete_whenParentTraversal_rejects() {
		assertThrows(StorageException.class, () -> driver.delete("../outside.txt"));
	}

	@Test
	void exists_whenParentTraversal_rejects() {
		assertThrows(StorageException.class, () -> driver.exists("../secret"));
	}

	@Test
	void put_whenAbsolutePath_rejects() {
		assertThrows(StorageException.class, () -> driver.put("/tmp/evil.bin", new byte[] {9}));
	}

	@Test
	void put_whenEncodedTraversalStyleSegment_rejectsAfterResolve() {
		// After resolve+normalize, nested ".." still escapes.
		assertThrows(StorageException.class, () -> driver.put("a/../../outside.txt", new byte[] {2}));
	}
}
