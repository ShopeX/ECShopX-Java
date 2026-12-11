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

import cn.shopex.ecshopx.common.exception.BadRequestException;
import cn.shopex.ecshopx.common.exception.ResourceException;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import javax.imageio.ImageIO;

/**
 * ECX-11725：图片上传内容校验 — 魔数识别 + ImageIO 解码重编码，剥离 IEND/EOI 后附加字节。
 */
public final class EspierUploadImageContentGuard {

	private static final byte[] PNG_MAGIC = {(byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A};
	private static final byte[] JPEG_MAGIC = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF};
	private static final byte[] GIF_MAGIC = {'G', 'I', 'F', '8'};

	private EspierUploadImageContentGuard() {}

	/**
	 * @param throwBadRequest true → {@link BadRequestException}；false → {@link ResourceException}
	 * @return 重编码后的干净图片字节
	 */
	public static byte[] requireDecodedAndReencodedImage(byte[] raw, boolean throwBadRequest) {
		if (raw == null || raw.length == 0) {
			fail(throwBadRequest, "请上传正确格式或标准大小文件");
		}
		String format = detectFormat(raw);
		if (format == null) {
			fail(throwBadRequest, "请上传正确格式或标准大小文件");
		}
		BufferedImage image;
		try {
			image = ImageIO.read(new ByteArrayInputStream(raw));
		} catch (IOException e) {
			fail(throwBadRequest, "请上传正确格式或标准大小文件");
			return new byte[0];
		}
		if (image == null) {
			fail(throwBadRequest, "请上传正确格式或标准大小文件");
		}
		try {
			ByteArrayOutputStream out = new ByteArrayOutputStream();
			if (!ImageIO.write(image, format, out)) {
				fail(throwBadRequest, "请上传正确格式或标准大小文件");
			}
			byte[] cleaned = out.toByteArray();
			if (cleaned.length == 0) {
				fail(throwBadRequest, "请上传正确格式或标准大小文件");
			}
			return cleaned;
		} catch (IOException e) {
			fail(throwBadRequest, "请上传正确格式或标准大小文件");
			return new byte[0];
		}
	}

	/** 返回 {@code png}/{@code jpeg}/{@code gif}，无法识别则 null。 */
	static String detectFormat(byte[] bytes) {
		if (startsWith(bytes, PNG_MAGIC)) {
			return "png";
		}
		if (startsWith(bytes, JPEG_MAGIC)) {
			return "jpeg";
		}
		if (startsWith(bytes, GIF_MAGIC)) {
			return "gif";
		}
		return null;
	}

	private static boolean startsWith(byte[] bytes, byte[] magic) {
		if (bytes == null || bytes.length < magic.length) {
			return false;
		}
		for (int i = 0; i < magic.length; i++) {
			if (bytes[i] != magic[i]) {
				return false;
			}
		}
		return true;
	}

	private static void fail(boolean throwBadRequest, String message) {
		if (throwBadRequest) {
			throw new BadRequestException(message);
		}
		throw new ResourceException(message);
	}
}
