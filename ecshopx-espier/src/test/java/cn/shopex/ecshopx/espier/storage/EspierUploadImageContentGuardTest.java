/**
 * Copyright 2019-2026 ShopeX
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package cn.shopex.ecshopx.espier.storage;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import cn.shopex.ecshopx.common.exception.BadRequestException;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;

class EspierUploadImageContentGuardTest {

	@Test
	void rejectsEmptyAndNonImageBytes() {
		assertThatThrownBy(() -> EspierUploadImageContentGuard.requireDecodedAndReencodedImage(new byte[0], true))
				.isInstanceOf(BadRequestException.class);
		assertThatThrownBy(
						() ->
								EspierUploadImageContentGuard.requireDecodedAndReencodedImage(
										"not-an-image".getBytes(StandardCharsets.UTF_8), true))
				.isInstanceOf(BadRequestException.class);
	}

	@Test
	void stripsTrailingGarbageAfterValidPng() throws Exception {
		byte[] clean = minimalPng();
		byte[] polluted = Arrays.copyOf(clean, clean.length + 20);
		System.arraycopy("VRF-MARKER-trailer".getBytes(StandardCharsets.UTF_8), 0, polluted, clean.length, 18);

		byte[] out = EspierUploadImageContentGuard.requireDecodedAndReencodedImage(polluted, true);

		assertThat(EspierUploadImageContentGuard.detectFormat(out)).isEqualTo("png");
		assertThat(new String(out, StandardCharsets.ISO_8859_1)).doesNotContain("VRF-MARKER-trailer");
	}

	private static byte[] minimalPng() throws Exception {
		BufferedImage image = new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB);
		ByteArrayOutputStream baos = new ByteArrayOutputStream();
		ImageIO.write(image, "png", baos);
		return baos.toByteArray();
	}
}
